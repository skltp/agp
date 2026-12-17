/*
 * Copyright © 2014-2026 Inera.
 * Copyright owner URL: https://www.inera.se/
 * SKLTP overview page: https://inera.atlassian.net/wiki/spaces/SKLTP/overview
 * This library is free software under the GNU Lesser General Public License v3.0.
 * Please refer to the full license files at the project root.
 */
package se.skltp.aggregatingservices.hawtioauth;

import io.hawt.springboot4.HawtioEndpoint;
import io.hawt.web.auth.AuthenticationConfiguration;
import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;

import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.boot.actuate.autoconfigure.endpoint.condition.ConditionalOnAvailableEndpoint;
import org.springframework.context.EnvironmentAware;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import se.skltp.aggregatingservices.constants.PropertyConstants;

/**
 * Sets the JAAS/Hawtio system properties before the embedded web server is created.
 * Hawtio 5 reads its authentication configuration (roles, principal classes and JAAS login modules)
 * when the servlet context is initialized, so this runs as a {@link BeanFactoryPostProcessor}.
 */
@Log4j2
@Configuration
@ConditionalOnAvailableEndpoint(endpoint = HawtioEndpoint.class)
public class HawtioConfiguration implements BeanFactoryPostProcessor, EnvironmentAware {

  private static final String JAVA_SECURITY_AUTH_LOGIN_CONFIG = "java.security.auth.login.config";

  private Boolean hawtioAuthenticationEnabled;

  private String externalLoginFile;

  @Override
  public void setEnvironment(Environment environment) {
    hawtioAuthenticationEnabled = environment.getProperty(
        AuthenticationConfiguration.HAWTIO_AUTHENTICATION_ENABLED, Boolean.class, false);
    externalLoginFile = environment.getProperty(PropertyConstants.HAWTIO_EXTERNAL_LOGINFILE);
  }

  @Override
  public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) {
    init();
  }

  /**
   * Configure hawtio authentication.
   */
  public void init() {
    log.info("Configuring authentication for Hawtio: hawtioAuthenticationEnabled is " + hawtioAuthenticationEnabled);
    if (!hawtioAuthenticationEnabled) {
      log.warn("Authentication set to false for Hawtio. NOT recommended.");
    } else {
      final URL loginResource = this.getClass().getClassLoader().getResource("login.conf");
      if (loginResource != null) {
        setSystemPropertyIfNotSet(JAVA_SECURITY_AUTH_LOGIN_CONFIG, loginResource.toExternalForm());
        log.info("Using loginResource " + JAVA_SECURITY_AUTH_LOGIN_CONFIG + " : "
            + System.getProperty(JAVA_SECURITY_AUTH_LOGIN_CONFIG));
        setLoginFile();
      } else {
        log.error("Login resource (login.conf) for setting system property " + JAVA_SECURITY_AUTH_LOGIN_CONFIG + " was null!");
      }
    }
  }

  private void setLoginFile() {
    URL loginFileUrl;
    if (externalLoginFile != null) {
      File f = new File(externalLoginFile);
      if (f.exists() && f.isFile() && f.canRead()) {
        try {
          loginFileUrl = f.toURI().toURL();
          setSystemPropertyIfNotSet("hawtiologin.file", loginFileUrl.toExternalForm());
          setSystemPropertyIfNotSet(AuthenticationConfiguration.HAWTIO_ROLES, "user");
          setSystemPropertyIfNotSet(AuthenticationConfiguration.HAWTIO_ROLES, "admin");
          setSystemPropertyIfNotSet(AuthenticationConfiguration.HAWTIO_REALM, "hawtio");
          setSystemPropertyIfNotSet(
              AuthenticationConfiguration.HAWTIO_ROLE_PRINCIPAL_CLASSES,
              "org.eclipse.jetty.security.jaas.JAASRole");
          log.info("Using loginfile for Hawtio : " + loginFileUrl);
        } catch (MalformedURLException mue) {
          log.error("The external loginFile URL is malformed. URI was " + f.toURI() + " Hawtio is NOT accessible.\n" + mue.getMessage());
        }
      } else {
        log.error("The external loginFile for Hawtio was not found or not readable. Path is " + f.getAbsolutePath());
      }
    } else {
      log.error("The property " + PropertyConstants.HAWTIO_EXTERNAL_LOGINFILE + " is NOT set. It is mandatory when property " +
          PropertyConstants.HAWTIO_AUTHENTICATION_ENABLED + " is set to true.");
    }
  }

  private void setSystemPropertyIfNotSet(final String key, final String value) {
    if (System.getProperty(key) == null) {
      System.setProperty(key, value);
    }
  }
}

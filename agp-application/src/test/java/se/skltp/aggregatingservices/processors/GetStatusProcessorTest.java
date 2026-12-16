/*
 * Copyright © 2014-2026 Inera.
 * Copyright owner URL: https://www.inera.se/
 * SKLTP overview page: https://inera.atlassian.net/wiki/spaces/SKLTP/overview
 * This library is free software under the GNU Lesser General Public License v3.0.
 * Please refer to the full license files at the project root.
 */
package se.skltp.aggregatingservices.processors;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.apache.camel.Exchange;
import org.apache.camel.Produce;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.component.mock.MockEndpoint;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.info.BuildProperties;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import se.skltp.aggregatingservices.service.TakCacheServiceImpl;
import org.apache.camel.test.junit6.CamelTestSupport;
import se.skltp.takcache.TakCache;

@ExtendWith({SpringExtension.class})
@EnableAutoConfiguration
@ContextConfiguration(classes = {GetStatusProcessor.class, TakCacheServiceImpl.class})
@TestPropertySource("classpath:application.properties")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public class GetStatusProcessorTest extends CamelTestSupport {

  @MockitoBean(name = "takCache")
  private TakCache takCache;

  @Autowired GetStatusProcessor getStatusProcessor;

  @Autowired BuildProperties buildProperties;

  @Produce("direct:getStatus")
  protected ProducerTemplate template;

  @Test
  public void getStatusTest() {
    String name = buildProperties.getName();
    String version = buildProperties.getVersion();

    MockEndpoint resultEndpoint = getMockEndpoint("mock:result");
    template.send(resultEndpoint, getStatusProcessor);
    Exchange exchange = resultEndpoint.getExchanges().get(0);
    String body = exchange.getIn().getBody(String.class);
    assertTrue(body.contains("Name\" : \"" + name), body);
    assertTrue(body.contains("Version\" : \"" + version), body);
    assertTrue(body.contains("ServiceStatus\" : \"Started"), body);
  }
}

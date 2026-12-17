/*
 * Copyright © 2014-2026 Inera.
 * Copyright owner URL: https://www.inera.se/
 * SKLTP overview page: https://inera.atlassian.net/wiki/spaces/SKLTP/overview
 * This library is free software under the GNU Lesser General Public License v3.0.
 * Please refer to the full license files at the project root.
 */
package se.skltp.aggregatingservices.route;

import java.util.List;
import org.apache.camel.EndpointInject;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.mock.MockEndpoint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import se.skltp.aggregatingservices.config.TestProducerConfiguration;
import se.skltp.aggregatingservices.data.TestDataGenerator;
import se.skltp.aggregatingservices.processors.ProducerResponseProcessor;

@Component
public class ProducerBaseRoute extends RouteBuilder {
   // muteException=false: the stub must return the fault message to AGP (muted by default since Camel 4.22)
   private static final String SERVICE_CONFIGURATION="cxf:%s"
      + "?wsdlURL=%s"
      + "&serviceClass=%s"
      + "&muteException=false"
      + "&portName=%s";

  List<TestProducerConfiguration> testProducerConfigurations;

  @EndpointInject("mock:producer:input")
  MockEndpoint mock;

  @Autowired
  public ProducerBaseRoute(List<TestProducerConfiguration> testProducerConfigurations) {
    this.testProducerConfigurations = testProducerConfigurations;
  }

  @Override
  public void configure() {
    for(TestProducerConfiguration testProducerConfiguration : testProducerConfigurations){
      createProducerRoute(testProducerConfiguration);
    }
  }

  private void createProducerRoute(TestProducerConfiguration configuration){
    String serviceAddress = String.format(SERVICE_CONFIGURATION, configuration.getProducerAddress(),
        configuration.getWsdlPath(), configuration.getServiceClass(), configuration.getPortName());

    try {
      final TestDataGenerator testDataGenerator = createTestDataGenerator(
          configuration.getTestDataGeneratorClass());
      testDataGenerator.setServiceTimeoutMs(configuration.getServiceTimeout());
      ProducerResponseProcessor producerResponseProcessor = new ProducerResponseProcessor(testDataGenerator);

      from(serviceAddress)
          .errorHandler(noErrorHandler())

          .to("mock:producer:input")
          .process(producerResponseProcessor);

    } catch (Exception e) {
      log.error("Couldn't create teststub route for {}", configuration.getServiceClass(), e);
    }
  }


  private TestDataGenerator createTestDataGenerator(String className)
      throws Exception {
    return (TestDataGenerator) Class.forName(className).getConstructor().newInstance();
  }

  public MockEndpoint getMock() {
    return mock;
  }

}



/*
 * Copyright © 2014-2026 Inera.
 * Copyright owner URL: https://www.inera.se/
 * SKLTP overview page: https://inera.atlassian.net/wiki/spaces/SKLTP/overview
 * This library is free software under the GNU Lesser General Public License v3.0.
 * Please refer to the full license files at the project root.
 */
package se.skltp.aggregatingservices.route;

import org.apache.camel.EndpointInject;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.mock.MockEndpoint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import se.skltp.aggregatingservices.config.TestStubConfiguration;
import se.skltp.aggregatingservices.processors.FindContentResponseProcessor;
import se.skltp.aggregatingservices.riv.itintegration.engagementindex.findcontent.v1.rivtabp21.FindContentResponderInterface;

@Component
public class FindContentStubRoute extends RouteBuilder {

  public static final String FINDCONTENT_WSDL_PATH = "/schemas/TD_ENGAGEMENTINDEX_1_0_R/interactions/FindContentInteraction/FindContentInteraction_1.0_RIVTABP21.wsdl";
  public static final String FINDCONTENT_SERVICECLASS = FindContentResponderInterface.class.getName();

  // muteException=false: the stub must return the fault message to AGP (muted by default since Camel 4.22)
  private static final String SERVICE_CONFIGURATION = "cxf:%s"
      + "?wsdlURL=%s"
      + "&serviceClass=%s"
      + "&muteException=false"
      + "&portName={urn:riv:itintegration:engagementindex:FindContent:1:rivtabp21}FindContentResponderPort";

  protected String serviceAddress;

  @EndpointInject("mock:findcontent:input")
  MockEndpoint mock;

  @Autowired
  FindContentResponseProcessor findContentResponseProcessor;

  @Autowired
  public FindContentStubRoute(TestStubConfiguration testStubConfiguration) {
    serviceAddress = String
        .format(SERVICE_CONFIGURATION, testStubConfiguration.getFindContentAddress(), FINDCONTENT_WSDL_PATH, FINDCONTENT_SERVICECLASS);
  }

  @Override
  public void configure() throws Exception {
    from(serviceAddress).id("FindContent.route")
        .to("mock:findcontent:input")
        .process(findContentResponseProcessor);
  }

  public MockEndpoint getMock() {
    return mock;
  }
}

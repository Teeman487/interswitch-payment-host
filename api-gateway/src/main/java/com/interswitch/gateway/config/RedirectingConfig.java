//package com.banking.gateway.config;
//
//import org.apache.catalina.connector.Connector;
//import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
//import org.springframework.boot.web.servlet.server.ServletWebServerFactory;
//import org.springframework.context.annotation.Configuration;
//
//@Configuration
//public class RedirectingConfig {
//    public ServletWebServerFactory servletWebServerFactory() {
//        TomcatServletWebServerFactory tomcat = new TomcatServletWebServerFactory();
//        tomcat.addAdditionalTomcatConnectors(httpConnector());
//        return tomcat;
//    }
//
//    private Connector httpConnector() {
//        Connector connector = new Connector();
//        connector.setPort(8080);
//        connector.setRedirectPort(5000);
//        return connector;
//    }
//}

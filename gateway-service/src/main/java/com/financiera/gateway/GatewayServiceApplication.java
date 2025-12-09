package com.financiera.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.event.EventListener;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.http.HttpHeaders;

@SpringBootApplication
public class GatewayServiceApplication {
  public static void main(String[] args) {
    SpringApplication.run(GatewayServiceApplication.class, args);
  }

  @EventListener(ApplicationReadyEvent.class)
  public void logHttpHeadersJar() {
    try {
      var loc = HttpHeaders.class.getProtectionDomain().getCodeSource().getLocation();
      System.out.println("HttpHeaders jar: " + (loc != null ? loc.toString() : "unknown"));
    } catch (Exception e) {
      System.out.println("HttpHeaders jar: error");
    }
  }
}
package com.financiera.auth;

import com.financiera.auth.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

@SpringBootApplication
public class AuthServiceApplication {
  public static void main(String[] args) {
    SpringApplication.run(AuthServiceApplication.class, args);
  }

  @Bean
  @Profile("dev")
  CommandLineRunner seedDemo(UserService users) {
    return args -> {
      try { users.register("demo", "demo"); } catch (RuntimeException ignored) {}
    };
  }
}
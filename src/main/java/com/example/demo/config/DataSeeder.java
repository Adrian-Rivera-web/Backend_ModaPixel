package com.example.demo.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.demo.user.User;
import com.example.demo.user.UserRepository;
import com.example.demo.user.UserType;

@Configuration
public class DataSeeder {

  @Bean
  CommandLineRunner seedAdmin(UserRepository repo, PasswordEncoder encoder) {
    return args -> {
      if (!repo.existsByCorreo("admin@mail.com")) {
        User u = new User();
        u.setRun("1-9");
        u.setNombre("Admin");
        u.setCorreo("admin@mail.com");
        u.setTipo(UserType.ADMIN);
        u.setPasswordHash(encoder.encode("admin123"));
        repo.save(u);
      }
    };
  }
}

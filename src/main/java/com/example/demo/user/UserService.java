package com.example.demo.user;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

  private final UserRepository repo;
  private final PasswordEncoder encoder;

  public UserService(UserRepository repo, PasswordEncoder encoder) {
    this.repo = repo;
    this.encoder = encoder;
  }

  public User registerCliente(String run, String nombre, String correo, String rawPassword) {
    if (repo.existsByCorreo(correo)) {
      throw new IllegalArgumentException("Correo ya registrado");
    }

    User u = new User();
    u.setRun(run);
    u.setNombre(nombre);
    u.setCorreo(correo);
    u.setTipo(UserType.CLIENTE);
    u.setPasswordHash(encoder.encode(rawPassword));

    return repo.save(u);
  }

  public List<UserResponse> listar() {
    return repo.findAll().stream()
      .map(u -> new UserResponse(u.getId(), u.getRun(), u.getNombre(), u.getCorreo(), u.getTipo()))
      .toList();
  }
}

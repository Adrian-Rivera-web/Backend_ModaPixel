package com.example.demo.user;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/users")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
@RequiredArgsConstructor
public class UserController {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  // ✅ ADMIN: listar todos
  @GetMapping
  @PreAuthorize("hasRole('ADMIN')")
  public List<UserResponse> listar() {
    return userRepository.findAll().stream()
      .map(u -> new UserResponse(u.getId(), u.getRun(), u.getNombre(), u.getCorreo(), u.getTipo()))
      .toList();
  }

  // ✅ ADMIN: crear usuario (ADMIN/CLIENTE)
  @PostMapping
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<UserResponse> crear(@RequestBody CreateUserRequest req) {

    if (userRepository.existsByCorreo(req.correo())) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body((UserResponse) null);
    }

    User u = new User();
    u.setRun(req.run());
    u.setNombre(req.nombre());
    u.setCorreo(req.correo());
    u.setTipo(req.tipo() == null ? UserType.CLIENTE : req.tipo());
    u.setPasswordHash(passwordEncoder.encode(req.password()));

    User saved = userRepository.save(u);

    return ResponseEntity.ok(new UserResponse(
      saved.getId(), saved.getRun(), saved.getNombre(), saved.getCorreo(), saved.getTipo()
    ));
  }

  // ✅ Usuario autenticado: ver su propio perfil
  @GetMapping("/me")
  public ResponseEntity<UserResponse> me(Authentication auth) {
    String correo = auth.getName();

    return userRepository.findByCorreo(correo)
      .map(u -> ResponseEntity.ok(
        new UserResponse(u.getId(), u.getRun(), u.getNombre(), u.getCorreo(), u.getTipo())
      ))
      .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body((UserResponse) null));
  }

  // ✅ ADMIN: obtener por id
  @GetMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<UserResponse> obtener(@PathVariable Long id) {
    return userRepository.findById(id)
      .map(u -> ResponseEntity.ok(
        new UserResponse(u.getId(), u.getRun(), u.getNombre(), u.getCorreo(), u.getTipo())
      ))
      .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body((UserResponse) null));
  }

  // ✅ ADMIN: actualizar
  @PutMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<UserResponse> actualizar(@PathVariable Long id, @RequestBody UpdateUserRequest req) {

    return userRepository.findById(id)
      .map(u -> {

        if (req.run() != null) u.setRun(req.run());
        if (req.nombre() != null) u.setNombre(req.nombre());

        if (req.correo() != null && !req.correo().equals(u.getCorreo())) {
          if (userRepository.existsByCorreo(req.correo())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body((UserResponse) null);
          }
          u.setCorreo(req.correo());
        }

        if (req.tipo() != null) u.setTipo(req.tipo());

        if (req.password() != null && !req.password().isBlank()) {
          u.setPasswordHash(passwordEncoder.encode(req.password()));
        }

        User saved = userRepository.save(u);

        return ResponseEntity.ok(new UserResponse(
          saved.getId(), saved.getRun(), saved.getNombre(), saved.getCorreo(), saved.getTipo()
        ));
      })
      .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body((UserResponse) null));
  }

  // ✅ ADMIN: eliminar
  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    if (!userRepository.existsById(id)) {
      return ResponseEntity.notFound().build();
    }
    userRepository.deleteById(id);
    return ResponseEntity.noContent().build();
  }
}

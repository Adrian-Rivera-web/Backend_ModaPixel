package com.example.demo.auth;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.user.User;
import com.example.demo.user.UserRepository;
import com.example.demo.user.UserResponse;
import com.example.demo.user.UserType;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin(origins = {"http://localhost:5173","http://localhost:5174"})
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Autenticación con JWT")
public class AuthController {

  private final AuthenticationManager authenticationManager;
  private final JwtService jwtService;
  private final UserDetailsService userDetailsService;

  // 👇 nuevos para registrar
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  @PostMapping("/login")
  @Operation(summary = "Autenticar usuario y obtener un token JWT")
  public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {

    Authentication authRequest = new UsernamePasswordAuthenticationToken(
      request.username(),
      request.password()
    );

    authenticationManager.authenticate(authRequest);

    UserDetails user = userDetailsService.loadUserByUsername(request.username());
    String token = jwtService.generateToken(user);

    return ResponseEntity.ok(new AuthResponse(token));
  }

  @PostMapping("/register")
  @Operation(summary = "Registrar cliente (público)")
  public ResponseEntity<UserResponse> register(@RequestBody RegisterRequest request) {

    if (userRepository.existsByCorreo(request.correo())) {
      return ResponseEntity.badRequest().build();
    }

    User u = new User();
    u.setRun(request.run());
    u.setNombre(request.nombre());
    u.setCorreo(request.correo());
    u.setTipo(UserType.CLIENTE); // ✅ siempre cliente en registro público
    u.setPasswordHash(passwordEncoder.encode(request.password()));

    User saved = userRepository.save(u);

    return ResponseEntity.ok(new UserResponse(
      saved.getId(), saved.getRun(), saved.getNombre(), saved.getCorreo(), saved.getTipo()
    ));
  }
}


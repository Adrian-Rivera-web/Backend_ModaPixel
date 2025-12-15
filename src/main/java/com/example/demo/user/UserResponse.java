package com.example.demo.user;

public record UserResponse(
  Long id,
  String run,
  String nombre,
  String correo,
  UserType tipo
) {}

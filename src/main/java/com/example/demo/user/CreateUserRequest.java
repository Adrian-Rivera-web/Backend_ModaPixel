package com.example.demo.user;

public record CreateUserRequest(
  String run,
  String nombre,
  String correo,
  String password,
  UserType tipo
) {}

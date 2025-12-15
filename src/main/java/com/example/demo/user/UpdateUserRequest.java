package com.example.demo.user;

public record UpdateUserRequest(
  String run,
  String nombre,
  String correo,
  String password,
  UserType tipo
) {}

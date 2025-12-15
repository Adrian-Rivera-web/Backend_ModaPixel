package com.example.demo.auth;

public record RegisterRequest(
  String run,
  String nombre,
  String correo,
  String password
) {}

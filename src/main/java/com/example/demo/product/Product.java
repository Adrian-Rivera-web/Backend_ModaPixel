package com.example.demo.product;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "products")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Product {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank
  @Size(max = 80)
  @Column(nullable = false, length = 80)
  private String name;

  @Size(max = 255)
  @Column(length = 255)
  private String description;

  @NotNull
  @PositiveOrZero
  @Column(nullable = false)
  private Double price;

  @NotNull
  @PositiveOrZero
  @Column(nullable = false)
  private Integer stock;

  // 👇 NUEVO CAMPO: categoría del producto
  @Size(max = 50)
  @Column(length = 50)
  private String category;
}

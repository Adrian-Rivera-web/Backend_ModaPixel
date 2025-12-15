package com.example.demo.product;

import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {

  private final ProductRepository repo;

  public List<Product> findAll() {
    return repo.findAll();
  }

  public Product findById(Long id) {
    return repo.findById(id)
        .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + id));
  }

  public Product create(Product p) {
    p.setId(null);
    // Si quisieras podrías inicializar category aquí, pero no es obligatorio
    return repo.save(p);
  }

  public Product update(Long id, Product p) {
    Product db = findById(id);

    db.setName(p.getName());
    db.setDescription(p.getDescription());
    db.setPrice(p.getPrice());
    db.setStock(p.getStock());
    // 👇 NUEVO: también actualizamos la categoría
    db.setCategory(p.getCategory());

    return repo.save(db);
  }

  public void delete(Long id) {
    repo.deleteById(id);
  }
}

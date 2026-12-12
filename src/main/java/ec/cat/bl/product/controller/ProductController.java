package ec.cat.bl.product.controller;

import ec.cat.bl.product.domain.Product;
import ec.cat.bl.product.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * Contrato del servicio de negocio (sección 4.2):
 * POST   /products        201 creado · 200 ya existía igual · 409 ya existía distinto · 400 inválido
 * GET    /products        200
 * GET    /products/{id}   200 · 404
 * PUT    /products/{id}   200 · 400 · 404
 * DELETE /products/{id}   204 · 404
 * El id va en la ruta (/products/1), no como parámetro (?id=1).
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<Product> create(@Valid @RequestBody Product product) {
        ProductService.CreateResult result = productService.create(product);
        Product saved = productService.findById(product.getId());
        if (result == ProductService.CreateResult.CREATED) {
            return ResponseEntity.created(URI.create("/products/" + saved.getId())).body(saved);
        }
        return ResponseEntity.ok(saved);
    }

    @GetMapping
    public ResponseEntity<List<Product>> findAll() {
        return ResponseEntity.ok(productService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> findById(@PathVariable String id) {
        return ResponseEntity.ok(productService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> update(@PathVariable String id, @Valid @RequestBody Product product) {
        return ResponseEntity.ok(productService.update(id, product));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

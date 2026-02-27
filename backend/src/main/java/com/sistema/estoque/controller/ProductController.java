package com.sistema.estoque.controller;

import com.sistema.estoque.dto.ProductRequestDto;
import com.sistema.estoque.dto.ProductResponseDto;
import com.sistema.estoque.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<ProductResponseDto> create(@Valid @RequestBody ProductRequestDto request) {
        ProductResponseDto response = productService.create(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDto> update(@PathVariable Long id, 
                                                   @Valid @RequestBody ProductRequestDto request) {
        ProductResponseDto response = productService.update(id, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDto> findById(@PathVariable Long id) {
        ProductResponseDto response = productService.findById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<ProductResponseDto> findByCode(@PathVariable String code) {
        ProductResponseDto response = productService.findByCode(code);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<ProductResponseDto>> findAll(@RequestParam(defaultValue = "false") boolean withCompositions) {
        List<ProductResponseDto> response = withCompositions ? 
                productService.findAllWithCompositions() : 
                productService.findAll();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProductResponseDto>> findByNameContaining(@RequestParam String name) {
        List<ProductResponseDto> response = productService.findByNameContaining(name);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        productService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{code}/exists")
    public ResponseEntity<Boolean> existsByCode(@PathVariable String code) {
        boolean exists = productService.existsByCode(code);
        return ResponseEntity.ok(exists);
    }

    @GetMapping("/with-compositions")
    public ResponseEntity<List<ProductResponseDto>> findAllWithCompositions() {
        List<ProductResponseDto> response = productService.findAllWithCompositions();
        return ResponseEntity.ok(response);
    }
}

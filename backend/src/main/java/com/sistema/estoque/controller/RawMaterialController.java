package com.sistema.estoque.controller;

import com.sistema.estoque.dto.RawMaterialRequestDto;
import com.sistema.estoque.dto.RawMaterialResponseDto;
import com.sistema.estoque.service.RawMaterialService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/raw-materials")
public class RawMaterialController {

    private final RawMaterialService rawMaterialService;

    @Autowired
    public RawMaterialController(RawMaterialService rawMaterialService) {
        this.rawMaterialService = rawMaterialService;
    }

    @PostMapping
    public ResponseEntity<RawMaterialResponseDto> create(@Valid @RequestBody RawMaterialRequestDto request) {
        RawMaterialResponseDto response = rawMaterialService.create(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RawMaterialResponseDto> update(@PathVariable Long id, 
                                                        @Valid @RequestBody RawMaterialRequestDto request) {
        RawMaterialResponseDto response = rawMaterialService.update(id, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RawMaterialResponseDto> findById(@PathVariable Long id) {
        RawMaterialResponseDto response = rawMaterialService.findById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<RawMaterialResponseDto> findByCode(@PathVariable String code) {
        RawMaterialResponseDto response = rawMaterialService.findByCode(code);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<RawMaterialResponseDto>> findAll() {
        List<RawMaterialResponseDto> response = rawMaterialService.findAll();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<List<RawMaterialResponseDto>> findByNameContaining(@RequestParam String name) {
        List<RawMaterialResponseDto> response = rawMaterialService.findByNameContaining(name);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<RawMaterialResponseDto>> findLowStockItems(@RequestParam BigDecimal threshold) {
        List<RawMaterialResponseDto> response = rawMaterialService.findLowStockItems(threshold);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/stock")
    public ResponseEntity<Void> updateStock(@PathVariable Long id, @RequestParam BigDecimal quantity) {
        rawMaterialService.updateStock(id, quantity);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        rawMaterialService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{code}/exists")
    public ResponseEntity<Boolean> existsByCode(@PathVariable String code) {
        boolean exists = rawMaterialService.existsByCode(code);
        return ResponseEntity.ok(exists);
    }
}

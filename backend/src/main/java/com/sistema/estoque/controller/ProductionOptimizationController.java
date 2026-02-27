package com.sistema.estoque.controller;
import com.sistema.estoque.dto.ProductionSuggestionDto;
import com.sistema.estoque.dto.OptimizationRequestDto; // Importar o novo DTO
import com.sistema.estoque.service.ProductionOptimizationService;
import jakarta.validation.Valid; // Para validar o DTO de requisição
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/production-optimization")
public class ProductionOptimizationController {

    private final ProductionOptimizationService optimizationService;

    @Autowired
    public ProductionOptimizationController(ProductionOptimizationService optimizationService) {
        this.optimizationService = optimizationService;
    }

    @GetMapping("/calculate") // Otimização geral (sem parâmetros)
    public ResponseEntity<List<ProductionSuggestionDto>> calculateOptimalProduction() {
        List<ProductionSuggestionDto> suggestions = optimizationService.calculateOptimalProduction();
        return ResponseEntity.ok(suggestions);
    }

    @PostMapping("/calculate-for-products") // Otimização para uma lista de produtos
    public ResponseEntity<List<ProductionSuggestionDto>> calculateOptimalProductionForProducts(
            @RequestBody List<Long> productIds) {
        List<ProductionSuggestionDto> suggestions = optimizationService.calculateOptimalProductionForProducts(productIds);
        return ResponseEntity.ok(suggestions);
    }

    // NOVO ENDPOINT: Otimização para um produto e quantidade específicos
    @PostMapping("/calculate-demand") // Mudei o path para evitar conflito com o GET /calculate
    public ResponseEntity<ProductionSuggestionDto> calculateOptimalProductionForDemand(
            @Valid @RequestBody OptimizationRequestDto request) {
        ProductionSuggestionDto suggestion = optimizationService.calculateOptimalProductionForDemand(request);
        return ResponseEntity.ok(suggestion);
    }

    @GetMapping("/product/{productId}/max-quantity")
    public ResponseEntity<ProductionSuggestionDto> calculateMaxQuantityForProduct(@PathVariable Long productId) {
        ProductionSuggestionDto suggestion = optimizationService.calculateMaxQuantityForProduct(productId);
        return ResponseEntity.ok(suggestion);
    }

    @GetMapping("/product/{productId}/can-produce")
    public ResponseEntity<Boolean> canProduceQuantity(@PathVariable Long productId, @RequestParam Integer quantity) {
        boolean canProduce = optimizationService.canProduceQuantity(productId, quantity);
        return ResponseEntity.ok(canProduce);
    }
}

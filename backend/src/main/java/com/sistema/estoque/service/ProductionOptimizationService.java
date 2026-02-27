package com.sistema.estoque.service;

import com.sistema.estoque.dto.ProductionSuggestionDto;
import com.sistema.estoque.dto.OptimizationRequestDto; // Importar o novo DTO
import java.util.List;

public interface ProductionOptimizationService {

    List<ProductionSuggestionDto> calculateOptimalProduction();

    List<ProductionSuggestionDto> calculateOptimalProductionForProducts(List<Long> productIds);

    ProductionSuggestionDto calculateMaxQuantityForProduct(Long productId);

    // Novo método para otimização de um produto específico
    ProductionSuggestionDto calculateOptimalProductionForDemand(OptimizationRequestDto request);

    boolean canProduceQuantity(Long productId, Integer quantity);
}

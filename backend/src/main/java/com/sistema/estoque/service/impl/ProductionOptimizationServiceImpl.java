package com.sistema.estoque.service.impl;

import com.sistema.estoque.dto.ProductionSuggestionDto;
import com.sistema.estoque.dto.ProductionSuggestionDto.MaterialUsageDto;
import com.sistema.estoque.dto.OptimizationRequestDto; // Importar o novo DTO
import com.sistema.estoque.entity.Product;
import com.sistema.estoque.entity.ProductComposition;
import com.sistema.estoque.entity.RawMaterial;
import com.sistema.estoque.exception.BusinessException;
import com.sistema.estoque.exception.ResourceNotFoundException;
import com.sistema.estoque.repository.ProductRepository;
import com.sistema.estoque.repository.RawMaterialRepository;
import com.sistema.estoque.service.ProductionOptimizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ProductionOptimizationServiceImpl implements ProductionOptimizationService {

    private final ProductRepository productRepository;
    private final RawMaterialRepository rawMaterialRepository;

    @Autowired
    public ProductionOptimizationServiceImpl(ProductRepository productRepository,
                                           RawMaterialRepository rawMaterialRepository) {
        this.productRepository = productRepository;
        this.rawMaterialRepository = rawMaterialRepository;
    }

    @Override
    public List<ProductionSuggestionDto> calculateOptimalProduction() {
        List<Product> products = productRepository.findAllWithCompositions();
        
        if (products.isEmpty()) {
            return Collections.emptyList();
        }

        return optimizeProductionForMaximumValue(products);
    }

    @Override
    public List<ProductionSuggestionDto> calculateOptimalProductionForProducts(List<Long> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            throw new BusinessException("Product IDs list cannot be empty");
        }

        List<Product> products = productIds.stream()
                .map(id -> productRepository.findByIdWithCompositions(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id)))
                .collect(Collectors.toList());

        return optimizeProductionForMaximumValue(products);
    }

    @Override
    public ProductionSuggestionDto calculateMaxQuantityForProduct(Long productId) {
        Product product = productRepository.findByIdWithCompositions(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
        int maxQuantity = calculateMaximumQuantityForSingleProduct(product);
        
        ProductionSuggestionDto suggestion = new ProductionSuggestionDto(
                product.getId(),
                product.getCode(),
                product.getName(),
                product.getValue(),
                maxQuantity
        );

        if (maxQuantity > 0) {
            suggestion.setMaterialsUsed(calculateMaterialUsage(product, maxQuantity));
            suggestion.setReason("Maximum quantity possible with current stock");
        } else {
            suggestion.setReason("Insufficient raw materials in stock");
        }

        return suggestion;
    }

    // NOVO MÉTODO: Otimização para uma demanda específica
    @Override
    public ProductionSuggestionDto calculateOptimalProductionForDemand(OptimizationRequestDto request) {
        Product product = productRepository.findByIdWithCompositions(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", request.getProductId()));
        
        int requestedQuantity = request.getQuantity();
        int maxPossibleQuantity = calculateMaximumQuantityForSingleProduct(product);

        if (requestedQuantity > maxPossibleQuantity) {
            throw new BusinessException(String.format(
                "Cannot produce %d units of product %s. Maximum possible is %d units with current stock.",
                requestedQuantity, product.getName(), maxPossibleQuantity
            ));
        }

        // Se a quantidade solicitada é viável, crie a sugestão
        ProductionSuggestionDto suggestion = new ProductionSuggestionDto(
            product.getId(),
            product.getCode(),
            product.getName(),
            product.getValue(),
            requestedQuantity // A quantidade sugerida é a solicitada, pois é viável
        );
        suggestion.setMaterialsUsed(calculateMaterialUsage(product, requestedQuantity));
        suggestion.setReason(String.format("Requested quantity (%d) is feasible with current stock.", requestedQuantity));
        
        return suggestion;
    }

    @Override
    public boolean canProduceQuantity(Long productId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            return false;
        }
        Product product = productRepository.findByIdWithCompositions(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        return calculateMaximumQuantityForSingleProduct(product) >= quantity;
    }

    // Core optimization algorithm - Greedy approach for maximum value
    private List<ProductionSuggestionDto> optimizeProductionForMaximumValue(List<Product> products) {
        // Create a copy of current stock to simulate usage
        Map<Long, BigDecimal> availableStock = createStockSnapshot();
        
        // Calculate potential for each product
        List<ProductCandidate> candidates = products.stream()
                .map(product -> new ProductCandidate(product, calculateMaximumQuantity(product, availableStock)))
                .filter(candidate -> candidate.maxQuantity > 0)
                .sorted((a, b) -> {
                    // Sort by value per unit descending (greedy approach for maximum total value)
                    BigDecimal valuePerUnitA = a.product.getValue();
                    BigDecimal valuePerUnitB = b.product.getValue();
                    int valueComparison = valuePerUnitB.compareTo(valuePerUnitA);
                    // If values are equal, prioritize products with higher max quantity
                    if (valueComparison == 0) {
                        return Integer.compare(b.maxQuantity, a.maxQuantity);
                    }
                    
                    return valueComparison;
                })
                .collect(Collectors.toList());

        List<ProductionSuggestionDto> suggestions = new ArrayList<>();
        
        // Greedy selection: pick products in order of value priority
        for (ProductCandidate candidate : candidates) {
            int feasibleQuantity = calculateMaximumQuantity(candidate.product, availableStock);
            
            if (feasibleQuantity > 0) {
                // Consume materials from available stock
                consumeMaterials(candidate.product, feasibleQuantity, availableStock);
                
                ProductionSuggestionDto suggestion = new ProductionSuggestionDto(
                        candidate.product.getId(),
                        candidate.product.getCode(),
                        candidate.product.getName(),
                        candidate.product.getValue(),
                        feasibleQuantity
                );
                
                suggestion.setMaterialsUsed(calculateMaterialUsageWithRemainingStock(
                        candidate.product, feasibleQuantity, availableStock));
                suggestion.setReason("Optimized for maximum total value");
                
                suggestions.add(suggestion);
            }
        }
        
        // Sort final suggestions by total value descending
        suggestions.sort((a, b) -> b.getTotalValue().compareTo(a.getTotalValue()));
        
        return suggestions;
    }

    private Map<Long, BigDecimal> createStockSnapshot() {
        return rawMaterialRepository.findAll().stream()
                .collect(Collectors.toMap(
                        RawMaterial::getId,
                        RawMaterial::getQuantityInStock,
                        (existing, replacement) -> existing,
                        HashMap::new
                ));
    }

    private int calculateMaximumQuantity(Product product, Map<Long, BigDecimal> availableStock) {
        if (product.getCompositions().isEmpty()) {
            return 0;
        }
        int maxQuantity = Integer.MAX_VALUE;
        
        for (ProductComposition composition : product.getCompositions()) {
            Long rawMaterialId = composition.getRawMaterial().getId();
            BigDecimal availableQuantity = availableStock.getOrDefault(rawMaterialId, BigDecimal.ZERO);
            BigDecimal neededPerUnit = composition.getQuantityNeeded();
            
            if (neededPerUnit.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            
            int possibleUnits = availableQuantity.divide(neededPerUnit, 0, RoundingMode.DOWN).intValue();
            maxQuantity = Math.min(maxQuantity, possibleUnits);
        }
        
        return maxQuantity == Integer.MAX_VALUE ? 0 : maxQuantity;
    }

    private int calculateMaximumQuantityForSingleProduct(Product product) {
        Map<Long, BigDecimal> currentStock = createStockSnapshot();
        return calculateMaximumQuantity(product, currentStock);
    }

    private void consumeMaterials(Product product, int quantity, Map<Long, BigDecimal> availableStock) {
        for (ProductComposition composition : product.getCompositions()) {
            Long rawMaterialId = composition.getRawMaterial().getId();
            BigDecimal totalNeeded = composition.getQuantityNeeded().multiply(new BigDecimal(quantity));
            
            BigDecimal currentAvailable = availableStock.getOrDefault(rawMaterialId, BigDecimal.ZERO);
            BigDecimal remaining = currentAvailable.subtract(totalNeeded);
            
            availableStock.put(rawMaterialId, remaining.max(BigDecimal.ZERO));
        }
    }

    private List<MaterialUsageDto> calculateMaterialUsage(Product product, int quantity) {
        Map<Long, BigDecimal> currentStock = createStockSnapshot();
        return calculateMaterialUsageWithRemainingStock(product, quantity, currentStock);
    }

    private List<MaterialUsageDto> calculateMaterialUsageWithRemainingStock(
            Product product, int quantity, Map<Long, BigDecimal> availableStock) {
        
        List<MaterialUsageDto> usageList = new ArrayList<>();
        
        for (ProductComposition composition : product.getCompositions()) {
            RawMaterial rawMaterial = composition.getRawMaterial();
            BigDecimal quantityUsed = composition.getQuantityNeeded().multiply(new BigDecimal(quantity));
            BigDecimal currentAvailable = availableStock.getOrDefault(rawMaterial.getId(), BigDecimal.ZERO);
            BigDecimal remaining = currentAvailable.subtract(quantityUsed).max(BigDecimal.ZERO);
            
            MaterialUsageDto usage = new MaterialUsageDto(
                    rawMaterial.getId(),
                    rawMaterial.getCode(),
                    rawMaterial.getName(),
                    quantityUsed,
                    remaining,
                    rawMaterial.getUnit()
            );
            
            usageList.add(usage);
        }
        
        return usageList;
    }

    // Helper class for optimization algorithm
    private static class ProductCandidate {
        final Product product;
        final int maxQuantity;
        
        ProductCandidate(Product product, int maxQuantity) {
            this.product = product;
            this.maxQuantity = maxQuantity;
        }
    }
}

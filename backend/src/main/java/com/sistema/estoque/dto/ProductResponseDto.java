package com.sistema.estoque.dto;

import com.sistema.estoque.entity.Product;
import com.sistema.estoque.entity.ProductComposition;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class ProductResponseDto {

    private Long id;
    private String code;
    private String name;
    private BigDecimal value;
    private List<ProductCompositionDto> compositions;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public ProductResponseDto() {}

    public ProductResponseDto(Product product) {
        this.id = product.getId();
        this.code = product.getCode();
        this.name = product.getName();
        this.value = product.getValue();
        this.createdAt = product.getCreatedAt();
        this.updatedAt = product.getUpdatedAt();
        this.compositions = product.getCompositions().stream()
                .map(this::mapToCompositionDto)
                .collect(Collectors.toList());
    }

    private ProductCompositionDto mapToCompositionDto(ProductComposition composition) {
        ProductCompositionDto dto = new ProductCompositionDto();
        dto.setRawMaterialId(composition.getRawMaterial().getId());
        dto.setRawMaterialCode(composition.getRawMaterial().getCode());
        dto.setRawMaterialName(composition.getRawMaterial().getName());
        dto.setRawMaterialUnit(composition.getRawMaterial().getUnit());
        dto.setQuantityNeeded(composition.getQuantityNeeded());
        return dto;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getValue() {
        return value;
    }

    public void setValue(BigDecimal value) {
        this.value = value;
    }

    public List<ProductCompositionDto> getCompositions() {
        return compositions;
    }

    public void setCompositions(List<ProductCompositionDto> compositions) {
        this.compositions = compositions;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
package com.sistema.estoque.dto;

import com.sistema.estoque.entity.RawMaterial;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class RawMaterialResponseDto {

    private Long id;
    private String code;
    private String name;
    private BigDecimal quantityInStock;
    private String unit;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public RawMaterialResponseDto() {}

    public RawMaterialResponseDto(RawMaterial rawMaterial) {
        this.id = rawMaterial.getId();
        this.code = rawMaterial.getCode();
        this.name = rawMaterial.getName();
        this.quantityInStock = rawMaterial.getQuantityInStock();
        this.unit = rawMaterial.getUnit();
        this.createdAt = rawMaterial.getCreatedAt();
        this.updatedAt = rawMaterial.getUpdatedAt();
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

    public BigDecimal getQuantityInStock() {
        return quantityInStock;
    }

    public void setQuantityInStock(BigDecimal quantityInStock) {
        this.quantityInStock = quantityInStock;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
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
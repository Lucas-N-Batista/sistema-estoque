package com.sistema.estoque.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public class ProductCompositionDto {

    @NotNull(message = "Raw material ID is required")
    private Long rawMaterialId;

    private String rawMaterialCode;
    private String rawMaterialName;
    private String rawMaterialUnit;

    @NotNull(message = "Quantity needed is required")
    @Positive(message = "Quantity needed must be positive")
    private BigDecimal quantityNeeded;

    // Constructors
    public ProductCompositionDto() {}

    public ProductCompositionDto(Long rawMaterialId, BigDecimal quantityNeeded) {
        this.rawMaterialId = rawMaterialId;
        this.quantityNeeded = quantityNeeded;
    }

    // Getters and Setters
    public Long getRawMaterialId() {
        return rawMaterialId;
    }

    public void setRawMaterialId(Long rawMaterialId) {
        this.rawMaterialId = rawMaterialId;
    }

    public String getRawMaterialCode() {
        return rawMaterialCode;
    }

    public void setRawMaterialCode(String rawMaterialCode) {
        this.rawMaterialCode = rawMaterialCode;
    }

    public String getRawMaterialName() {
        return rawMaterialName;
    }

    public void setRawMaterialName(String rawMaterialName) {
        this.rawMaterialName = rawMaterialName;
    }

    public String getRawMaterialUnit() {
        return rawMaterialUnit;
    }

    public void setRawMaterialUnit(String rawMaterialUnit) {
        this.rawMaterialUnit = rawMaterialUnit;
    }

    public BigDecimal getQuantityNeeded() {
        return quantityNeeded;
    }

    public void setQuantityNeeded(BigDecimal quantityNeeded) {
        this.quantityNeeded = quantityNeeded;
    }
}
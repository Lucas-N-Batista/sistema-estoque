package com.sistema.estoque.dto;

import java.math.BigDecimal;
import java.util.List;

public class ProductionSuggestionDto {

    private Long productId;
    private String productCode;
    private String productName;
    private BigDecimal productValue;
    private Integer maxQuantityPossible;
    private BigDecimal totalValue;
    private List<MaterialUsageDto> materialsUsed;
    private String reason;

    // Constructors
    public ProductionSuggestionDto() {}

    public ProductionSuggestionDto(Long productId, String productCode, String productName, 
                                  BigDecimal productValue, Integer maxQuantityPossible) {
        this.productId = productId;
        this.productCode = productCode;
        this.productName = productName;
        this.productValue = productValue;
        this.maxQuantityPossible = maxQuantityPossible;
        this.totalValue = productValue.multiply(new BigDecimal(maxQuantityPossible));
    }

    // Getters and Setters
    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public BigDecimal getProductValue() {
        return productValue;
    }

    public void setProductValue(BigDecimal productValue) {
        this.productValue = productValue;
    }

    public Integer getMaxQuantityPossible() {
        return maxQuantityPossible;
    }

    public void setMaxQuantityPossible(Integer maxQuantityPossible) {
        this.maxQuantityPossible = maxQuantityPossible;
    }

    public BigDecimal getTotalValue() {
        return totalValue;
    }

    public void setTotalValue(BigDecimal totalValue) {
        this.totalValue = totalValue;
    }

    public List<MaterialUsageDto> getMaterialsUsed() {
        return materialsUsed;
    }

    public void setMaterialsUsed(List<MaterialUsageDto> materialsUsed) {
        this.materialsUsed = materialsUsed;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    // Helper class for material usage
    public static class MaterialUsageDto {
        private Long rawMaterialId;
        private String rawMaterialCode;
        private String rawMaterialName;
        private BigDecimal quantityUsed;
        private BigDecimal quantityRemaining;
        private String unit;

        // Constructors
        public MaterialUsageDto() {}

        public MaterialUsageDto(Long rawMaterialId, String rawMaterialCode, String rawMaterialName,
                               BigDecimal quantityUsed, BigDecimal quantityRemaining, String unit) {
            this.rawMaterialId = rawMaterialId;
            this.rawMaterialCode = rawMaterialCode;
            this.rawMaterialName = rawMaterialName;
            this.quantityUsed = quantityUsed;
            this.quantityRemaining = quantityRemaining;
            this.unit = unit;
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

        public BigDecimal getQuantityUsed() {
            return quantityUsed;
        }

        public void setQuantityUsed(BigDecimal quantityUsed) {
            this.quantityUsed = quantityUsed;
        }

        public BigDecimal getQuantityRemaining() {
            return quantityRemaining;
        }

        public void setQuantityRemaining(BigDecimal quantityRemaining) {
            this.quantityRemaining = quantityRemaining;
        }

        public String getUnit() {
            return unit;
        }

        public void setUnit(String unit) {
            this.unit = unit;
        }
    }
}
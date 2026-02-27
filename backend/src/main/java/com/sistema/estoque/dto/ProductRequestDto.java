package com.sistema.estoque.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.List;

public class ProductRequestDto {

    @NotBlank(message = "Code is required")
    private String code;

    @NotBlank(message = "Name is required")
    private String name;

    @NotNull(message = "Value is required")
    @Positive(message = "Value must be positive")
    private BigDecimal value;

    @NotEmpty(message = "Product must have at least one composition")
    @Valid
    private List<ProductCompositionDto> compositions;

    // Constructors
    public ProductRequestDto() {}

    public ProductRequestDto(String code, String name, BigDecimal value, List<ProductCompositionDto> compositions) {
        this.code = code;
        this.name = name;
        this.value = value;
        this.compositions = compositions;
    }

    // Getters and Setters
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
}
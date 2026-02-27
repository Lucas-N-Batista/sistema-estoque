package com.sistema.estoque.service;

import com.sistema.estoque.dto.RawMaterialRequestDto;
import com.sistema.estoque.dto.RawMaterialResponseDto;
import java.math.BigDecimal;
import java.util.List;

public interface RawMaterialService {

    RawMaterialResponseDto create(RawMaterialRequestDto request);

    RawMaterialResponseDto update(Long id, RawMaterialRequestDto request);

    RawMaterialResponseDto findById(Long id);

    RawMaterialResponseDto findByCode(String code);

    List<RawMaterialResponseDto> findAll();

    List<RawMaterialResponseDto> findByNameContaining(String name);

    List<RawMaterialResponseDto> findLowStockItems(BigDecimal threshold);

    void deleteById(Long id);

    boolean existsByCode(String code);

    void updateStock(Long id, BigDecimal newQuantity);
}

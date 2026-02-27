package com.sistema.estoque.service;

import com.sistema.estoque.dto.ProductRequestDto;
import com.sistema.estoque.dto.ProductResponseDto;
import java.util.List;

public interface ProductService {

    ProductResponseDto create(ProductRequestDto request);

    ProductResponseDto update(Long id, ProductRequestDto request);

    ProductResponseDto findById(Long id);

    ProductResponseDto findByCode(String code);

    List<ProductResponseDto> findAll();

    List<ProductResponseDto> findByNameContaining(String name);

    void deleteById(Long id);

    boolean existsByCode(String code);

    List<ProductResponseDto> findAllWithCompositions();
}

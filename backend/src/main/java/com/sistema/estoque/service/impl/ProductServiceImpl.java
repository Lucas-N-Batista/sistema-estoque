package com.sistema.estoque.service.impl;

import com.sistema.estoque.dto.ProductCompositionDto;
import com.sistema.estoque.dto.ProductRequestDto;
import com.sistema.estoque.dto.ProductResponseDto;
import com.sistema.estoque.entity.Product;
import com.sistema.estoque.entity.ProductComposition;
import com.sistema.estoque.entity.RawMaterial;
import com.sistema.estoque.exception.BusinessException;
import com.sistema.estoque.exception.ResourceNotFoundException;
import com.sistema.estoque.repository.ProductCompositionRepository;
import com.sistema.estoque.repository.ProductRepository;
import com.sistema.estoque.repository.RawMaterialRepository;
import com.sistema.estoque.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final RawMaterialRepository rawMaterialRepository;
    private final ProductCompositionRepository compositionRepository;

    @Autowired
    public ProductServiceImpl(ProductRepository productRepository, 
                             RawMaterialRepository rawMaterialRepository,
                             ProductCompositionRepository compositionRepository) {
        this.productRepository = productRepository;
        this.rawMaterialRepository = rawMaterialRepository;
        this.compositionRepository = compositionRepository;
    }

    @Override
    public ProductResponseDto create(ProductRequestDto request) {
        validateCreateRequest(request);
        
        if (existsByCode(request.getCode())) {
            throw new BusinessException("Product with code '" + request.getCode() + "' already exists");
        }

        Product product = new Product(request.getCode(), request.getName(), request.getValue());

        try {
            Product savedProduct = productRepository.save(product);
            createProductCompositions(savedProduct, request.getCompositions());
            
            // Fetch the product with compositions to return complete data
            Product productWithCompositions = productRepository.findByIdWithCompositions(savedProduct.getId())
                    .orElseThrow(() -> new BusinessException("Failed to retrieve created product"));
            
            return new ProductResponseDto(productWithCompositions);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException("Failed to create product: " + e.getMessage());
        }
    }

    @Override
    public ProductResponseDto update(Long id, ProductRequestDto request) {
        validateUpdateRequest(id, request);

        Product existingProduct = findEntityById(id);
        
        // Check if code is being changed and if new code already exists
        if (!existingProduct.getCode().equals(request.getCode()) && existsByCode(request.getCode())) {
            throw new BusinessException("Product with code '" + request.getCode() + "' already exists");
        }

        existingProduct.setCode(request.getCode());
        existingProduct.setName(request.getName());
        existingProduct.setValue(request.getValue());

        try {
            Product updatedProduct = productRepository.save(existingProduct);
            
            // Update compositions
            updateProductCompositions(updatedProduct, request.getCompositions());
            
            // Fetch the product with updated compositions
            Product productWithCompositions = productRepository.findByIdWithCompositions(updatedProduct.getId())
                    .orElseThrow(() -> new BusinessException("Failed to retrieve updated product"));
            
            return new ProductResponseDto(productWithCompositions);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException("Failed to update product: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponseDto findById(Long id) {
        Product product = productRepository.findByIdWithCompositions(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
        return new ProductResponseDto(product);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponseDto findByCode(String code) {
        Product product = productRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "code", code));
        
        // Load compositions separately if needed
        Product productWithCompositions = productRepository.findByIdWithCompositions(product.getId())
                .orElseThrow(() -> new BusinessException("Failed to load product compositions"));
        
        return new ProductResponseDto(productWithCompositions);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponseDto> findAll() {
        return productRepository.findAllWithCompositions().stream()
                .map(ProductResponseDto::new)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponseDto> findByNameContaining(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new BusinessException("Search name cannot be empty");
        }
        
        return productRepository.findByNameContainingIgnoreCase(name.trim()).stream()
                .map(product -> {
                    Product productWithCompositions = productRepository.findByIdWithCompositions(product.getId())
                            .orElse(product);
                    return new ProductResponseDto(productWithCompositions);
                })
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        if (id == null) {
            throw new BusinessException("ID cannot be null");
        }
        
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product", "id", id);
        }

        try {
            // Delete compositions first (due to foreign key constraints)
            compositionRepository.deleteByProductId(id);
            productRepository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException("Failed to delete product: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return false;
        }
        return productRepository.existsByCode(code.trim());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponseDto> findAllWithCompositions() {
        return productRepository.findAllWithCompositions().stream()
                .map(ProductResponseDto::new)
                .collect(Collectors.toList());
    }

    // Private helper methods
    private Product findEntityById(Long id) {
        if (id == null) {
            throw new BusinessException("ID cannot be null");
        }
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
    }

    private void createProductCompositions(Product product, List<ProductCompositionDto> compositionDtos) {
        validateCompositions(compositionDtos);
        
        for (ProductCompositionDto dto : compositionDtos) {
            RawMaterial rawMaterial = rawMaterialRepository.findById(dto.getRawMaterialId())
                    .orElseThrow(() -> new ResourceNotFoundException("Raw Material", "id", dto.getRawMaterialId()));
            
            ProductComposition composition = new ProductComposition(product, rawMaterial, dto.getQuantityNeeded());
            product.addComposition(composition);
        }
    }

    private void updateProductCompositions(Product product, List<ProductCompositionDto> compositionDtos) {
        validateCompositions(compositionDtos);
        
        // Remove existing compositions
        compositionRepository.deleteByProductId(product.getId());
        product.getCompositions().clear();
        
        // Add new compositions
        createProductCompositions(product, compositionDtos);
    }

    private void validateCreateRequest(ProductRequestDto request) {
        if (request == null) {
            throw new BusinessException("Request cannot be null");
        }
        validateCommonFields(request);
        validateCompositions(request.getCompositions());
    }

    private void validateUpdateRequest(Long id, ProductRequestDto request) {
        if (id == null) {
            throw new BusinessException("ID cannot be null");
        }
        if (request == null) {
            throw new BusinessException("Request cannot be null");
        }
        validateCommonFields(request);
        validateCompositions(request.getCompositions());
    }

    private void validateCommonFields(ProductRequestDto request) {
        if (request.getCode() != null) {
            request.setCode(request.getCode().trim());
        }
        if (request.getName() != null) {
            request.setName(request.getName().trim());
        }
    }

    private void validateCompositions(List<ProductCompositionDto> compositions) {
        if (compositions == null || compositions.isEmpty()) {
            throw new BusinessException("Product must have at least one composition");
        }
        
        // Check for duplicate raw materials in compositions
        Set<Long> rawMaterialIds = new HashSet<>();
        for (ProductCompositionDto composition : compositions) {
            if (!rawMaterialIds.add(composition.getRawMaterialId())) {
                throw new BusinessException("Duplicate raw material found in product composition");
            }
        }
    }
}
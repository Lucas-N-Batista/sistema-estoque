package com.sistema.estoque.service.impl;

import com.sistema.estoque.dto.RawMaterialRequestDto;
import com.sistema.estoque.dto.RawMaterialResponseDto;
import com.sistema.estoque.entity.RawMaterial;
import com.sistema.estoque.exception.BusinessException;
import com.sistema.estoque.exception.ResourceNotFoundException;
import com.sistema.estoque.repository.RawMaterialRepository;
import com.sistema.estoque.service.RawMaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class RawMaterialServiceImpl implements RawMaterialService {

    private final RawMaterialRepository rawMaterialRepository;

    @Autowired
    public RawMaterialServiceImpl(RawMaterialRepository rawMaterialRepository) {
        this.rawMaterialRepository = rawMaterialRepository;
    }

    @Override
    public RawMaterialResponseDto create(RawMaterialRequestDto request) {
        validateCreateRequest(request);
        
        if (existsByCode(request.getCode())) {
            throw new BusinessException("Raw material with code '" + request.getCode() + "' already exists");
        }

        RawMaterial rawMaterial = new RawMaterial(
                request.getCode(),
                request.getName(),
                request.getQuantityInStock(),
                request.getUnit()
        );

        try {
            RawMaterial savedRawMaterial = rawMaterialRepository.save(rawMaterial);
            return new RawMaterialResponseDto(savedRawMaterial);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException("Failed to create raw material: " + e.getMessage());
        }
    }

    @Override
    public RawMaterialResponseDto update(Long id, RawMaterialRequestDto request) {
        validateUpdateRequest(id, request);

        RawMaterial existingRawMaterial = findEntityById(id);
        
        // Check if code is being changed and if new code already exists
        if (!existingRawMaterial.getCode().equals(request.getCode()) && existsByCode(request.getCode())) {
            throw new BusinessException("Raw material with code '" + request.getCode() + "' already exists");
        }

        existingRawMaterial.setCode(request.getCode());
        existingRawMaterial.setName(request.getName());
        existingRawMaterial.setQuantityInStock(request.getQuantityInStock());
        existingRawMaterial.setUnit(request.getUnit());

        try {
            RawMaterial updatedRawMaterial = rawMaterialRepository.save(existingRawMaterial);
            return new RawMaterialResponseDto(updatedRawMaterial);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException("Failed to update raw material: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public RawMaterialResponseDto findById(Long id) {
        RawMaterial rawMaterial = findEntityById(id);
        return new RawMaterialResponseDto(rawMaterial);
    }

    @Override
    @Transactional(readOnly = true)
    public RawMaterialResponseDto findByCode(String code) {
        RawMaterial rawMaterial = rawMaterialRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Raw Material", "code", code));
        return new RawMaterialResponseDto(rawMaterial);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RawMaterialResponseDto> findAll() {
        return rawMaterialRepository.findAll().stream()
                .map(RawMaterialResponseDto::new)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RawMaterialResponseDto> findByNameContaining(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new BusinessException("Search name cannot be empty");
        }
        
        return rawMaterialRepository.findByNameContainingIgnoreCase(name.trim()).stream()
                .map(RawMaterialResponseDto::new)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RawMaterialResponseDto> findLowStockItems(BigDecimal threshold) {
        if (threshold == null || threshold.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Threshold must be a positive number");
        }
        
        return rawMaterialRepository.findLowStockItems(threshold).stream()
                .map(RawMaterialResponseDto::new)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        if (id == null) {
            throw new BusinessException("ID cannot be null");
        }
        
        if (!rawMaterialRepository.existsById(id)) {
            throw new ResourceNotFoundException("Raw Material", "id", id);
        }

        try {
            rawMaterialRepository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException("Cannot delete raw material that is being used in product compositions");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return false;
        }
        return rawMaterialRepository.existsByCode(code.trim());
    }

    @Override
    public void updateStock(Long id, BigDecimal newQuantity) {
        if (newQuantity == null || newQuantity.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Quantity must be a positive number");
        }
        
        RawMaterial rawMaterial = findEntityById(id);
        rawMaterial.setQuantityInStock(newQuantity);
        rawMaterialRepository.save(rawMaterial);
    }

    // Private helper methods
    private RawMaterial findEntityById(Long id) {
        if (id == null) {
            throw new BusinessException("ID cannot be null");
        }
        return rawMaterialRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Raw Material", "id", id));
    }

    private void validateCreateRequest(RawMaterialRequestDto request) {
        if (request == null) {
            throw new BusinessException("Request cannot be null");
        }
        validateCommonFields(request);
    }

    private void validateUpdateRequest(Long id, RawMaterialRequestDto request) {
        if (id == null) {
            throw new BusinessException("ID cannot be null");
        }
        if (request == null) {
            throw new BusinessException("Request cannot be null");
        }
        validateCommonFields(request);
    }

    private void validateCommonFields(RawMaterialRequestDto request) {
        if (request.getCode() != null) {
            request.setCode(request.getCode().trim());
        }
        if (request.getName() != null) {
            request.setName(request.getName().trim());
        }
        if (request.getUnit() != null) {
            request.setUnit(request.getUnit().trim());
        }
    }
}
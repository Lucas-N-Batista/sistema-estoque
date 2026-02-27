package com.sistema.estoque.repository;

import com.sistema.estoque.entity.RawMaterial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface RawMaterialRepository extends JpaRepository<RawMaterial, Long> {

    Optional<RawMaterial> findByCode(String code);

    boolean existsByCode(String code);

    @Query("SELECT rm FROM RawMaterial rm WHERE rm.quantityInStock >= :minQuantity")
    List<RawMaterial> findByQuantityInStockGreaterThanEqual(@Param("minQuantity") BigDecimal minQuantity);

    @Query("SELECT rm FROM RawMaterial rm WHERE LOWER(rm.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<RawMaterial> findByNameContainingIgnoreCase(@Param("name") String name);

    @Query("SELECT rm FROM RawMaterial rm WHERE rm.quantityInStock < :threshold")
    List<RawMaterial> findLowStockItems(@Param("threshold") BigDecimal threshold);
}
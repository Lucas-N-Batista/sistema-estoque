package com.sistema.estoque.repository;

import com.sistema.estoque.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByCode(String code);

    boolean existsByCode(String code);

    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Product> findByNameContainingIgnoreCase(@Param("name") String name);

    @Query("SELECT p FROM Product p WHERE p.value BETWEEN :minValue AND :maxValue")
    List<Product> findByValueBetween(@Param("minValue") BigDecimal minValue, @Param("maxValue") BigDecimal maxValue);

    @Query("SELECT DISTINCT p FROM Product p LEFT JOIN FETCH p.compositions pc LEFT JOIN FETCH pc.rawMaterial")
    List<Product> findAllWithCompositions();

    @Query("SELECT p FROM Product p LEFT JOIN FETCH p.compositions pc LEFT JOIN FETCH pc.rawMaterial WHERE p.id = :id")
    Optional<Product> findByIdWithCompositions(@Param("id") Long id);
}
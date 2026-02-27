package com.sistema.estoque.repository;

import com.sistema.estoque.entity.ProductComposition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductCompositionRepository extends JpaRepository<ProductComposition, Long> {

    List<ProductComposition> findByProductId(Long productId);

    List<ProductComposition> findByRawMaterialId(Long rawMaterialId);

    @Query("SELECT pc FROM ProductComposition pc WHERE pc.product.id = :productId AND pc.rawMaterial.id = :rawMaterialId")
    Optional<ProductComposition> findByProductIdAndRawMaterialId(@Param("productId") Long productId, 
                                                                 @Param("rawMaterialId") Long rawMaterialId);

    @Query("SELECT pc FROM ProductComposition pc " +
           "JOIN FETCH pc.product p " +
           "JOIN FETCH pc.rawMaterial rm")
    List<ProductComposition> findAllWithProductAndRawMaterial();

    void deleteByProductId(Long productId);
}
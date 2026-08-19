package com.lojamoda.xunim.repository;

import com.lojamoda.xunim.entity.ProductMedia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductMediaRepository extends JpaRepository<ProductMedia, Long> {

    List<ProductMedia> findByProductId(Long productId);

    @Modifying
    @Query("UPDATE ProductMedia m SET m.isPrimary = false WHERE m.product.id = :productId AND m.id <> :excludeId")
    void clearPrimaryExcept(@Param("productId") Long productId, @Param("excludeId") Long excludeId);
}

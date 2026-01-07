package com.example.perm.repo;

import com.example.perm.entity.OptionEntity;
import com.example.perm.entity.PriceBookEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PriceBookRepository extends JpaRepository<PriceBookEntity, String> {
    Page<PriceBookEntity> findByProductType(String productType, Pageable pageable);
    Page<PriceBookEntity> findByProductTypeAndDeptOption_Id(String productType, String deptOptionId, Pageable pageable);
    Optional<PriceBookEntity> findByDeptOptionAndProductTypeAndProductId(OptionEntity deptOption, String productType, String productId);
}


package com.tanlinh.shopease.specification;

import com.tanlinh.shopease.entities.Product;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


public class ProductSpecification {
    public static Specification<Product> hasCategoryId(UUID categorId){
        return  (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("category").get("id"),categorId);
    }

    public static Specification<Product> hasCategoryTypeId(UUID typeId){
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("categoryType").get("id"),typeId);
    }

    public static Specification<Product> hasSearchKeyword(String search) {
        return (root, query, cb) -> {
            if (search == null || search.trim().isEmpty()) {
                return cb.conjunction();
            }
            String searchPattern = "%" + search.toLowerCase() + "%";
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.like(cb.lower(root.get("name")), searchPattern));
            predicates.add(cb.like(cb.lower(root.get("description")), searchPattern));
            predicates.add(cb.like(cb.lower(root.get("brand")), searchPattern));
            return cb.or(predicates.toArray(new Predicate[0]));
        };
    }
}

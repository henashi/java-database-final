package com.project.code.Repo;

import com.project.code.Model.Review;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends MongoRepository<Review, String> {
// 1. Add the repository interface:
//    - Extend MongoRepository<Review, String> to inherit basic CRUD functionality for MongoDB operations.
//    - This allows the repository to perform operations like save, delete, update, and find without having to implement these methods manually.

// Example: public interface ReviewRepository extends MongoRepository<Review, String> {}

// 2. Add custom query methods:
//    - **findByStoreIdAndProductId**:
//      - This method will retrieve reviews for a specific product and store.
//      - Return type: List<Review>
//      - Parameters: Long storeId, Long productId

// Example: public List<Review> findByStoreIdAndProductId(Long storeId, Long productId);
    @Query("SELECT r FROM Review r where r.store_id = :storeId and r.product_id = :productId")
    List<Review> findByStoreIdAndProductId(@Param("storeId") Long storeId,@Param("productId")  Long productId);
}

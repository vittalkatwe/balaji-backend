package in.balajiordersheet.backend.Repository;

import in.balajiordersheet.backend.Entity.ProductInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductInfoRepository extends JpaRepository<ProductInfo, Long> {

    // Find product by name and MRP (for exact match)
    Optional<ProductInfo> findByProductNameAndMrp(String productName, Double mrp);

    // Find products by name (case-insensitive)
    @Query("SELECT p FROM ProductInfo p WHERE LOWER(p.productName) = LOWER(:productName)")
    List<ProductInfo> findByProductNameIgnoreCase(@Param("productName") String productName);

    // Search products by name (partial match)
    @Query("SELECT p FROM ProductInfo p WHERE LOWER(p.productName) LIKE LOWER(CONCAT('%', :productName, '%'))")
    List<ProductInfo> searchByProductName(@Param("productName") String productName);

    // Find products by MRP range
    @Query("SELECT p FROM ProductInfo p WHERE p.mrp BETWEEN :minMrp AND :maxMrp ORDER BY p.productName")
    List<ProductInfo> findByMrpRange(@Param("minMrp") Double minMrp, @Param("maxMrp") Double maxMrp);

    // Find all products ordered by name
    List<ProductInfo> findAllByOrderByProductNameAsc();

    // Check if product exists by name and MRP
    boolean existsByProductNameAndMrp(String productName, Double mrp);
}
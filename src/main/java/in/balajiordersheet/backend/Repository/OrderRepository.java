package in.balajiordersheet.backend.Repository;

import in.balajiordersheet.backend.Entity.AppUser;
import in.balajiordersheet.backend.Entity.Order;
import in.balajiordersheet.backend.Entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // Find orders by user
    List<Order> findByUserOrderByCreatedAtDesc(AppUser user);

    Page<Order> findByUserOrderByCreatedAtDesc(AppUser user, Pageable pageable);

    // Find orders by status
    List<Order> findByStatusOrderByCreatedAtDesc(OrderStatus status);

    Page<Order> findByStatusOrderByCreatedAtDesc(OrderStatus status, Pageable pageable);

    // Find orders by user and status
    List<Order> findByUserAndStatusOrderByCreatedAtDesc(AppUser user, OrderStatus status);

    Page<Order> findByUserAndStatusOrderByCreatedAtDesc(AppUser user, OrderStatus status, Pageable pageable);

    // Find orders by customer name (for searching)
    @Query("SELECT o FROM Order o WHERE LOWER(o.custName) LIKE LOWER(CONCAT('%', :custName, '%')) ORDER BY o.createdAt DESC")
    List<Order> findByCustNameContainingIgnoreCase(@Param("custName") String custName);

    // Find orders by customer number
    List<Order> findByCustNumber(String custNumber);

    // Find orders by date range
    @Query("SELECT o FROM Order o WHERE o.createdAt BETWEEN :startDate AND :endDate ORDER BY o.createdAt DESC")
    List<Order> findByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    // Find orders by user and date range
    @Query("SELECT o FROM Order o WHERE o.user = :user AND o.createdAt BETWEEN :startDate AND :endDate ORDER BY o.createdAt DESC")
    List<Order> findByUserAndDateRange(@Param("user") AppUser user, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    // Count orders by status
    long countByStatus(OrderStatus status);

    // Count orders by user
    long countByUser(AppUser user);

    // Count orders by user and status
    long countByUserAndStatus(AppUser user, OrderStatus status);
}
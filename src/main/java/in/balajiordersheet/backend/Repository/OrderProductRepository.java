package in.balajiordersheet.backend.Repository;

import in.balajiordersheet.backend.Entity.Order;
import in.balajiordersheet.backend.Entity.OrderProduct;
import in.balajiordersheet.backend.Entity.ProductInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderProductRepository extends JpaRepository<OrderProduct, Long> {

    // Find all products in an order
    List<OrderProduct> findByOrder(Order order);

    // Find all orders containing a specific product
    List<OrderProduct> findByProduct(ProductInfo product);

    // Get total quantity ordered for a product
    @Query("SELECT SUM(op.quantityOrdered) FROM OrderProduct op WHERE op.product = :product")
    Long getTotalQuantityOrderedForProduct(@Param("product") ProductInfo product);

    // Get total quantity delivered for a product (ordered - removed)
    @Query("SELECT SUM(op.quantityOrdered - op.quantityRemoved) FROM OrderProduct op WHERE op.product = :product")
    Long getTotalQuantityDeliveredForProduct(@Param("product") ProductInfo product);

    /**
     * Bulk-delete all OrderProduct rows for a given order.
     *
     * @Modifying + JPQL ensures the DELETE is sent to the DB immediately,
     * so the flush() call in OrderService.updateOrder() safely commits the
     * deletes before new rows are inserted — avoiding unique-constraint
     * conflicts inside the same transaction.
     */
    @Modifying
    @Query("DELETE FROM OrderProduct op WHERE op.order = :order")
    void deleteByOrder(@Param("order") Order order);
}
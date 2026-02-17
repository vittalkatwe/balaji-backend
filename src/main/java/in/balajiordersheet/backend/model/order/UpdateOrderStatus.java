
package in.balajiordersheet.backend.model.order;

import in.balajiordersheet.backend.Entity.OrderStatus;

public class UpdateOrderStatus {

    private OrderStatus status;

    public UpdateOrderStatus() {}

    public UpdateOrderStatus(OrderStatus status) {
        this.status = status;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }
}

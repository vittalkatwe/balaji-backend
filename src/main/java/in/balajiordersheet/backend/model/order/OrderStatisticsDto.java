package in.balajiordersheet.backend.model.order;

public class OrderStatisticsDto {

    private Long totalOrders;
    private Long pendingOrders;
    private Long completedOrders;

    public OrderStatisticsDto() {}

    public OrderStatisticsDto(Long totalOrders, Long pendingOrders, Long completedOrders) {
        this.totalOrders = totalOrders;
        this.pendingOrders = pendingOrders;
        this.completedOrders = completedOrders;
    }

    public Long getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(Long totalOrders) {
        this.totalOrders = totalOrders;
    }

    public Long getPendingOrders() {
        return pendingOrders;
    }

    public void setPendingOrders(Long pendingOrders) {
        this.pendingOrders = pendingOrders;
    }

    public Long getCompletedOrders() {
        return completedOrders;
    }

    public void setCompletedOrders(Long completedOrders) {
        this.completedOrders = completedOrders;
    }
}
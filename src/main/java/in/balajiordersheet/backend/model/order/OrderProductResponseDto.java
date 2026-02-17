package in.balajiordersheet.backend.model.order;

public class OrderProductResponseDto {

    private Long id;
    private Long productId;
    private String productName;
    private Integer quantityOrdered;
    private Integer quantityRemoved;
    private Integer quantityDelivered;
    private Double mrp;
    private Double itemTotal;

    public OrderProductResponseDto() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Integer getQuantityOrdered() {
        return quantityOrdered;
    }

    public void setQuantityOrdered(Integer quantityOrdered) {
        this.quantityOrdered = quantityOrdered;
    }

    public Integer getQuantityRemoved() {
        return quantityRemoved;
    }

    public void setQuantityRemoved(Integer quantityRemoved) {
        this.quantityRemoved = quantityRemoved;
    }

    public Integer getQuantityDelivered() {
        return quantityDelivered;
    }

    public void setQuantityDelivered(Integer quantityDelivered) {
        this.quantityDelivered = quantityDelivered;
    }

    public Double getMrp() {
        return mrp;
    }

    public void setMrp(Double mrp) {
        this.mrp = mrp;
    }

    public Double getItemTotal() {
        return itemTotal;
    }

    public void setItemTotal(Double itemTotal) {
        this.itemTotal = itemTotal;
    }
}
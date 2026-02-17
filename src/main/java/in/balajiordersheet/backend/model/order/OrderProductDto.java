package in.balajiordersheet.backend.model.order;


import org.antlr.v4.runtime.misc.NotNull;

public class OrderProductDto {

    private String productName;

    private Integer quantityOrdered;

    private Integer quantityRemoved = 0;

    private Double mrp;

    public OrderProductDto() {}

    public OrderProductDto(String productName, Integer quantityOrdered, Integer quantityRemoved, Double mrp) {
        this.productName = productName;
        this.quantityOrdered = quantityOrdered;
        this.quantityRemoved = quantityRemoved;
        this.mrp = mrp;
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

    public Double getMrp() {
        return mrp;
    }

    public void setMrp(Double mrp) {
        this.mrp = mrp;
    }
}
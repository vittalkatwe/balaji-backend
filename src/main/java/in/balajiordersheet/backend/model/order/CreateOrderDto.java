
package in.balajiordersheet.backend.model.order;

import org.hibernate.annotations.processing.Pattern;

import java.util.List;

public class CreateOrderDto {

    private String custName;
    private String custNumber;

    private List<OrderProductDto> products;

    public CreateOrderDto() {}

    public CreateOrderDto(String custName, String custNumber, List<OrderProductDto> products) {
        this.custName = custName;
        this.custNumber = custNumber;
        this.products = products;
    }

    public String getCustName() {
        return custName;
    }

    public void setCustName(String custName) {
        this.custName = custName;
    }

    public String getCustNumber() {
        return custNumber;
    }

    public void setCustNumber(String custNumber) {
        this.custNumber = custNumber;
    }

    public List<OrderProductDto> getProducts() {
        return products;
    }

    public void setProducts(List<OrderProductDto> products) {
        this.products = products;
    }
}

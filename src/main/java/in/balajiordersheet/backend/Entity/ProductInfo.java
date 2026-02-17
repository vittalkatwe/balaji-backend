package in.balajiordersheet.backend.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;

@Entity
@Table(
        name = "product_info",
        indexes = {
                @Index(name = "idx_product_name", columnList = "productName"),
                @Index(name = "idx_product_name_mrp", columnList = "productName, mrp")
        }
)
@AllArgsConstructor
public class ProductInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String productName;

    @Column(nullable = false)
    private Integer productQuantity;

    @Column(nullable = false)
    private Double mrp;

    public ProductInfo() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Integer getProductQuantity() {
        return productQuantity;
    }

    public void setProductQuantity(Integer productQuantity) {
        this.productQuantity = productQuantity;
    }

    public Double getMrp() {
        return mrp;
    }

    public void setMrp(Double mrp) {
        this.mrp = mrp;
    }
}


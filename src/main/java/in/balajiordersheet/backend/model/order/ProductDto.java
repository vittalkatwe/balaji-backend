package in.balajiordersheet.backend.model.order;


public class ProductDto {

    private Long id;

    private String productName;

    private Integer productQuantity;

    private Double mrp;

    public ProductDto() {}

    public ProductDto(Long id, String productName, Integer productQuantity, Double mrp) {
        this.id = id;
        this.productName = productName;
        this.productQuantity = productQuantity;
        this.mrp = mrp;
    }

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
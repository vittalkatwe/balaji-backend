package in.balajiordersheet.backend.service;

import in.balajiordersheet.backend.Entity.ProductInfo;
import in.balajiordersheet.backend.Repository.ProductInfoRepository;
import in.balajiordersheet.backend.model.order.ProductDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {

    @Autowired
    private ProductInfoRepository productInfoRepository;

    /**
     * Get all products
     */
    public List<ProductDto> getAllProducts() {
        List<ProductInfo> products = productInfoRepository.findAllByOrderByProductNameAsc();
        return products.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Get product by ID
     */
    public ProductDto getProductById(Long id) {
        ProductInfo product = productInfoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        return convertToDto(product);
    }

    /**
     * Search products by name
     */
    public List<ProductDto> searchProducts(String productName) {
        List<ProductInfo> products = productInfoRepository.searchByProductName(productName);
        return products.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Create new product
     */
    @Transactional
    public ProductDto createProduct(ProductDto productDto) {
        // Check if product with same name and MRP already exists
        if (productInfoRepository.existsByProductNameAndMrp(productDto.getProductName(), productDto.getMrp())) {
            throw new RuntimeException("Product with same name and MRP already exists");
        }

        ProductInfo product = new ProductInfo();
        product.setProductName(productDto.getProductName());
        product.setProductQuantity(productDto.getProductQuantity());
        product.setMrp(productDto.getMrp());

        product = productInfoRepository.save(product);
        return convertToDto(product);
    }

    /**
     * Update product
     */
    @Transactional
    public ProductDto updateProduct(Long id, ProductDto productDto) {
        ProductInfo product = productInfoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        product.setProductName(productDto.getProductName());
        product.setProductQuantity(productDto.getProductQuantity());
        product.setMrp(productDto.getMrp());

        product = productInfoRepository.save(product);
        return convertToDto(product);
    }

    /**
     * Update product quantity
     */
    @Transactional
    public ProductDto updateProductQuantity(Long id, Integer quantity) {
        ProductInfo product = productInfoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        product.setProductQuantity(quantity);
        product = productInfoRepository.save(product);
        return convertToDto(product);
    }

    /**
     * Delete product
     */
    @Transactional
    public void deleteProduct(Long id) {
        if (!productInfoRepository.existsById(id)) {
            throw new RuntimeException("Product not found");
        }
        productInfoRepository.deleteById(id);
    }

    /**
     * Get products by MRP range
     */
    public List<ProductDto> getProductsByMrpRange(Double minMrp, Double maxMrp) {
        List<ProductInfo> products = productInfoRepository.findByMrpRange(minMrp, maxMrp);
        return products.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Convert ProductInfo entity to ProductDto
     */
    private ProductDto convertToDto(ProductInfo product) {
        ProductDto dto = new ProductDto();
        dto.setId(product.getId());
        dto.setProductName(product.getProductName());
        dto.setProductQuantity(product.getProductQuantity());
        dto.setMrp(product.getMrp());
        return dto;
    }
}
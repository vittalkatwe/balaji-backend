package in.balajiordersheet.backend.service;

import in.balajiordersheet.backend.Entity.*;
import in.balajiordersheet.backend.Repository.OrderProductRepository;
import in.balajiordersheet.backend.Repository.OrderRepository;
import in.balajiordersheet.backend.Repository.ProductInfoRepository;
import in.balajiordersheet.backend.Repository.UserRepository;
import in.balajiordersheet.backend.model.*;
import in.balajiordersheet.backend.model.order.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductInfoRepository productInfoRepository;

    @Autowired
    private OrderProductRepository orderProductRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Create a new order
     */
    @Transactional
    public OrderResponseDto createOrder(CreateOrderDto createOrderDto, String userEmail) {
        // Get the user
        AppUser user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Create the order
        Order order = new Order();
        order.setCustName(createOrderDto.getCustName());
        order.setCustNumber(createOrderDto.getCustNumber());
        order.setStatus(OrderStatus.PENDING);
        order.setUser(user);

        // Save order first to get the ID
        order = orderRepository.save(order);

        // Create order products
        List<OrderProduct> orderProducts = new ArrayList<>();

        for (OrderProductDto productDto : createOrderDto.getProducts()) {
            // Find or create product
            ProductInfo product = productInfoRepository
                    .findByProductNameAndMrp(productDto.getProductName(), productDto.getMrp())
                    .orElseGet(() -> {
                        ProductInfo newProduct = new ProductInfo();
                        newProduct.setProductName(productDto.getProductName());
                        newProduct.setMrp(productDto.getMrp());
                        newProduct.setProductQuantity(0); // Initial stock
                        return productInfoRepository.save(newProduct);
                    });

            // Create order product
            OrderProduct orderProduct = new OrderProduct();
            orderProduct.setOrder(order);
            orderProduct.setProduct(product);
            orderProduct.setQuantityOrdered(productDto.getQuantityOrdered());
            orderProduct.setQuantityRemoved(productDto.getQuantityRemoved() != null ? productDto.getQuantityRemoved() : 0);

            orderProducts.add(orderProduct);
        }

        // Save all order products
        orderProducts = orderProductRepository.saveAll(orderProducts);
        order.setOrderProducts(orderProducts);

        // Return the response
        return convertToResponseDto(order);
    }

    /**
     * Get order by ID
     */
    public OrderResponseDto getOrderById(Long orderId, String userEmail) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // Check if user has permission to view this order
        AppUser user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!order.getUser().getId().equals(user.getId()) && user.getRole() != UserRole.USER) {
            throw new RuntimeException("Unauthorized to view this order");
        }

        return convertToResponseDto(order);
    }

    /**
     * Get all orders for current user
     */
    public List<OrderResponseDto> getUserOrders(String userEmail) {
        AppUser user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Order> orders = orderRepository.findByUserOrderByCreatedAtDesc(user);
        return orders.stream()
                .map(this::convertToResponseDto)
                .collect(Collectors.toList());
    }

    /**
     * Get user orders with pagination
     */
    public Page<OrderResponseDto> getUserOrdersPaginated(String userEmail, int page, int size) {
        AppUser user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Pageable pageable = PageRequest.of(page, size);
        Page<Order> orders = orderRepository.findByUserOrderByCreatedAtDesc(user, pageable);

        return orders.map(this::convertToResponseDto);
    }

    /**
     * Get all orders (admin only)
     */
    public List<OrderResponseDto> getAllOrders(String userEmail) {
        AppUser user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != UserRole.USER) {
            throw new RuntimeException("Only admins can view all orders");
        }

        List<Order> orders = orderRepository.findAll();
        return orders.stream()
                .map(this::convertToResponseDto)
                .collect(Collectors.toList());
    }

    /**
     * Get orders by status
     */
    public List<OrderResponseDto> getOrdersByStatus(OrderStatus status, String userEmail) {
        AppUser user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Order> orders;
        if (user.getRole() == UserRole.USER) {
            orders = orderRepository.findByStatusOrderByCreatedAtDesc(status);
        } else {
            orders = orderRepository.findByUserAndStatusOrderByCreatedAtDesc(user, status);
        }

        return orders.stream()
                .map(this::convertToResponseDto)
                .collect(Collectors.toList());
    }

    /**
     * Update order status
     */
    @Transactional
    public OrderResponseDto updateOrderStatus(Long orderId, UpdateOrderStatus updateDto, String userEmail) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        AppUser user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check permissions
        if (!order.getUser().getId().equals(user.getId()) && user.getRole() != UserRole.USER) {
            throw new RuntimeException("Unauthorized to update this order");
        }

        order.setStatus(updateDto.getStatus());
        order = orderRepository.save(order);

        return convertToResponseDto(order);
    }

    /**
     * Update order details
     */
    @Transactional
    public OrderResponseDto updateOrder(Long orderId, CreateOrderDto updateDto, String userEmail) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        AppUser user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check permissions
        if (!order.getUser().getId().equals(user.getId()) && user.getRole() != UserRole.USER) {
            throw new RuntimeException("Unauthorized to update this order");
        }

        // Prevent editing a completed order
        if (order.getStatus() == OrderStatus.COMPLETED) {
            throw new RuntimeException("Cannot edit a completed order");
        }

        // Update scalar fields
        order.setCustName(updateDto.getCustName());
        order.setCustNumber(updateDto.getCustNumber());

        // IMPORTANT: Never call order.setOrderProducts(newList).
        // The @OneToMany(cascade=ALL, orphanRemoval=true) collection is a Hibernate
        // PersistentBag. Replacing it with a brand-new List detaches it from Hibernate's
        // internal tracking and causes:
        //   "A collection with cascade=all-delete-orphan was no longer referenced
        //    by the owning entity instance"
        //
        // Correct pattern: clear() the managed collection in-place so orphanRemoval
        // fires for old rows, then add() new items directly into the same collection.
        order.getOrderProducts().clear();

        for (OrderProductDto productDto : updateDto.getProducts()) {
            // Reuse an existing ProductInfo (same name + MRP) or create a new catalogue entry
            ProductInfo product = productInfoRepository
                    .findByProductNameAndMrp(productDto.getProductName(), productDto.getMrp())
                    .orElseGet(() -> {
                        ProductInfo newProduct = new ProductInfo();
                        newProduct.setProductName(productDto.getProductName());
                        newProduct.setMrp(productDto.getMrp());
                        newProduct.setProductQuantity(0);
                        return productInfoRepository.save(newProduct);
                    });

            OrderProduct orderProduct = new OrderProduct();
            orderProduct.setOrder(order);
            orderProduct.setProduct(product);
            orderProduct.setQuantityOrdered(productDto.getQuantityOrdered());
            orderProduct.setQuantityRemoved(
                    productDto.getQuantityRemoved() != null ? productDto.getQuantityRemoved() : 0);

            // Add into the existing managed collection, NOT a separate list
            order.getOrderProducts().add(orderProduct);
        }

        // Hibernate cascades the DELETEs (orphanRemoval) then INSERTs in the right order
        order = orderRepository.save(order);

        return convertToResponseDto(order);
    }

    /**
     * Delete order
     */
    @Transactional
    public void deleteOrder(Long orderId, String userEmail) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        AppUser user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check permissions
        if (!order.getUser().getId().equals(user.getId()) && user.getRole() != UserRole.USER) {
            throw new RuntimeException("Unauthorized to delete this order");
        }

        orderRepository.delete(order);
    }

    /**
     * Search orders by customer name
     */
    public List<OrderResponseDto> searchOrdersByCustomerName(String custName, String userEmail) {
        AppUser user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Order> allOrders = orderRepository.findByCustNameContainingIgnoreCase(custName);

        // Filter by user if not admin
        if (user.getRole() != UserRole.USER) {
            allOrders = allOrders.stream()
                    .filter(order -> order.getUser().getId().equals(user.getId()))
                    .collect(Collectors.toList());
        }

        return allOrders.stream()
                .map(this::convertToResponseDto)
                .collect(Collectors.toList());
    }

    /**
     * Get orders by date range
     */
    public List<OrderResponseDto> getOrdersByDateRange(LocalDateTime startDate, LocalDateTime endDate, String userEmail) {
        AppUser user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Order> orders;
        if (user.getRole() == UserRole.USER) {
            orders = orderRepository.findByDateRange(startDate, endDate);
        } else {
            orders = orderRepository.findByUserAndDateRange(user, startDate, endDate);
        }

        return orders.stream()
                .map(this::convertToResponseDto)
                .collect(Collectors.toList());
    }

    /**
     * Get order statistics
     */
    public OrderStatisticsDto getOrderStatistics(String userEmail) {
        AppUser user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        OrderStatisticsDto stats = new OrderStatisticsDto();

        if (user.getRole() == UserRole.USER) {
            stats.setTotalOrders(orderRepository.count());
            stats.setPendingOrders(orderRepository.countByStatus(OrderStatus.PENDING));
            stats.setCompletedOrders(orderRepository.countByStatus(OrderStatus.COMPLETED));
        } else {
            stats.setTotalOrders(orderRepository.countByUser(user));
            stats.setPendingOrders(orderRepository.countByUserAndStatus(user, OrderStatus.PENDING));
            stats.setCompletedOrders(orderRepository.countByUserAndStatus(user, OrderStatus.COMPLETED));
        }

        return stats;
    }

    /**
     * Convert Order entity to OrderResponseDto
     */
    private OrderResponseDto convertToResponseDto(Order order) {
        OrderResponseDto dto = new OrderResponseDto();
        dto.setId(order.getId());
        dto.setCustName(order.getCustName());
        dto.setCustNumber(order.getCustNumber());
        dto.setStatus(order.getStatus());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setLastModified(order.getLastModified());
        dto.setUserId(order.getUser().getId());
        dto.setUserEmail(order.getUser().getEmail());

        // Convert order products
        List<OrderProductResponseDto> productDtos = order.getOrderProducts().stream()
                .map(this::convertToOrderProductResponseDto)
                .collect(Collectors.toList());
        dto.setProducts(productDtos);

        // Calculate totals
        double totalAmount = productDtos.stream()
                .mapToDouble(OrderProductResponseDto::getItemTotal)
                .sum();
        int totalItems = productDtos.stream()
                .mapToInt(OrderProductResponseDto::getQuantityDelivered)
                .sum();

        dto.setTotalAmount(totalAmount);
        dto.setTotalItems(totalItems);

        return dto;
    }

    /**
     * Convert OrderProduct entity to OrderProductResponseDto
     */
    private OrderProductResponseDto convertToOrderProductResponseDto(OrderProduct orderProduct) {
        OrderProductResponseDto dto = new OrderProductResponseDto();
        dto.setId(orderProduct.getId());
        dto.setProductId(orderProduct.getProduct().getId());
        dto.setProductName(orderProduct.getProduct().getProductName());
        dto.setQuantityOrdered(orderProduct.getQuantityOrdered());
        dto.setQuantityRemoved(orderProduct.getQuantityRemoved());

        int quantityDelivered = orderProduct.getQuantityOrdered();
        dto.setQuantityDelivered(quantityDelivered);

        dto.setMrp(orderProduct.getProduct().getMrp());

        double itemTotal = quantityDelivered * orderProduct.getProduct().getMrp();
        dto.setItemTotal(itemTotal);

        return dto;
    }
}

package com.lucky.ecommerce_api.service;

import com.lucky.ecommerce_api.dto.order.CheckoutRequest;
import com.lucky.ecommerce_api.dto.order.OrderResponse;
import com.lucky.ecommerce_api.entity.Cart;
import com.lucky.ecommerce_api.entity.CartItem;
import com.lucky.ecommerce_api.entity.Order;
import com.lucky.ecommerce_api.entity.OrderItem;
import com.lucky.ecommerce_api.entity.Product;
import com.lucky.ecommerce_api.entity.User;
import com.lucky.ecommerce_api.enums.OrderStatus;
import com.lucky.ecommerce_api.exception.EmptyCartException;
import com.lucky.ecommerce_api.exception.InactiveProductException;
import com.lucky.ecommerce_api.exception.InsufficientStockException;
import com.lucky.ecommerce_api.exception.OrderNotFoundException;
import com.lucky.ecommerce_api.mapper.OrderMapper;
import com.lucky.ecommerce_api.repository.CartRepository;
import com.lucky.ecommerce_api.repository.OrderRepository;
import com.lucky.ecommerce_api.repository.ProductRepository;
import com.lucky.ecommerce_api.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.Set;
import java.util.UUID;

@Service
public class OrderService {

    private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of("createdAt", "totalAmount", "status");

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderMapper orderMapper;

    public OrderService(
            OrderRepository orderRepository,
            CartRepository cartRepository,
            ProductRepository productRepository,
            UserRepository userRepository,
            OrderMapper orderMapper
    ) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.orderMapper = orderMapper;
    }

    @Transactional
    public OrderResponse checkout(Long userId, CheckoutRequest request) {

        User user = userRepository.getReferenceById(userId);

        Cart cart = cartRepository.findWithItemsByUserId(userId)
                .orElseThrow(EmptyCartException::new);

        if (cart.getItems().isEmpty()) {
            throw new EmptyCartException();
        }

        var cartItems = cart.getItems().stream()
                .sorted(Comparator.comparing(
                        item -> item.getProduct().getId()))
                .toList();

        Order order = Order.create(
                generateOrderNumber(),
                user,
                request.getDeliveryAddress().trim()
        );

        for (CartItem cartItem : cartItems) {

            Product product = productRepository.findByIdForUpdate(
                            cartItem.getProduct().getId())
                    .orElseThrow(() ->
                            new IllegalStateException("Product no longer exists"));

            if (!product.isActive()) {
                throw new InactiveProductException(
                        "Product is inactive: " + product.getId());
            }

            int quantity = cartItem.getQuantity();

            if (product.getStockQuantity() < quantity) {
                throw new InsufficientStockException(
                        "Insufficient stock for product " + product.getId()
                                + ". Available: " + product.getStockQuantity()
                                + ", requested: " + quantity
                );
            }

            product.setStockQuantity(
                    product.getStockQuantity() - quantity);

            OrderItem orderItem = OrderItem.create(order, product, quantity);
            order.addItem(orderItem);
        }

        order.calculateTotalAmount();

        Order savedOrder = orderRepository.save(order);

        cart.getItems().clear();

        return orderMapper.toOrderResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> getMyOrders(
            Long userId,
            int page,
            int size,
            String sortBy,
            String direction
    ) {
        Pageable pageable = createPageable(page, size, sortBy, direction);

        return orderRepository.findByUser_Id(userId, pageable)
                .map(orderMapper::toOrderResponse);
    }

    @Transactional(readOnly = true)
    public OrderResponse getMyOrder(Long userId, Long orderId) {

        Order order = orderRepository
                .findByIdAndUser_Id(orderId, userId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        return orderMapper.toOrderResponse(order);
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus newStatus) {

        // Lock the order row before processing a status update.
        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        // Validate and update status before performing stock restoration.
        // Invalid transitions throw an exception without changing stock.
        order.updateStatus(newStatus);

        if (newStatus == OrderStatus.CANCELLED) {

            var items = order.getItems().stream()
                    .sorted(Comparator.comparing(OrderItem::getProductId))
                    .toList();

            for (OrderItem item : items) {

                Product product = productRepository
                        .findByIdForUpdate(item.getProductId())
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "Product no longer exists: " + item.getProductId()
                                ));

                product.setStockQuantity(
                        product.getStockQuantity() + item.getQuantity()
                );
            }
        }

        return orderMapper.toOrderResponse(order);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> getAllOrders(
            int page, int size, String sortBy, String direction
    ) {
        Pageable pageable = createPageable(page, size, sortBy, direction);

        return orderRepository.findAll(pageable)
                .map(orderMapper::toOrderResponse);
    }

    private Pageable createPageable(
            int page, int size, String sortBy, String direction
    ) {
        if (page < 0) {
            throw new IllegalArgumentException("Page number cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }

        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid order sort field: " + sortBy
            );
        }

        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Sort direction must be 'asc' or 'desc'"
            );
        }

        return PageRequest.of(
                page, size, Sort.by(sortDirection, sortBy)
        );
    }

    private String generateOrderNumber() {
        return "ORD-" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 24);
    }
}

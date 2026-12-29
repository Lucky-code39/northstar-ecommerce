package com.lucky.ecommerce_api.service;

import com.lucky.ecommerce_api.dto.cart.AddToCartRequest;
import com.lucky.ecommerce_api.dto.cart.CartResponse;
import com.lucky.ecommerce_api.dto.cart.UpdateCartItemRequest;
import com.lucky.ecommerce_api.entity.Cart;
import com.lucky.ecommerce_api.entity.CartItem;
import com.lucky.ecommerce_api.entity.Product;
import com.lucky.ecommerce_api.entity.User;
import com.lucky.ecommerce_api.exception.CartItemNotFoundException;
import com.lucky.ecommerce_api.exception.InactiveProductException;
import com.lucky.ecommerce_api.exception.InsufficientStockException;
import com.lucky.ecommerce_api.exception.ProductNotFoundException;
import com.lucky.ecommerce_api.mapper.CartMapper;
import com.lucky.ecommerce_api.repository.CartItemRepository;
import com.lucky.ecommerce_api.repository.CartRepository;
import com.lucky.ecommerce_api.repository.ProductRepository;
import com.lucky.ecommerce_api.repository.UserRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final CartMapper cartMapper;
    private final ProductRepository productRepository;
    private final CartItemRepository cartItemRepository;

    public CartService(CartRepository cartRepository,
                       UserRepository userRepository,
                       CartMapper cartMapper,
                       ProductRepository productRepository,
                       CartItemRepository cartItemRepository) {
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.cartMapper = cartMapper;
        this.productRepository = productRepository;
        this.cartItemRepository = cartItemRepository;
    }

    private Cart getOrCreateCart(User user) {
        return cartRepository.findByUser_Id(user.getId())
                .orElseGet(() -> cartRepository.save(Cart.create(user)));
    }

    @Transactional
    public CartResponse getCart(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        Cart cart = getOrCreateCart(user);

        return cartMapper.toCartResponse(cart);
    }
    @Transactional
    public CartResponse addToCart(String email, AddToCartRequest request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        Cart cart = getOrCreateCart(user);

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() ->
                        new ProductNotFoundException(request.getProductId()));

        if (!product.isActive()) {
            throw new InactiveProductException("Product is inactive");
        }

        CartItem cartItem = cartItemRepository
                .findByCart_IdAndProduct_Id(cart.getId(), product.getId())
                .orElse(null);

        int newQuantity = request.getQuantity();

        if (cartItem != null) {
            newQuantity += cartItem.getQuantity();
        }

        if (newQuantity > product.getStockQuantity()) {
            throw new InsufficientStockException(
                    "Insufficient stock. Available quantity: "
                            + product.getStockQuantity()
            );
        }

        if (cartItem != null) {
            cartItem.setQuantity(newQuantity);
        } else {
            CartItem newCartItem = CartItem.create(cart, product, newQuantity);
            cart.getItems().add(newCartItem);
            cartItemRepository.saveAndFlush(newCartItem);
        }
        cart.touch();

        return cartMapper.toCartResponse(cart);
    }
    @Transactional
    public CartResponse updateCartItem(
            String email,
            Long cartItemId,
            UpdateCartItemRequest request
    ) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        Cart cart = cartRepository.findByUser_Id(user.getId())
                .orElseThrow(() ->
                        new CartItemNotFoundException(cartItemId));

        CartItem cartItem = cartItemRepository
                .findByIdAndCart_Id(cartItemId, cart.getId())
                .orElseThrow(() ->
                        new CartItemNotFoundException(cartItemId));

        Product product = cartItem.getProduct();

        if (!product.isActive()) {
            throw new InactiveProductException("Product is inactive");
        }

        if (request.getQuantity() > product.getStockQuantity()) {
            throw new InsufficientStockException(
                    "Insufficient stock. Available quantity: "
                            + product.getStockQuantity()
            );
        }

        cartItem.setQuantity(request.getQuantity());
        cart.touch();

        return cartMapper.toCartResponse(cart);
    }
    @Transactional
    public CartResponse removeCartItem(String email, Long cartItemId) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        Cart cart = cartRepository.findByUser_Id(user.getId())
                .orElseThrow(() ->
                        new CartItemNotFoundException(cartItemId));

        CartItem cartItem = cartItemRepository
                .findByIdAndCart_Id(cartItemId, cart.getId())
                .orElseThrow(() ->
                        new CartItemNotFoundException(cartItemId));

        cart.removeItem(cartItem);

        cart.touch();
        return cartMapper.toCartResponse(cart);
    }
}
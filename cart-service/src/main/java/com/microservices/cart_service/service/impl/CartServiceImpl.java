package com.microservices.cart_service.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import com.microservices.cart_service.dto.request.BulkCartItemsRequest;
import com.microservices.cart_service.dto.request.CartCreateRequest;
import com.microservices.cart_service.dto.request.CartItemRequest;
import com.microservices.cart_service.dto.request.CheckoutRequest;
import com.microservices.cart_service.dto.request.CouponRequest;
import com.microservices.cart_service.dto.request.MergeCartRequest;
import com.microservices.cart_service.dto.response.CartCalculationResponse;
import com.microservices.cart_service.dto.response.CartResponse;
import com.microservices.cart_service.dto.response.CheckoutResponse;
import com.microservices.cart_service.dto.response.DeliveryOptionResponse;
import com.microservices.cart_service.entity.Cart;
import com.microservices.cart_service.entity.CartItem;
import com.microservices.cart_service.exception.wrapper.CartItemNotFoundException;
import com.microservices.cart_service.exception.wrapper.CartNotFoundException;
import com.microservices.cart_service.mapper.CartMapper;
import com.microservices.cart_service.repository.CartRepository;
import com.microservices.cart_service.service.CartService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private static final double TAX_RATE = 0.08;
    private static final double DEFAULT_DELIVERY_CHARGE = 100.0;

    @Override
    public CartResponse createCart(final CartCreateRequest request) {
        Cart cart = Cart.builder()
                .customerId(request.getCustomerId())
                .currency(request.getCurrency())
                .cartType(request.getCartType())
                .status("OPEN")
                .couponCode(null)
                .discountValue(0.0)
                .deliveryCharge(DEFAULT_DELIVERY_CHARGE)
                .build();

        if (request.getItems() != null) {
            request.getItems().forEach(itemRequest -> cart.addItem(CartMapper.toItem(itemRequest)));
        }

        recalculateCart(cart);
        return CartMapper.map(cartRepository.save(cart));
    }

    @Override
    public CartResponse findCartById(final Integer cartId) {
        return CartMapper.map(findCart(cartId));
    }

    @Override
    public CartResponse addItem(final Integer cartId, final CartItemRequest request) {
        Cart cart = cartRepository.findById(cartId).orElseGet(() -> {
            log.info("Cart {} not found, creating guest cart on add item", cartId);
            Cart guestCart = Cart.builder()
                    .customerId("GUEST")
                    .currency("USD")
                    .cartType("GUEST")
                    .status("OPEN")
                    .discountValue(0.0)
                    .deliveryCharge(DEFAULT_DELIVERY_CHARGE)
                    .build();
            return guestCart;
        });

        addOrMergeItem(cart, request);
        recalculateCart(cart);
        return CartMapper.map(cartRepository.save(cart));
    }

    @Override
    public CartResponse updateCartItem(final Integer cartId, final Integer itemId, final CartItemRequest request) {
        Cart cart = findCart(cartId);
        CartItem existingItem = findItem(cart, itemId);
        existingItem.setProductId(request.getProductId());
        existingItem.setSku(request.getSku());
        existingItem.setProductName(request.getProductName());
        existingItem.setQuantity(request.getQuantity());
        existingItem.setUnitPrice(request.getUnitPrice());
        existingItem.setSavedForLater(false);
        recalculateCart(cart);
        return CartMapper.map(cartRepository.save(cart));
    }

    @Override
    public CartResponse incrementItem(final Integer cartId, final Integer itemId) {
        Cart cart = findCart(cartId);
        CartItem item = findItem(cart, itemId);
        item.setQuantity(item.getQuantity() + 1);
        recalculateCart(cart);
        return CartMapper.map(cartRepository.save(cart));
    }

    @Override
    public CartResponse decrementItem(final Integer cartId, final Integer itemId) {
        Cart cart = findCart(cartId);
        CartItem item = findItem(cart, itemId);
        item.setQuantity(Math.max(1, item.getQuantity() - 1));
        recalculateCart(cart);
        return CartMapper.map(cartRepository.save(cart));
    }

    @Override
    public CartResponse removeItem(final Integer cartId, final Integer itemId) {
        Cart cart = findCart(cartId);
        CartItem item = findItem(cart, itemId);
        cart.removeItem(item);
        recalculateCart(cart);
        return CartMapper.map(cartRepository.save(cart));
    }

    @Override
    public CartResponse clearCart(final Integer cartId) {
        Cart cart = findCart(cartId);
        cart.getItems().clear();
        cart.setCouponCode(null);
        cart.setDiscountValue(0.0);
        cart.setStatus("EMPTY");
        recalculateCart(cart);
        return CartMapper.map(cartRepository.save(cart));
    }

    @Override
    public CartResponse applyCoupon(final Integer cartId, final CouponRequest request) {
        Cart cart = findCart(cartId);
        double discount = resolveCoupon(request.getCouponCode());
        cart.setCouponCode(request.getCouponCode());
        cart.setDiscountValue(discount);
        recalculateCart(cart);
        return CartMapper.map(cartRepository.save(cart));
    }

    @Override
    public CartResponse removeCoupon(final Integer cartId) {
        Cart cart = findCart(cartId);
        cart.setCouponCode(null);
        cart.setDiscountValue(0.0);
        recalculateCart(cart);
        return CartMapper.map(cartRepository.save(cart));
    }

    @Override
    public CartCalculationResponse calculateCart(final Integer cartId) {
        Cart cart = findCart(cartId);
        recalculateCart(cart);
        return CartCalculationResponse.builder()
                .cartId(cart.getCartId())
                .subTotal(cart.getSubTotal())
                .taxAmount(cart.getTaxAmount())
                .deliveryCharge(cart.getDeliveryCharge())
                .discountValue(cart.getDiscountValue())
                .grandTotal(cart.getGrandTotal())
                .build();
    }

    @Override
    @Transactional
    public CartResponse mergeCart(final Integer sourceCartId, final MergeCartRequest request) {
        Cart sourceCart = findCart(sourceCartId);
        Integer targetCartId = Integer.parseInt(request.getTargetCartId());
        Cart targetCart = findCart(targetCartId);

        sourceCart.getItems().stream()
                .filter(item -> !Boolean.TRUE.equals(item.getSavedForLater()))
                .forEach(item -> mergeItem(targetCart, item));

        targetCart.setStatus("OPEN");
        recalculateCart(targetCart);
        cartRepository.save(targetCart);
        cartRepository.delete(sourceCart);
        return CartMapper.map(targetCart);
    }

    @Override
    public List<DeliveryOptionResponse> getDeliveryOptions(final Integer cartId) {
        findCart(cartId);
        List<DeliveryOptionResponse> options = new ArrayList<>();
        options.add(DeliveryOptionResponse.builder()
                .deliveryType("STANDARD")
                .description("Delivered in 5-7 business days")
                .charge(50.0)
                .estimatedDelivery("5-7 days")
                .build());
        options.add(DeliveryOptionResponse.builder()
                .deliveryType("EXPRESS")
                .description("Delivered in 1-2 business days")
                .charge(120.0)
                .estimatedDelivery("1-2 days")
                .build());
        options.add(DeliveryOptionResponse.builder()
                .deliveryType("OVERNIGHT")
                .description("Delivered on next business day")
                .charge(250.0)
                .estimatedDelivery("Next day")
                .build());
        return options;
    }

    @Override
    public CheckoutResponse checkout(final Integer cartId, final CheckoutRequest request) {
        Cart cart = findCart(cartId);
        if (cart.getItems().isEmpty()) {
            throw new CartNotFoundException("Cart is empty and cannot be checked out");
        }

        recalculateCart(cart);
        cart.setStatus("CHECKED_OUT");
        cart.setDeliveryType(request.getDeliveryType());
        Cart saved = cartRepository.save(cart);

        return CheckoutResponse.builder()
                .status("success")
                .message("Checkout completed successfully")
                .cartId(saved.getCartId())
                .grandTotal(saved.getGrandTotal())
                .paymentMethod(request.getPaymentMethod())
                .build();
    }

    @Override
    public CartResponse saveForLater(final Integer cartId, final Integer itemId) {
        Cart cart = findCart(cartId);
        CartItem item = findItem(cart, itemId);
        item.setSavedForLater(true);
        recalculateCart(cart);
        return CartMapper.map(cartRepository.save(cart));
    }

    @Override
    public CartResponse addBulkItems(final Integer cartId, final BulkCartItemsRequest request) {
        Cart cart = cartRepository.findById(cartId).orElseGet(() -> Cart.builder()
                .customerId("GUEST")
                .currency("USD")
                .cartType("GUEST")
                .status("OPEN")
                .discountValue(0.0)
                .deliveryCharge(DEFAULT_DELIVERY_CHARGE)
                .build());

        request.getItems().forEach(itemRequest -> addOrMergeItem(cart, itemRequest));
        recalculateCart(cart);
        return CartMapper.map(cartRepository.save(cart));
    }

    private Cart findCart(final Integer cartId) {
        return cartRepository.findById(cartId)
                .orElseThrow(() -> new CartNotFoundException("Cart not found with id: " + cartId));
    }

    private CartItem findItem(final Cart cart, final Integer itemId) {
        return cart.getItems().stream()
                .filter(item -> item.getItemId() != null && item.getItemId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new CartItemNotFoundException("Item not found with id: " + itemId));
    }

    private void addOrMergeItem(final Cart cart, final CartItemRequest request) {
        Optional<CartItem> existing = cart.getItems().stream()
                .filter(item -> item.getSku().equals(request.getSku()) && !Boolean.TRUE.equals(item.getSavedForLater()))
                .findFirst();
        if (existing.isPresent()) {
            CartItem item = existing.get();
            item.setQuantity(item.getQuantity() + request.getQuantity());
            item.setUnitPrice(request.getUnitPrice());
            item.setProductName(request.getProductName());
        } else {
            cart.addItem(CartMapper.toItem(request));
        }
    }

    private void mergeItem(final Cart targetCart, final CartItem sourceItem) {
        Optional<CartItem> existing = targetCart.getItems().stream()
                .filter(item -> item.getSku().equals(sourceItem.getSku()))
                .findFirst();

        if (existing.isPresent()) {
            CartItem targetItem = existing.get();
            targetItem.setQuantity(targetItem.getQuantity() + sourceItem.getQuantity());
        } else {
            CartItem item = CartItem.builder()
                    .productId(sourceItem.getProductId())
                    .sku(sourceItem.getSku())
                    .productName(sourceItem.getProductName())
                    .quantity(sourceItem.getQuantity())
                    .unitPrice(sourceItem.getUnitPrice())
                    .savedForLater(sourceItem.getSavedForLater())
                    .cart(targetCart)
                    .build();
            targetCart.addItem(item);
        }
    }

    private void recalculateCart(final Cart cart) {
        double subTotal = cart.getItems().stream()
                .filter(item -> !Boolean.TRUE.equals(item.getSavedForLater()))
                .mapToDouble(item -> item.getQuantity() * item.getUnitPrice())
                .sum();
        double tax = subTotal * TAX_RATE;
        double delivery = cart.getDeliveryCharge() != null ? cart.getDeliveryCharge() : DEFAULT_DELIVERY_CHARGE;
        double discount = cart.getDiscountValue() != null ? cart.getDiscountValue() : 0.0;
        double grandTotal = Math.max(0.0, subTotal + tax + delivery - discount);

        cart.setSubTotal(subTotal);
        cart.setTaxAmount(tax);
        cart.setDeliveryCharge(delivery);
        cart.setDiscountValue(discount);
        cart.setGrandTotal(grandTotal);
    }

    private double resolveCoupon(final String couponCode) {
        if (couponCode == null) {
            return 0.0;
        }
        switch (couponCode.trim().toUpperCase()) {
            case "SUMMER50":
                return 50.0;
            case "SAVE20":
                return 20.0;
            case "FREESHIP":
                return DEFAULT_DELIVERY_CHARGE;
            default:
                throw new IllegalArgumentException("Unsupported coupon code: " + couponCode);
        }
    }
}

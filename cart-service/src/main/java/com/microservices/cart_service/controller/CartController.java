package com.microservices.cart_service.controller;

import java.util.List;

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
import com.microservices.cart_service.service.CartService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/carts")
@RequiredArgsConstructor
@Slf4j
public class CartController {

    private final CartService cartService;

    @PostMapping
    public ResponseEntity<CartResponse> createCart(
            @Valid @RequestBody final CartCreateRequest request) {
        log.info("Creating new cart for customer {}", request.getCustomerId());
        return ResponseEntity.ok(cartService.createCart(request));
    }

    @GetMapping("/{cartId}")
    public ResponseEntity<CartResponse> getCart(@PathVariable("cartId")
                                                @NotBlank(message = "Cart id must not be blank") final String cartId) {
        log.info("Fetching cart details for {}", cartId);
        return ResponseEntity.ok(cartService.findCartById(Integer.parseInt(cartId)));
    }

    @PostMapping("/{cartId}/items")
    public ResponseEntity<CartResponse> addItemToCart(@PathVariable("cartId") final String cartId,
                                                      @Valid @RequestBody final CartItemRequest request) {
        log.info("Adding item to cart {}", cartId);
        return ResponseEntity.ok(cartService.addItem(Integer.parseInt(cartId), request));
    }

    @PutMapping("/{cartId}/items/{itemId}")
    public ResponseEntity<CartResponse> updateItem(@PathVariable("cartId") final String cartId,
                                                   @PathVariable("itemId") final String itemId,
                                                   @Valid @RequestBody final CartItemRequest request) {
        log.info("Updating item {} in cart {}", itemId, cartId);
        return ResponseEntity.ok(cartService.updateCartItem(Integer.parseInt(cartId), Integer.parseInt(itemId), request));
    }

    @PatchMapping("/{cartId}/items/{itemId}/increment")
    public ResponseEntity<CartResponse> incrementItem(@PathVariable("cartId") final String cartId,
                                                      @PathVariable("itemId") final String itemId) {
        log.info("Incrementing item {} in cart {}", itemId, cartId);
        return ResponseEntity.ok(cartService.incrementItem(Integer.parseInt(cartId), Integer.parseInt(itemId)));
    }

    @PatchMapping("/{cartId}/items/{itemId}/decrement")
    public ResponseEntity<CartResponse> decrementItem(@PathVariable("cartId") final String cartId,
                                                      @PathVariable("itemId") final String itemId) {
        log.info("Decrementing item {} in cart {}", itemId, cartId);
        return ResponseEntity.ok(cartService.decrementItem(Integer.parseInt(cartId), Integer.parseInt(itemId)));
    }

    @DeleteMapping("/{cartId}/items/{itemId}")
    public ResponseEntity<CartResponse> removeItem(@PathVariable("cartId") final String cartId,
                                                   @PathVariable("itemId") final String itemId) {
        log.info("Removing item {} from cart {}", itemId, cartId);
        return ResponseEntity.ok(cartService.removeItem(Integer.parseInt(cartId), Integer.parseInt(itemId)));
    }

    @DeleteMapping("/{cartId}")
    public ResponseEntity<CartResponse> clearCart(@PathVariable("cartId") final String cartId) {
        log.info("Clearing cart {}", cartId);
        return ResponseEntity.ok(cartService.clearCart(Integer.parseInt(cartId)));
    }

    @PostMapping("/{cartId}/coupon")
    public ResponseEntity<CartResponse> applyCoupon(@PathVariable("cartId") final String cartId,
                                                    @Valid @RequestBody final CouponRequest request) {
        log.info("Applying coupon {} to cart {}", request.getCouponCode(), cartId);
        return ResponseEntity.ok(cartService.applyCoupon(Integer.parseInt(cartId), request));
    }

    @DeleteMapping("/{cartId}/coupon")
    public ResponseEntity<CartResponse> removeCoupon(@PathVariable("cartId") final String cartId) {
        log.info("Removing coupon from cart {}", cartId);
        return ResponseEntity.ok(cartService.removeCoupon(Integer.parseInt(cartId)));
    }

    @PostMapping("/{cartId}/calculate")
    public ResponseEntity<CartCalculationResponse> calculateCart(@PathVariable("cartId") final String cartId) {
        log.info("Calculating cart totals for {}", cartId);
        return ResponseEntity.ok(cartService.calculateCart(Integer.parseInt(cartId)));
    }

    @PostMapping("/{cartId}/merge")
    public ResponseEntity<CartResponse> mergeCart(@PathVariable("cartId") final String cartId,
                                                  @Valid @RequestBody final MergeCartRequest request) {
        log.info("Merging cart {} into {}", cartId, request.getTargetCartId());
        return ResponseEntity.ok(cartService.mergeCart(Integer.parseInt(cartId), request));
    }

    @PostMapping("/{cartId}/delivery-options")
    public ResponseEntity<List<DeliveryOptionResponse>> deliveryOptions(@PathVariable("cartId") final String cartId) {
        log.info("Fetching delivery options for cart {}", cartId);
        return ResponseEntity.ok(cartService.getDeliveryOptions(Integer.parseInt(cartId)));
    }

    @PostMapping("/{cartId}/checkout")
    public ResponseEntity<CheckoutResponse> checkout(@PathVariable("cartId") final String cartId,
                                                     @Valid @RequestBody final CheckoutRequest request) {
        log.info("Checking out cart {}", cartId);
        return ResponseEntity.ok(cartService.checkout(Integer.parseInt(cartId), request));
    }

    @PostMapping("/{cartId}/items/{itemId}/save-for-later")
    public ResponseEntity<CartResponse> saveForLater(@PathVariable("cartId") final String cartId,
                                                     @PathVariable("itemId") final String itemId) {
        log.info("Saving item {} for later in cart {}", itemId, cartId);
        return ResponseEntity.ok(cartService.saveForLater(Integer.parseInt(cartId), Integer.parseInt(itemId)));
    }

    @PostMapping("/{cartId}/bulk-items")
    public ResponseEntity<CartResponse> bulkAddItems(@PathVariable("cartId") final String cartId,
                                                     @Valid @RequestBody final BulkCartItemsRequest request) {
        log.info("Adding bulk items to cart {}", cartId);
        return ResponseEntity.ok(cartService.addBulkItems(Integer.parseInt(cartId), request));
    }
}

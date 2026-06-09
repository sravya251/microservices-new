package com.microservices.order_service.client;

import com.microservices.order_service.dto.response.CartResponse;
import com.microservices.order_service.dto.response.CartTotalsResponse;
import com.microservices.order_service.dto.request.CartCheckoutRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class CartServiceClient {

    private final RestTemplate restTemplate;

    public CartServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public CartResponse fetchCart(final Integer cartId) {
        return restTemplate.getForObject("http://cart-service/api/v1/carts/{cartId}", CartResponse.class, cartId);
    }

    public CartTotalsResponse calculateCart(final Integer cartId) {
        return restTemplate.postForObject("http://cart-service/api/v1/carts/{cartId}/calculate", null, CartTotalsResponse.class, cartId);
    }

    public CartResponse checkoutCart(final Integer cartId, final CartCheckoutRequest request) {
        return restTemplate.postForObject("http://cart-service/api/v1/carts/{cartId}/checkout", request, CartResponse.class, cartId);
    }
}

package com.microservices.cart_service.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "carts")
public class Cart extends AbstractMappedEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cart_id", unique = true, nullable = false, updatable = false)
    private Integer cartId;

    @Column(name = "customer_id")
    private String customerId;

    @Column(name = "currency")
    private String currency;

    @Column(name = "cart_type")
    private String cartType;

    @Column(name = "status")
    private String status;

    @Column(name = "coupon_code")
    private String couponCode;

    @Column(name = "discount_value")
    private Double discountValue;

    @Column(name = "delivery_type")
    private String deliveryType;

    @Column(name = "delivery_charge")
    private Double deliveryCharge;

    @Column(name = "sub_total")
    private Double subTotal;

    @Column(name = "tax_amount")
    private Double taxAmount;

    @Column(name = "grand_total")
    private Double grandTotal;

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private Set<CartItem> items = new HashSet<>();

    public void addItem(final CartItem item) {
        if (item == null) {
            return;
        }
        if (items == null) {
            items = new HashSet<>();
        }
        item.setCart(this);
        items.add(item);
    }

    public void removeItem(final CartItem item) {
        if (item == null || items == null) {
            return;
        }
        items.remove(item);
        item.setCart(null);
    }
}

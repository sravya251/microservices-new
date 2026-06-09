package com.microservices.order_service.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "orders")
public class Order implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id", unique = true, nullable = false, updatable = false)
    private Integer orderId;

    @Column(name = "cart_id")
    private Integer cartId;

    @Column(name = "customer_id")
    private String customerId;

    @Column(name = "status")
    private String status;

    @Column(name = "payment_method")
    private String paymentMethod;

    @Column(name = "payment_transaction_id")
    private String paymentTransactionId;

    @Column(name = "shipping_address", columnDefinition = "TEXT")
    private String shippingAddress;

    @Column(name = "shipping_type")
    private String shippingType;

    @Column(name = "sub_total")
    private Double subTotal;

    @Column(name = "tax_amount")
    private Double taxAmount;

    @Column(name = "delivery_charge")
    private Double deliveryCharge;

    @Column(name = "discount_value")
    private Double discountValue;

    @Column(name = "grand_total")
    private Double grandTotal;

    @Column(name = "total_items")
    private Integer totalItems;

    @Column(name = "tracking_number")
    private String trackingNumber;

    @Column(name = "carrier")
    private String carrier;

    @Column(name = "return_status")
    private String returnStatus;

    @Column(name = "return_reason", columnDefinition = "TEXT")
    private String returnReason;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private Set<OrderItem> items = new HashSet<>();

    public void addItem(final OrderItem item) {
        if (item == null) {
            return;
        }
        if (items == null) {
            items = new HashSet<>();
        }
        item.setOrder(this);
        items.add(item);
    }
}

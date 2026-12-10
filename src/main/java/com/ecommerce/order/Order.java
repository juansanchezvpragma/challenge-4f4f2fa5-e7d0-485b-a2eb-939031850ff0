package com.ecommerce.order;

public class Order {
    private final String id;
    private final String productId;
    private int quantity;
    private OrderStatus status;

    public Order(String id, String productId, int quantity) {
        this.id = id;
        this.productId = productId;
        this.quantity = quantity;
        this.status = OrderStatus.CREATED;
    }

    public String getId() {
        return id;
    }

    public String getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public OrderStatus getStatus() {
        return status;
    }

    /** Lanza {@link IllegalStateException} si el pedido ya fue cancelado. */
    void requireActive() {
        if (status == OrderStatus.CANCELLED) {
            throw new IllegalStateException("El pedido " + id + " está cancelado");
        }
    }

    void changeQuantity(int newQuantity) {
        requireActive();
        this.quantity = newQuantity;
    }

    void cancel() {
        requireActive();
        this.status = OrderStatus.CANCELLED;
    }
}

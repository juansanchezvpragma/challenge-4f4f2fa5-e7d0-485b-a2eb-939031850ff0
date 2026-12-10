package com.ecommerce.order;

import static com.ecommerce.common.Validations.requirePositive;
import static com.ecommerce.common.Validations.requireText;

import com.ecommerce.inventory.InventoryService;
import java.util.HashMap;
import java.util.Map;

/**
 * Gestiona el ciclo de vida de los pedidos y mantiene el inventario coherente.
 * Los métodos son {@code synchronized} para que cada operación (validar, mover stock,
 * guardar) sea atómica. El orden de bloqueo siempre es OrderService y luego
 * InventoryService, por lo que no hay riesgo de interbloqueo.
 */
public class OrderService {

    private final InventoryService inventoryService;
    private final Map<String, Order> orders = new HashMap<>();

    public OrderService(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    public synchronized Order createOrder(String orderId, String productId, int quantity) {
        requireText(orderId, "El id del pedido");
        requireText(productId, "El id del producto");
        requirePositive(quantity);
        if (orders.containsKey(orderId)) {
            throw new IllegalStateException("Ya existe un pedido con id " + orderId);
        }

        inventoryService.reserve(productId, quantity);

        Order order = new Order(orderId, productId, quantity);
        orders.put(orderId, order);
        return order;
    }

    public synchronized Order modifyOrder(String orderId, int newQuantity) {
        requirePositive(newQuantity);
        Order order = getOrder(orderId);
        order.requireActive();

        int difference = newQuantity - order.getQuantity();
        if (difference > 0) {
            inventoryService.reserve(order.getProductId(), difference);
        } else if (difference < 0) {
            inventoryService.release(order.getProductId(), -difference);
        }

        order.changeQuantity(newQuantity);
        return order;
    }

    public synchronized Order cancelOrder(String orderId) {
        Order order = getOrder(orderId);
        order.requireActive();

        inventoryService.release(order.getProductId(), order.getQuantity());
        order.cancel();
        return order;
    }

    public synchronized Order getOrder(String orderId) {
        Order order = orders.get(orderId);
        if (order == null) {
            throw new OrderNotFoundException("Pedido no encontrado: " + orderId);
        }
        return order;
    }
}

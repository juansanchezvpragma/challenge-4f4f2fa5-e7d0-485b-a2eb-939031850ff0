package com.ecommerce.inventory;

import static com.ecommerce.common.Validations.requirePositive;
import static com.ecommerce.common.Validations.requireText;

import java.util.HashMap;
import java.util.Map;

/**
 * Inventario en memoria. Los métodos son {@code synchronized} porque reservar es
 * "comprobar y descontar": sin exclusión mutua dos hilos podrían vender el mismo stock.
 */
public class InventoryService {

    private final Map<String, Integer> stockByProduct = new HashMap<>();

    /** Fija el stock disponible del producto en {@code quantity}. */
    public synchronized void updateInventory(String productId, int quantity) {
        requireText(productId, "El id del producto");
        if (quantity < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo: " + quantity);
        }
        stockByProduct.put(productId, quantity);
    }

    /** Devuelve el stock disponible del producto. */
    public synchronized int getStock(String productId) {
        requireText(productId, "El id del producto");
        Integer stock = stockByProduct.get(productId);
        if (stock == null) {
            throw new ProductNotFoundException("Producto no encontrado: " + productId);
        }
        return stock;
    }

    /** Descuenta {@code quantity} unidades del stock disponible. */
    public synchronized void reserve(String productId, int quantity) {
        requirePositive(quantity);
        int available = getStock(productId);
        if (quantity > available) {
            throw new InsufficientStockException("Stock insuficiente para " + productId
                    + ": solicitado " + quantity + ", disponible " + available);
        }
        stockByProduct.put(productId, available - quantity);
    }

    /** Devuelve {@code quantity} unidades al stock disponible. */
    public synchronized void release(String productId, int quantity) {
        requirePositive(quantity);
        stockByProduct.put(productId, getStock(productId) + quantity);
    }
}

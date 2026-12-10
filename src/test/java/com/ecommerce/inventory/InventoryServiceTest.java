package com.ecommerce.inventory;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Gestión de inventario")
public class InventoryServiceTest {

    private static final String PRODUCT_ID = "456";

    private InventoryService inventoryService;

    @BeforeEach
    void setUp() {
        inventoryService = new InventoryService();
    }

    // ---------- INV-01 / INV-02: actualizar stock ----------

    @Test
    @DisplayName("INV-01 Dado un producto sin stock registrado, cuando actualizo su inventario, entonces el stock queda registrado")
    void updateInventory_registersStockForNewProduct() {
        inventoryService.updateInventory(PRODUCT_ID, 10);

        assertEquals(10, inventoryService.getStock(PRODUCT_ID));
    }

    @Test
    @DisplayName("INV-01 Dado un producto con stock 10, cuando actualizo su inventario a 25, entonces el stock es 25 (fija, no suma)")
    void updateInventory_overridesPreviousStock() {
        inventoryService.updateInventory(PRODUCT_ID, 10);

        inventoryService.updateInventory(PRODUCT_ID, 25);

        assertEquals(25, inventoryService.getStock(PRODUCT_ID));
    }

    @Test
    @DisplayName("INV-01 Dado un producto, cuando actualizo su inventario a 0, entonces el stock es 0 (caso límite válido)")
    void updateInventory_allowsZeroStock() {
        inventoryService.updateInventory(PRODUCT_ID, 0);

        assertEquals(0, inventoryService.getStock(PRODUCT_ID));
    }

    @Test
    @DisplayName("INV-02 Cuando actualizo el inventario con una cantidad negativa, entonces se rechaza y no se registra el producto")
    void updateInventory_rejectsNegativeQuantity() {
        assertThrows(IllegalArgumentException.class,
                () -> inventoryService.updateInventory(PRODUCT_ID, -1));
        assertThrows(ProductNotFoundException.class,
                () -> inventoryService.getStock(PRODUCT_ID));
    }

    @Test
    @DisplayName("INV-02 Cuando actualizo el inventario con un producto nulo o vacío, entonces se rechaza")
    void updateInventory_rejectsMissingProductId() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> inventoryService.updateInventory(null, 10)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> inventoryService.updateInventory("", 10)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> inventoryService.updateInventory("   ", 10)));
    }

    // ---------- INV-03: consultar ----------

    @Test
    @DisplayName("INV-03 Cuando consulto el stock de un producto que no existe, entonces recibo ProductNotFoundException")
    void getStock_failsForUnknownProduct() {
        assertThrows(ProductNotFoundException.class,
                () -> inventoryService.getStock("desconocido"));
    }

    // ---------- INV-04 / INV-05 / INV-06: reservar ----------

    @Test
    @DisplayName("INV-04 Dado un producto con stock 20, cuando reservo 5, entonces el stock es 15")
    void reserve_decreasesStock() {
        inventoryService.updateInventory(PRODUCT_ID, 20);

        inventoryService.reserve(PRODUCT_ID, 5);

        assertEquals(15, inventoryService.getStock(PRODUCT_ID));
    }

    @Test
    @DisplayName("INV-04 Dado un producto con stock 20, cuando reservo las 20 unidades, entonces el stock es 0 (caso límite)")
    void reserve_allowsReservingExactlyAllStock() {
        inventoryService.updateInventory(PRODUCT_ID, 20);

        inventoryService.reserve(PRODUCT_ID, 20);

        assertEquals(0, inventoryService.getStock(PRODUCT_ID));
    }

    @Test
    @DisplayName("INV-05 Dado un producto con stock 5, cuando reservo 6, entonces falla por stock insuficiente y el stock sigue en 5")
    void reserve_failsWhenStockIsInsufficientAndKeepsStock() {
        inventoryService.updateInventory(PRODUCT_ID, 5);

        assertThrows(InsufficientStockException.class,
                () -> inventoryService.reserve(PRODUCT_ID, 6));

        assertEquals(5, inventoryService.getStock(PRODUCT_ID));
    }

    @Test
    @DisplayName("INV-06 Cuando reservo un producto que no existe, entonces recibo ProductNotFoundException")
    void reserve_failsForUnknownProduct() {
        assertThrows(ProductNotFoundException.class,
                () -> inventoryService.reserve("desconocido", 1));
    }

    @Test
    @DisplayName("INV-06 Cuando reservo una cantidad cero o negativa, entonces se rechaza y el stock no cambia")
    void reserve_rejectsNonPositiveQuantity() {
        inventoryService.updateInventory(PRODUCT_ID, 10);

        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> inventoryService.reserve(PRODUCT_ID, 0)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> inventoryService.reserve(PRODUCT_ID, -3)),
                () -> assertEquals(10, inventoryService.getStock(PRODUCT_ID)));
    }

    // ---------- INV-07: liberar ----------

    @Test
    @DisplayName("INV-07 Dado un producto con stock 5, cuando libero 3, entonces el stock es 8")
    void release_increasesStock() {
        inventoryService.updateInventory(PRODUCT_ID, 5);

        inventoryService.release(PRODUCT_ID, 3);

        assertEquals(8, inventoryService.getStock(PRODUCT_ID));
    }

    @Test
    @DisplayName("INV-07 Cuando libero una cantidad cero o negativa, entonces se rechaza y el stock no cambia")
    void release_rejectsNonPositiveQuantity() {
        inventoryService.updateInventory(PRODUCT_ID, 5);

        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> inventoryService.release(PRODUCT_ID, 0)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> inventoryService.release(PRODUCT_ID, -2)),
                () -> assertEquals(5, inventoryService.getStock(PRODUCT_ID)));
    }
}

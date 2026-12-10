package com.ecommerce.order;

import static org.junit.jupiter.api.Assertions.*;

import com.ecommerce.inventory.InsufficientStockException;
import com.ecommerce.inventory.InventoryService;
import com.ecommerce.inventory.ProductNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("Gestión de pedidos")
public class OrderServiceTest {

    private static final String ORDER_ID = "123";
    private static final String PRODUCT_ID = "456";
    private static final int INITIAL_STOCK = 20;

    private InventoryService inventoryService;
    private OrderService orderService;

    // Background: el producto "456" tiene stock 20
    @BeforeEach
    void setUp() {
        inventoryService = new InventoryService();
        inventoryService.updateInventory(PRODUCT_ID, INITIAL_STOCK);
        orderService = new OrderService(inventoryService);
    }

    private int stock() {
        return inventoryService.getStock(PRODUCT_ID);
    }

    // ======================================================================
    // Crear pedido
    // ======================================================================
    @Nested
    @DisplayName("Crear pedido")
    class CreateOrder {

        @Test
        @DisplayName("PED-01 Cuando creo un pedido de 10 unidades con stock 20, entonces queda CREATED con sus datos")
        void createsOrderInCreatedStatus() {
            Order order = orderService.createOrder(ORDER_ID, PRODUCT_ID, 10);

            assertAll(
                    () -> assertEquals(ORDER_ID, order.getId()),
                    () -> assertEquals(PRODUCT_ID, order.getProductId()),
                    () -> assertEquals(10, order.getQuantity()),
                    () -> assertEquals(OrderStatus.CREATED, order.getStatus()));
        }

        @Test
        @DisplayName("PED-01 Cuando creo un pedido de 10 unidades con stock 20, entonces el stock baja a 10")
        void decreasesStock() {
            orderService.createOrder(ORDER_ID, PRODUCT_ID, 10);

            assertEquals(10, stock());
        }

        @Test
        @DisplayName("PED-01 Cuando creo un pedido, entonces puedo consultarlo por su id")
        void orderCanBeRetrievedAfterCreation() {
            orderService.createOrder(ORDER_ID, PRODUCT_ID, 10);

            Order found = orderService.getOrder(ORDER_ID);

            assertAll(
                    () -> assertEquals(ORDER_ID, found.getId()),
                    () -> assertEquals(10, found.getQuantity()));
        }

        @Test
        @DisplayName("PED-02 Cuando creo un pedido por las 20 unidades disponibles, entonces es válido y el stock queda en 0")
        void allowsOrderingExactlyAllStock() {
            Order order = orderService.createOrder(ORDER_ID, PRODUCT_ID, INITIAL_STOCK);

            assertAll(
                    () -> assertEquals(OrderStatus.CREATED, order.getStatus()),
                    () -> assertEquals(0, stock()));
        }

        @Test
        @DisplayName("PED-03 Cuando creo un pedido de 21 unidades con stock 20, entonces falla, no se guarda y el stock sigue en 20")
        void failsWithInsufficientStockWithoutSideEffects() {
            assertThrows(InsufficientStockException.class,
                    () -> orderService.createOrder(ORDER_ID, PRODUCT_ID, INITIAL_STOCK + 1));

            assertAll(
                    () -> assertThrows(OrderNotFoundException.class, () -> orderService.getOrder(ORDER_ID)),
                    () -> assertEquals(INITIAL_STOCK, stock()));
        }

        @Test
        @DisplayName("PED-04 Cuando creo un pedido de un producto inexistente, entonces recibo ProductNotFoundException y no se guarda")
        void failsForUnknownProduct() {
            assertThrows(ProductNotFoundException.class,
                    () -> orderService.createOrder(ORDER_ID, "desconocido", 1));

            assertThrows(OrderNotFoundException.class, () -> orderService.getOrder(ORDER_ID));
        }

        @Test
        @DisplayName("PED-05 Cuando creo un pedido con cantidad cero, entonces se rechaza y el stock no cambia")
        void rejectsZeroQuantity() {
            assertThrows(IllegalArgumentException.class,
                    () -> orderService.createOrder(ORDER_ID, PRODUCT_ID, 0));

            assertEquals(INITIAL_STOCK, stock());
        }

        @Test
        @DisplayName("PED-05 Cuando creo un pedido con cantidad negativa, entonces se rechaza y el stock no cambia")
        void rejectsNegativeQuantity() {
            assertThrows(IllegalArgumentException.class,
                    () -> orderService.createOrder(ORDER_ID, PRODUCT_ID, -5));

            assertEquals(INITIAL_STOCK, stock());
        }

        @Test
        @DisplayName("PED-05 Cuando creo un pedido con id nulo o vacío, entonces se rechaza")
        void rejectsMissingOrderId() {
            assertAll(
                    () -> assertThrows(IllegalArgumentException.class,
                            () -> orderService.createOrder(null, PRODUCT_ID, 1)),
                    () -> assertThrows(IllegalArgumentException.class,
                            () -> orderService.createOrder("  ", PRODUCT_ID, 1)),
                    () -> assertEquals(INITIAL_STOCK, stock()));
        }

        @Test
        @DisplayName("PED-05 Cuando creo un pedido con producto nulo o vacío, entonces se rechaza")
        void rejectsMissingProductId() {
            assertAll(
                    () -> assertThrows(IllegalArgumentException.class,
                            () -> orderService.createOrder(ORDER_ID, null, 1)),
                    () -> assertThrows(IllegalArgumentException.class,
                            () -> orderService.createOrder(ORDER_ID, "", 1)));
        }

        @Test
        @DisplayName("PED-06 Dado un pedido existente, cuando creo otro con el mismo id, entonces falla y el stock se descontó una sola vez")
        void rejectsDuplicateOrderId() {
            orderService.createOrder(ORDER_ID, PRODUCT_ID, 10);

            assertThrows(IllegalStateException.class,
                    () -> orderService.createOrder(ORDER_ID, PRODUCT_ID, 5));

            assertAll(
                    () -> assertEquals(10, orderService.getOrder(ORDER_ID).getQuantity()),
                    () -> assertEquals(10, stock()));
        }
    }

    // ======================================================================
    // Modificar pedido
    // ======================================================================
    @Nested
    @DisplayName("Modificar pedido")
    class ModifyOrder {

        @BeforeEach
        void givenAnOrderOfTenUnits() {
            orderService.createOrder(ORDER_ID, PRODUCT_ID, 10); // stock queda en 10
        }

        @Test
        @DisplayName("PED-07 Cuando aumento el pedido de 10 a 15, entonces tiene 15 unidades y el stock baja a 5")
        void increasingQuantityReservesOnlyTheDifference() {
            Order modified = orderService.modifyOrder(ORDER_ID, 15);

            assertAll(
                    () -> assertEquals(15, modified.getQuantity()),
                    () -> assertEquals(15, orderService.getOrder(ORDER_ID).getQuantity()),
                    () -> assertEquals(5, stock()));
        }

        @Test
        @DisplayName("PED-08 Cuando reduzco el pedido de 10 a 4, entonces tiene 4 unidades y el stock sube a 16")
        void decreasingQuantityReleasesTheDifference() {
            Order modified = orderService.modifyOrder(ORDER_ID, 4);

            assertAll(
                    () -> assertEquals(4, modified.getQuantity()),
                    () -> assertEquals(16, stock()));
        }

        @Test
        @DisplayName("PED-09 Cuando modifico el pedido a la misma cantidad, entonces el stock no cambia")
        void sameQuantityLeavesStockUntouched() {
            orderService.modifyOrder(ORDER_ID, 10);

            assertEquals(10, stock());
        }

        @Test
        @DisplayName("PED-10 Cuando aumento el pedido a 40 con solo 10 en stock, entonces falla y pedido y stock no cambian")
        void failsWhenIncreaseExceedsStockWithoutSideEffects() {
            assertThrows(InsufficientStockException.class,
                    () -> orderService.modifyOrder(ORDER_ID, 40));

            assertAll(
                    () -> assertEquals(10, orderService.getOrder(ORDER_ID).getQuantity()),
                    () -> assertEquals(10, stock()));
        }

        @Test
        @DisplayName("PED-10 Cuando aumento el pedido usando exactamente el stock restante, entonces es válido y el stock queda en 0")
        void allowsIncreaseUsingExactlyRemainingStock() {
            orderService.modifyOrder(ORDER_ID, 20);

            assertAll(
                    () -> assertEquals(20, orderService.getOrder(ORDER_ID).getQuantity()),
                    () -> assertEquals(0, stock()));
        }

        @Test
        @DisplayName("PED-11 Cuando modifico un pedido que no existe, entonces recibo OrderNotFoundException")
        void failsForUnknownOrder() {
            assertThrows(OrderNotFoundException.class,
                    () -> orderService.modifyOrder("999", 5));
        }

        @Test
        @DisplayName("PED-11 Dado un pedido cancelado, cuando intento modificarlo, entonces falla y el stock no cambia")
        void failsForCancelledOrder() {
            orderService.cancelOrder(ORDER_ID); // stock vuelve a 20

            assertThrows(IllegalStateException.class,
                    () -> orderService.modifyOrder(ORDER_ID, 5));

            assertAll(
                    () -> assertEquals(OrderStatus.CANCELLED, orderService.getOrder(ORDER_ID).getStatus()),
                    () -> assertEquals(INITIAL_STOCK, stock()));
        }

        @Test
        @DisplayName("PED-11 Cuando modifico un pedido a cantidad cero o negativa, entonces se rechaza y nada cambia")
        void rejectsNonPositiveQuantity() {
            assertAll(
                    () -> assertThrows(IllegalArgumentException.class,
                            () -> orderService.modifyOrder(ORDER_ID, 0)),
                    () -> assertThrows(IllegalArgumentException.class,
                            () -> orderService.modifyOrder(ORDER_ID, -1)),
                    () -> assertEquals(10, orderService.getOrder(ORDER_ID).getQuantity()),
                    () -> assertEquals(10, stock()));
        }
    }

    // ======================================================================
    // Cancelar pedido
    // ======================================================================
    @Nested
    @DisplayName("Cancelar pedido")
    class CancelOrder {

        @BeforeEach
        void givenAnOrderOfTenUnits() {
            orderService.createOrder(ORDER_ID, PRODUCT_ID, 10); // stock queda en 10
        }

        @Test
        @DisplayName("PED-12 Cuando cancelo un pedido, entonces queda CANCELLED")
        void marksOrderAsCancelled() {
            Order cancelled = orderService.cancelOrder(ORDER_ID);

            assertAll(
                    () -> assertEquals(OrderStatus.CANCELLED, cancelled.getStatus()),
                    () -> assertEquals(OrderStatus.CANCELLED, orderService.getOrder(ORDER_ID).getStatus()));
        }

        @Test
        @DisplayName("PED-12 Cuando cancelo un pedido de 10 unidades, entonces el stock vuelve a 20")
        void restoresStock() {
            orderService.cancelOrder(ORDER_ID);

            assertEquals(INITIAL_STOCK, stock());
        }

        @Test
        @DisplayName("PED-13 Dado un pedido modificado de 10 a 15, cuando lo cancelo, entonces el stock vuelve a 20 (devuelve la cantidad vigente)")
        void restoresCurrentQuantityAfterModification() {
            orderService.modifyOrder(ORDER_ID, 15);

            orderService.cancelOrder(ORDER_ID);

            assertEquals(INITIAL_STOCK, stock());
        }

        @Test
        @DisplayName("PED-14 Dado un pedido cancelado, cuando lo cancelo otra vez, entonces falla y el stock no se devuelve dos veces")
        void cancellingTwiceFailsAndDoesNotRestoreStockTwice() {
            orderService.cancelOrder(ORDER_ID);

            assertThrows(IllegalStateException.class,
                    () -> orderService.cancelOrder(ORDER_ID));

            assertEquals(INITIAL_STOCK, stock());
        }

        @Test
        @DisplayName("PED-15 Cuando cancelo un pedido que no existe, entonces recibo OrderNotFoundException y el stock no cambia")
        void failsForUnknownOrder() {
            assertThrows(OrderNotFoundException.class,
                    () -> orderService.cancelOrder("999"));

            assertEquals(10, stock());
        }
    }

    // ======================================================================
    // Consultar pedido
    // ======================================================================
    @Nested
    @DisplayName("Consultar pedido")
    class GetOrder {

        @Test
        @DisplayName("PED-15 Cuando consulto un pedido que no existe, entonces recibo OrderNotFoundException")
        void failsForUnknownOrder() {
            assertThrows(OrderNotFoundException.class,
                    () -> orderService.getOrder("999"));
        }
    }
}

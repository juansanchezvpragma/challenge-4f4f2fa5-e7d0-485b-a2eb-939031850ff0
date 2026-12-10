# Requisitos del sistema de gestión de pedidos

Fase 1 del reto. Cada requisito se describe en lenguaje de negocio (Given / When / Then)
y tiene su prueba automatizada asociada. Las pruebas usan `@DisplayName` con el mismo
texto, de modo que el reporte de Maven se lee como la especificación.

## Decisiones de diseño (supuestos)

- Un pedido contiene **un solo producto** con una cantidad. Es lo que muestra `src/test/resources/test-data.json`.
- `updateInventory(productId, quantity)` **fija** el stock disponible en `quantity` (no es un incremento).
- Crear un pedido **reserva** stock. Modificarlo ajusta la reserva por la diferencia. Cancelarlo devuelve el stock.
- Errores:
  - Datos inválidos (nulos, vacíos, cantidades <= 0): `IllegalArgumentException`.
  - Operación no permitida por el estado (pedido duplicado, modificar o cancelar uno ya cancelado): `IllegalStateException`.
  - Pedido inexistente: `OrderNotFoundException`.
  - Producto inexistente: `ProductNotFoundException`.
  - Stock insuficiente: `InsufficientStockException`.
- Una operación que falla **no deja efectos parciales**: ni el stock ni el pedido cambian.

## Inventario (`InventoryServiceTest`)

| ID | Requisito |
|----|-----------|
| INV-01 | Registrar o actualizar el stock de un producto |
| INV-02 | Rechazar stock negativo y productos sin identificador |
| INV-03 | Consultar el stock de un producto inexistente es un error |
| INV-04 | Reservar stock lo descuenta, incluido el caso límite de reservar todo |
| INV-05 | Reservar más de lo disponible falla sin cambiar el stock |
| INV-06 | Reservar con cantidad inválida o producto inexistente falla |
| INV-07 | Liberar stock lo devuelve al inventario |

```gherkin
Feature: Gestión de inventario

  Scenario: INV-01 Actualizar el stock de un producto
    Given el producto "456" con stock 10
    When actualizo su inventario a 25
    Then el stock disponible es 25

  Scenario: INV-04 Reservar stock
    Given el producto "456" con stock 20
    When reservo 5 unidades
    Then el stock disponible es 15

  Scenario: INV-05 Reservar más de lo disponible
    Given el producto "456" con stock 5
    When reservo 6 unidades
    Then recibo un error de stock insuficiente
    And el stock sigue siendo 5

  Scenario: INV-07 Liberar stock
    Given el producto "456" con stock 5
    When libero 3 unidades
    Then el stock disponible es 8
```

## Pedidos (`OrderServiceTest`)

| ID | Requisito |
|----|-----------|
| PED-01 | Crear un pedido con stock suficiente lo deja en estado CREATED y descuenta el stock |
| PED-02 | Crear un pedido por todo el stock disponible es válido |
| PED-03 | Crear un pedido sin stock suficiente falla, no guarda el pedido y no cambia el stock |
| PED-04 | Crear un pedido de un producto inexistente falla |
| PED-05 | Crear un pedido con datos inválidos falla (id o producto nulos o vacíos, cantidad <= 0) |
| PED-06 | No se puede crear dos veces un pedido con el mismo id |
| PED-07 | Modificar a una cantidad mayor reserva solo la diferencia |
| PED-08 | Modificar a una cantidad menor libera la diferencia |
| PED-09 | Modificar a la misma cantidad no cambia el stock |
| PED-10 | Modificar a una cantidad que supera el stock falla sin cambiar pedido ni stock |
| PED-11 | Modificar un pedido inexistente, cancelado o con cantidad inválida falla |
| PED-12 | Cancelar un pedido lo marca CANCELLED y devuelve todo su stock |
| PED-13 | Cancelar un pedido modificado devuelve la cantidad vigente, no la original |
| PED-14 | Cancelar dos veces falla y no devuelve el stock dos veces |
| PED-15 | Cancelar o consultar un pedido inexistente falla |

```gherkin
Feature: Gestión de pedidos

  Background:
    Given el producto "456" con stock 20

  Scenario: PED-01 Crear un pedido
    When creo el pedido "123" de 10 unidades del producto "456"
    Then el pedido queda en estado CREATED
    And el stock del producto "456" es 10

  Scenario: PED-03 Crear un pedido sin stock suficiente
    When creo el pedido "123" de 21 unidades del producto "456"
    Then recibo un error de stock insuficiente
    And el pedido "123" no existe
    And el stock del producto "456" sigue siendo 20

  Scenario: PED-07 Aumentar la cantidad de un pedido
    Given el pedido "123" de 10 unidades del producto "456"
    When modifico el pedido "123" a 15 unidades
    Then el pedido tiene 15 unidades
    And el stock del producto "456" es 5

  Scenario: PED-10 Aumentar la cantidad por encima del stock
    Given el pedido "123" de 10 unidades del producto "456"
    When modifico el pedido "123" a 40 unidades
    Then recibo un error de stock insuficiente
    And el pedido tiene 10 unidades
    And el stock del producto "456" sigue siendo 10

  Scenario: PED-12 Cancelar un pedido
    Given el pedido "123" de 10 unidades del producto "456"
    When cancelo el pedido "123"
    Then el pedido queda en estado CANCELLED
    And el stock del producto "456" es 20

  Scenario: PED-14 Cancelar dos veces
    Given el pedido "123" cancelado
    When vuelvo a cancelar el pedido "123"
    Then recibo un error de estado inválido
    And el stock del producto "456" sigue siendo 20
```

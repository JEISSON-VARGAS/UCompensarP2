# Diagrama de Clases

El siguiente diagrama representa las clases de dominio principales del proyecto y sus relaciones:

```mermaid
classDiagram
    class Supplier {
        +Long id
        +String nombre
        +String contacto
        +String telefono
        +String email
    }

    class Product {
        +Long id
        +String nombre
        +String descripcion
        +BigDecimal precio
        +Integer stock
    }

    class Customer {
        +Long id
        +String nombre
        +String direccion
        +String telefono
        +String email
    }

    class CustomerOrder {
        +Long id
        +LocalDate fechaPedido
        +OrderStatus estado
    }

    class OrderDetail {
        +Long id
        +Integer cantidad
        +BigDecimal precioUnitario
    }

    class DeliveryHistory {
        +Long id
        +LocalDate fechaEntrega
        +String estadoEntrega
    }

    class OrderStatus {
        <<enumeration>>
        PENDIENTE
        EN_PROCESO
        ENTREGADO
    }

    Supplier "1" --> "0..*" Product : provee
    Customer "1" --> "0..*" CustomerOrder : realiza
    CustomerOrder "1" --> "1..*" OrderDetail : contiene
    Product "1" --> "0..*" OrderDetail : participa
    CustomerOrder "1" --> "0..*" DeliveryHistory : registra
    CustomerOrder --> OrderStatus : usa
```

## Lectura del diagrama

- Un `Supplier` puede estar asociado a muchos `Product`.
- Un `Customer` puede realizar muchos `CustomerOrder`.
- Un `CustomerOrder` contiene uno o varios `OrderDetail`.
- Cada `OrderDetail` referencia un `Product`.
- Un `CustomerOrder` puede tener uno o varios registros en `DeliveryHistory`.
- El estado del pedido se controla con el enum `OrderStatus`.

## Clases principales

- `Supplier`: administra los datos del proveedor.
- `Product`: almacena nombre, descripcion, precio, stock y proveedor.
- `Customer`: representa al cliente que realiza pedidos.
- `CustomerOrder`: representa el pedido y su estado.
- `OrderDetail`: representa cada producto incluido dentro de un pedido.
- `DeliveryHistory`: registra las entregas asociadas a un pedido.

## Nota para la sustentacion

Si el profesor te pide explicarlo rapido, puedes decir:

`CustomerOrder` es la clase central del negocio. Se relaciona con `Customer`, se compone de varios `OrderDetail`, cada detalle apunta a un `Product`, y adicionalmente el pedido puede generar registros en `DeliveryHistory`. Por otro lado, cada `Product` pertenece a un `Supplier`.

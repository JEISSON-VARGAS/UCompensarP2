# UcompensarP2

Aplicacion web tipo `war` desarrollada para el parcial de Programacion Web Backend. El proyecto resuelve la gestion basica de inventario para un emprendimiento local, con manejo de proveedores, productos, clientes, pedidos y entregas.

## Objetivo del proyecto

La aplicacion permite:

- administrar proveedores
- administrar productos y su stock
- administrar clientes
- registrar pedidos con multiples productos
- descontar inventario automaticamente al crear un pedido
- registrar entregas
- consultar el historial de entregas por cliente

## Funcionalidades principales

- CRUD completo de `proveedores`
- CRUD completo de `productos`
- CRUD completo de `clientes`
- creacion de pedidos con uno o varios productos
- actualizacion del estado de los pedidos
- registro de entregas asociado a pedidos
- consulta de entregas por cliente
- frontend modular con modales para las operaciones CRUD

## Arquitectura

El proyecto sigue una arquitectura por capas para separar responsabilidades:

### 1. Capa de persistencia

Implementada con JPA/Hibernate y MySQL.

- las entidades representan las tablas del sistema
- `PersistenceManager` centraliza la creacion de `EntityManager`
- `persistence.xml` define la unidad de persistencia `inventoryPU`

### 2. Capa de repositorio

Encapsula el acceso a datos y evita que los servlets hagan consultas JPA directamente.

- `SupplierRepository`
- `ProductRepository`
- `CustomerRepository`
- `OrderRepository`
- `DeliveryRepository`

### 3. Capa web / API REST

Expone la logica del sistema mediante servlets.

- `SupplierServlet`
- `ProductServlet`
- `CustomerServlet`
- `OrderServlet`
- `DeliveryServlet`

`ApiServlet` concentra utilidades comunes como lectura del body, envio de JSON y manejo basico de errores.

### 4. Frontend modular

El frontend esta construido con HTML, CSS y JavaScript vanilla, pero organizado por modulos:

- `index.html`: shell principal de la aplicacion
- `styles.css`: sistema visual y layout
- `js/api.js`: cliente HTTP compartido
- `js/main.js`: bootstrap de la aplicacion
- `js/state.js`: estado compartido en cliente
- `js/ui.js`: utilidades de interfaz
- `js/modules/*`: logica por modulo de negocio

Esta separacion permite que cada vista tenga su propia responsabilidad y facilita el mantenimiento.

## Estructura del proyecto

```text
src/main/java/org/example/inventory/
|-- config/
|-- dto/
|-- entity/
|-- repository/
`-- web/

src/main/webapp/
|-- index.html
|-- styles.css
`-- js/
    |-- api.js
    |-- main.js
    |-- state.js
    |-- ui.js
    `-- modules/
```

## Modelo de datos

El sistema trabaja con al menos 6 tablas principales:

- `proveedores`
- `productos`
- `clientes`
- `pedidos`
- `detalles_pedido`
- `historial_entregas`

Relaciones principales:

- un proveedor puede tener muchos productos
- un cliente puede tener muchos pedidos
- un pedido puede tener muchos detalles
- cada detalle pertenece a un producto
- una entrega pertenece a un pedido

## Flujo funcional del sistema

1. Se registra un proveedor.
2. Se registran productos asociados a ese proveedor.
3. Se registra un cliente.
4. Se crea un pedido para ese cliente con uno o varios productos.
5. El sistema descuenta el stock de cada producto en la misma transaccion.
6. Se registra la entrega del pedido.
7. El historial de entregas puede consultarse por cliente.

## Endpoints REST

### Proveedores

- `GET /api/suppliers`
- `GET /api/suppliers/{id}`
- `POST /api/suppliers`
- `PUT /api/suppliers/{id}`
- `DELETE /api/suppliers/{id}`

### Productos

- `GET /api/products`
- `GET /api/products/{id}`
- `POST /api/products`
- `PUT /api/products/{id}`
- `DELETE /api/products/{id}`

### Clientes

- `GET /api/customers`
- `GET /api/customers/{id}`
- `POST /api/customers`
- `PUT /api/customers/{id}`
- `DELETE /api/customers/{id}`

### Pedidos

- `GET /api/orders`
- `GET /api/orders/{id}`
- `POST /api/orders`
- `PUT /api/orders/{id}/status`

### Entregas

- `GET /api/deliveries`
- `GET /api/deliveries?customerId={id}`
- `POST /api/deliveries`
- `PUT /api/deliveries/{id}`

## Tecnologias usadas

- Java 17
- Jakarta Servlet 6
- Jakarta Persistence 3.1
- Hibernate ORM 6
- MySQL
- Maven
- HTML5
- CSS3
- JavaScript vanilla
- Apache Tomcat 10

## Configuracion de base de datos

La aplicacion usa MySQL con esta configuracion por defecto:

- URL: `jdbc:mysql://localhost:3306/ucompensar_p2?createDatabaseIfNotExist=true&serverTimezone=UTC`
- usuario: `root`
- clave: vacia

Tambien puede configurarse con variables de entorno:

- `DB_URL`
- `DB_USER`
- `DB_PASSWORD`

## Compilacion

Para generar el `war`:

```powershell
$env:JAVA_HOME='C:\Program Files\JetBrains\IntelliJ IDEA 2026.1.1\jbr'
& 'C:\Program Files\JetBrains\IntelliJ IDEA 2026.1.1\plugins\maven\lib\maven3\bin\mvn.cmd' clean package
```

El artefacto generado queda en:

```text
target/ucompensar-inventario.war
```

## Despliegue

El proyecto fue probado en Apache Tomcat 10.1.x.

Pasos generales:

1. Compilar el proyecto con Maven.
2. Copiar `target/ucompensar-inventario.war` al directorio `webapps` de Tomcat.
3. Iniciar Tomcat.
4. Abrir la aplicacion en `http://localhost:8080/ucompensar-inventario/`.

## Pruebas funcionales realizadas

Se validaron estos escenarios:

- creacion de proveedor
- creacion de dos productos
- creacion de cliente
- creacion de pedido con multiples productos
- descuento automatico de stock
- registro de entrega
- consulta de historial de entregas por cliente

Adicionalmente:

- la aplicacion compila correctamente con Maven
- el `war` despliega correctamente en Tomcat 10
- las fechas en la API salen en formato `yyyy-MM-dd`

## Valor academico del proyecto

Este proyecto evidencia:

- uso de arquitectura por capas
- aplicacion de JPA sobre una base de datos relacional
- diseño de una API REST con servlets
- consumo de servicios desde frontend en JavaScript
- separacion modular del frontend
- implementacion de reglas de negocio reales sobre inventario y pedidos

## Mejoras futuras

- agregar una capa `service` para sacar mas logica de negocio de los servlets
- incorporar validaciones frontend mas completas
- agregar autenticacion y control de roles
- mejorar reportes y metricas del dashboard
- exportar consultas a PDF o Excel

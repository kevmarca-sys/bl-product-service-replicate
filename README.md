# bl-product-service-replicate

**Réplica** del servicio de negocio del catálogo de productos: mismo CRUD y mismo contrato que el principal,
sobre otra base **H2 en modo archivo** independiente. Recibe todas las escrituras del BFF y solo se lee cuando falla el principal.

| Dato | Valor |
|---|---|
| Puerto | `8082` |
| Base de datos | H2 en archivo: `./data/products-replica` (se crea sola al levantar el servicio) |
| Consola H2 | http://localhost:8082/h2-console |
| Tecnología | Java 17+, Spring Boot 3, Spring Data JPA, H2, Gradle |

## Estructura

```
ec.cat.bl.product
├── controller   ProductController         → endpoints /products
├── domain       Product                   → formato de la API + validaciones
├── entity       ProductEntity             → tabla PRODUCTOS en H2
├── repository   ProductEntityRepository   → acceso a datos (Spring Data JPA)
├── service      ProductService            → interfaz de negocio
│   ├── impl     ProductServiceImpl        → reglas: crear sin duplicar, 404, etc.
│   └── mapper   ProductMapper             → domain ⇄ entity
├── exception    ApiError, GlobalExceptionHandler, ...  → formato de error común
└── config       DelayFilter               → propiedad app.delay-ms
```

## Cómo levantarlo

Requisitos: Java 17 o superior.

```bash
./gradlew bootRun          # Linux / macOS
gradlew.bat bootRun        # Windows
```

En IntelliJ IDEA: abrir la carpeta del proyecto y ejecutar `BlProductServiceReplicateApplication`.

### Con retardo para probar el timeout del BFF (escenario E8)

```bash
gradlew.bat bootRun --args="--app.delay-ms=3000"
```

En IntelliJ: *Run → Edit Configurations → Program arguments*: `--app.delay-ms=3000`.

### Consola H2

Abrir http://localhost:8082/h2-console con:

- JDBC URL: `jdbc:h2:file:./data/products-replica`
- User: `sa`
- Password: *(vacío)*

Consulta: `SELECT * FROM PRODUCTOS;`

## Orden para levantar el sistema completo

1. `bl-product-service` (8081)
2. `bl-product-service-replicate` (8082)
3. `bff-product-service` (8080)

## Contrato

| Endpoint | Códigos |
|---|---|
| `POST /products` (el cuerpo trae el `id`) | 201 creado · 200 ya existía igual · 409 ya existía distinto · 400 inválido |
| `GET /products` | 200 |
| `GET /products/{id}` | 200 · 404 |
| `PUT /products/{id}` | 200 · 400 · 404 |
| `DELETE /products/{id}` | 204 · 404 |

El `id` (UUID) **no** lo genera este servicio: lo genera el BFF y llega en el cuerpo del POST,
para que el producto tenga el mismo id en el principal y en la réplica.

### Producto

```json
{
  "id": "3f6c2a8e-6d1b-4c2e-9a77-1b2c3d4e5f60",
  "nombre": "Teclado mecánico",
  "descripcion": "Switches rojos, distribución en español",
  "precio": 59.90,
  "stock": 25
}
```

Reglas: `nombre` obligatorio (1 a 100 caracteres) · `descripcion` opcional (máx. 500) ·
`precio` obligatorio, mayor que 0, con 2 decimales · `stock` obligatorio, mayor o igual a 0.

### Error

```json
{
  "timestamp": "2026-12-10T19:30:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "No existe el producto con id 3f6c2a8e-6d1b-4c2e-9a77-1b2c3d4e5f60",
  "path": "/products/3f6c2a8e-6d1b-4c2e-9a77-1b2c3d4e5f60"
}
```

### Crear dos veces el mismo id (sección 3.5)

Un reintento del BFF puede llegar después de que el primer intento sí se guardó:

- el id no existe → se crea → **201**
- ya existe con los mismos datos → no se duplica → **200**
- ya existe con datos distintos → **409**

# Taller de Integración: Comisariato

Taller 24-11 de Prácticas en Gestión de la Información (PUCE Manabí).

Son dos APIs que usan la misma base **Comisariato**. Aquí está la de Java (`java-api/`), que es mi parte. La de .NET la hace Andra Campana.

## Qué hace

Un API REST en Spring Boot que llama a los SP, la vista y la función de la base:

| Endpoint | Verbo | Usa |
|---|---|---|
| `/api/ventas` | POST | `usp_RegistrarVenta` |
| `/api/ventas/{ventaId}/anular` | POST | `usp_AnularVenta` |
| `/api/productos/stock-bajo` | GET | `vw_ProductosStockBajo` |
| `/api/empleados/{empleadoId}/ventas` | GET | `fn_VentasPorEmpleado` |
| `/api/productos/{productoId}/movimientos` | GET | `MovimientosInventario` |

Cada error devuelve su código: 400 si falta un dato, 404 si no existe, 409 si la factura se repite o la venta ya está anulada, 422 si no hay stock. Si sale un deadlock (1205) se reintenta una vez después de 1 segundo.

Usa JdbcTemplate sin JPA, records para los DTO y `@Transactional` en los service. Tiene Swagger y Actuator.

## Cómo correrlo

Necesita Java 17 o más, Maven y un SQL Server con la base `Comisariato_Esquetini` y TCP activo en el 1433. LocalDB no sirve, porque el driver de Java no se conecta por named pipes.

```bash
cd java-api
mvn package
java -jar target/java-api-1.0.0.jar
```

Los datos de conexión van en `application.yml` o en las variables `DB_URL`, `DB_USER` y `DB_PASSWORD`. Hay un `application.yml.example` de guía.

- Swagger: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health

Santiago Esquetini

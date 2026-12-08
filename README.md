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

### Credenciales

La clave **no** está en el repo. Se pasa por la variable `DB_PASSWORD`; si falta, el API no arranca. `DB_URL` y `DB_USER` son opcionales (por defecto `localhost:1433` y `sa`).

```powershell
# PowerShell
$env:DB_PASSWORD = "la-clave-de-tu-sql-server"
```

```bash
# bash
export DB_PASSWORD="la-clave-de-tu-sql-server"
```

Hay un `application.yml.example` de guía con todos los valores, incluido el pool de conexiones (HikariCP: máximo 8, mínimo 2, timeout de 5 s).

### Arrancar

```bash
cd java-api
mvn package
java -jar target/java-api-1.0.0.jar
```

- Swagger: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health

## Probar cada endpoint

Se puede probar desde Swagger o con curl. Los ids salen de los datos que ya tiene la base.

```bash
# registrar venta -> 201 (el total lo calcula el SP, no se manda)
curl -X POST localhost:8080/api/ventas -H "Content-Type: application/json" \
  -d '{"numeroFactura":"F-PRUEBA-100","clienteId":1,"empleadoId":1,"formaPago":"Efectivo","productoId":1,"cantidad":2}'
# la misma factura otra vez -> 409, sin numeroFactura -> 400, cantidad 999 -> 422

# anular venta -> 200; otra vez -> 409; venta 9999 -> 404
curl -X POST localhost:8080/api/ventas/{ventaId}/anular -H "Content-Type: application/json" -d '{"empleadoId":1}'

# productos con stock bajo -> 200
curl localhost:8080/api/productos/stock-bajo

# ventas de un empleado -> 200 (el 2 devuelve []); empleado 99 -> 404
curl localhost:8080/api/empleados/1/ventas

# movimientos de un producto -> 200; producto 999 -> 404
curl localhost:8080/api/productos/1/movimientos
```

| Código | Cuándo |
|---|---|
| 400 | falta un campo o el JSON está mal |
| 404 | no existe la venta, el empleado, el cliente o el producto |
| 409 | factura repetida o venta ya anulada |
| 422 | no hay stock |
| 500 | error no esperado, responde un mensaje corto sin stack trace |

Santiago Esquetini

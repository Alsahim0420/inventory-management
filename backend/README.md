# Backend API (Python + Flask + MySQL)

Servidor REST que usa la misma base de datos **inventario** que la aplicación Java. El frontend en Java Swing consume estas APIs cuando el backend está corriendo en **localhost:8080**.

## Requisitos

- Python 3.8+
- MySQL con la base de datos `inventario` y tablas creadas (ver `src/main/resources/schema.sql` en la raíz del proyecto)

## Configuración

Edita `config.py` si tu MySQL usa otro host, usuario o contraseña:

- `MYSQL_HOST`, `MYSQL_USER`, `MYSQL_PASSWORD`, `MYSQL_DATABASE`

## Instalación

```bash
cd backend
python3 -m venv venv
source venv/bin/activate   # En Windows: venv\Scripts\activate
pip install -r requirements.txt
```

## Ejecutar el servidor

```bash
# Desde backend/ con el venv activado
python app.py
```

El servidor queda en **http://localhost:8080**. La app Java detecta si está disponible y usa las APIs; si no, usa JDBC directo a MySQL.

## Endpoints (resumen)

| Método | Ruta | Descripción |
|--------|------|-------------|
| GET    | /api/product-types | Lista tipos de producto |
| POST   | /api/product-types | Crear tipo (body: `{"name": "..."}`) |
| DELETE | /api/product-types/:id | Eliminar tipo |
| GET    | /api/categories | Lista categorías |
| POST   | /api/categories | Crear categoría |
| DELETE | /api/categories/:id | Eliminar categoría |
| GET    | /api/vendors | Lista proveedores |
| POST   | /api/vendors | Crear proveedor (name, contact, phone) |
| DELETE | /api/vendors/:id | Eliminar proveedor |
| GET    | /api/purchases | Lista compras (con vendorName, purchaseDate, description) |
| POST   | /api/purchases | Crear compra (vendorId, purchaseDate, description) |
| DELETE | /api/purchases/:id | Eliminar compra |
| GET    | /api/products | Lista productos (id, serialNumber, statusType) |
| POST   | /api/products | Crear producto (serialNumber, statusType) |
| DELETE | /api/products/:id | Eliminar producto |
| GET    | /api/dashboard/counts | Conteos (totalProducts, available, assigned, maintenance, totalVendors) |
| GET    | /api/dashboard/recent | Últimos 20 productos |
| GET    | /api/dashboard/activity | Últimas 5 líneas de actividad |

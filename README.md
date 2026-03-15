# Inventory Management System

Aplicación de escritorio en **Java Swing** (frontend) y **backend en Python** (Flask) con base de datos **MySQL**. La app Java puede usar las APIs REST en localhost o, si el backend no está corriendo, conectarse a MySQL por JDBC.

## Requisitos

- Java 8 o superior
- Base de datos MySQL (o compatible)
- Driver JDBC: `mysql-connector-j` (MySQL 8.x) o `mysql-connector-java` (MySQL 5.x)

## Estructura del proyecto

- **Frontend (Java):** `src/inventory/` — Swing, paneles, cliente API (`api/ApiClient.java`), capa `DataService` (API o JDBC).
- **Backend (Python):** `backend/` — Flask, APIs REST en **localhost:8080**, conexión a MySQL **inventario**.
- **Base de datos:** MySQL, base **inventario** (misma para Java y Python).

```
src/inventory/
  AppColors.java, UIHelper.java, ...  - UI
  DatabaseConnection.java              - Conexión JDBC (fallback si no hay backend)
  DataService.java                    - Usa ApiClient si backend está activo, si no JDBC
  api/ApiClient.java                  - Cliente HTTP a localhost:8080
  DashboardPanel, ProductsPanel, ...  - Paneles conectados vía DataService

backend/
  app.py          - Servidor Flask (APIs)
  config.py       - Host, user, password MySQL
  requirements.txt
```

## Configuración de la base de datos

1. Editar `DatabaseConnection.java` con tu URL, usuario y contraseña:

```java
private static final String URL = "jdbc:mysql://localhost:3306/inventory_db";
private static final String USER = "root";
private static final String PASSWORD = "tu_password";
```

2. Crear la base de datos y tablas. **Recomendado:** usar el esquema completo en `src/main/resources/schema.sql` (incluye `product` con tipo, categoría, proveedor y compra). Si tu tabla `product` ya existe pero solo tiene `id`, `serialNumber`, `statusType`, ejecuta `src/main/resources/migration_product_fields.sql` para añadir las columnas `productType_id`, `category_id`, `vendor_id`, `purchase_id`.

   Ejemplo mínimo para MySQL:

```sql
CREATE DATABASE IF NOT EXISTS inventory_db;
USE inventory_db;

CREATE TABLE product_types (id INT AUTO_INCREMENT PRIMARY KEY, type_name VARCHAR(100));
CREATE TABLE categories (id INT AUTO_INCREMENT PRIMARY KEY, category_name VARCHAR(100));
CREATE TABLE vendors (id INT AUTO_INCREMENT PRIMARY KEY, vendor_name VARCHAR(150), contact_person VARCHAR(100), phone VARCHAR(50));
CREATE TABLE purchases (id INT AUTO_INCREMENT PRIMARY KEY, purchase_id VARCHAR(50), vendor_id INT, purchase_date DATE, description TEXT);
CREATE TABLE products (
  id INT AUTO_INCREMENT PRIMARY KEY,
  serial_number VARCHAR(100),
  product_type_id INT,
  category_id INT,
  vendor_id INT,
  purchase_id INT,
  status VARCHAR(20)
);
```

## Compilar y ejecutar

### Opción 1: Solo frontend Java (conexión directa a MySQL)

La app usa JDBC si el backend no está disponible.

```bash
mkdir -p out
javac -d out -cp ".:lib/*" src/inventory/*.java src/inventory/api/*.java
java -cp "out:lib/*" inventory.InventoryManagementApp
```

**Importante:** hay que compilar también `src/inventory/api/*.java` (ApiClient y demás), no solo `src/inventory/*.java`.

### Opción 2: Backend Python + frontend Java (APIs en local)

1. **Levantar el backend (Python):**
   ```bash
   cd backend
   python3 -m venv venv
   source venv/bin/activate   # Windows: venv\Scripts\activate
   pip install -r requirements.txt
   python app.py
   ```
   Servidor en **http://localhost:8080**.

2. **Compilar y ejecutar la app Java** (mismo comando que arriba). La app detecta el backend y usa las APIs; si no está corriendo, usa MySQL por JDBC.

Configuración MySQL del backend: `backend/config.py` (misma base **inventario** que en `DatabaseConnection.java`).

## Pantallas

| Pantalla        | Contenido principal |
|-----------------|---------------------|
| **Dashboard**   | Tarjetas de resumen (total productos, disponibles, asignados, proveedores) y tabla de productos recientes |
| **Products**    | Formulario (número de serie, tipo, categoría, proveedor, compra, estado), botones Guardar/Limpiar, tabla con búsqueda y eliminar |
| **Product Types** | Nombre del tipo, Alta tipo / Eliminar tipo, tabla de tipos |
| **Categories**  | Nombre de categoría, Alta categoría / Eliminar categoría, tabla |
| **Vendors**     | Nombre, contacto, teléfono, Guardar / Eliminar, tabla |
| **Purchases**   | ID compra, proveedor, fecha, descripción, Guardar / Limpiar, historial |
| **Reports**     | Filtros (categoría, proveedor, estado), Generar reporte, Exportar CSV, tabla de resultados |

Los botones están preparados para que en cada panel se implementen las operaciones JDBC (INSERT, UPDATE, DELETE, SELECT) según las tablas anteriores.

-- Asegura que la tabla product tenga tipo, categoría, proveedor y compra.
-- Ejecutar solo si tu tabla product fue creada sin estas columnas.
-- Si sale error "Duplicate column name", esa columna ya existe (ignorar o comentar esa línea).

USE inventario;

ALTER TABLE product ADD COLUMN productType_id INT NULL;
ALTER TABLE product ADD COLUMN category_id INT NULL;
ALTER TABLE product ADD COLUMN vendor_id INT NULL;
ALTER TABLE product ADD COLUMN purchase_id INT NULL;

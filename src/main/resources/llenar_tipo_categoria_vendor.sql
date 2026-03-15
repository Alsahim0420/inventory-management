-- Rellenar Type, Category y Vendor en la base de datos (inventario)
-- Ejecutar en MySQL Workbench sobre la base "inventario"

USE inventario;

-- 1) Añadir columnas a product si no existen (si da error "Duplicate column", esa columna ya está; comenta esa línea)
ALTER TABLE product ADD COLUMN productType_id INT NULL;
ALTER TABLE product ADD COLUMN category_id INT NULL;
ALTER TABLE product ADD COLUMN vendor_id INT NULL;
ALTER TABLE product ADD COLUMN purchase_id INT NULL;

-- 2) Insertar tipos, categorías y proveedores de ejemplo (solo si no tienes ninguno)
INSERT INTO product_type (name) SELECT 'Laptop' WHERE NOT EXISTS (SELECT 1 FROM product_type LIMIT 1);
INSERT INTO product_type (name) SELECT 'Monitor' WHERE (SELECT COUNT(*) FROM product_type) < 2;
INSERT INTO product_type (name) SELECT 'Teclado' WHERE (SELECT COUNT(*) FROM product_type) < 3;
INSERT INTO category (name) SELECT 'Electrónica' WHERE NOT EXISTS (SELECT 1 FROM category LIMIT 1);
INSERT INTO category (name) SELECT 'Oficina' WHERE (SELECT COUNT(*) FROM category) < 2;
INSERT INTO vendor (name, contact, phone) SELECT 'Proveedor A', 'Contacto A', '111' WHERE NOT EXISTS (SELECT 1 FROM vendor LIMIT 1);
INSERT INTO vendor (name, contact, phone) SELECT 'Proveedor B', 'Contacto B', '222' WHERE (SELECT COUNT(*) FROM vendor) < 2;

-- 3) Asignar a todos los productos que tengan NULL el primer tipo, categoría y proveedor
UPDATE product SET productType_id = (SELECT id FROM product_type ORDER BY id LIMIT 1) WHERE productType_id IS NULL;
UPDATE product SET category_id = (SELECT id FROM category ORDER BY id LIMIT 1) WHERE category_id IS NULL;
UPDATE product SET vendor_id = (SELECT id FROM vendor ORDER BY id LIMIT 1) WHERE vendor_id IS NULL;

-- Opcional: asignar distintos tipos por fila (ejemplo)
-- UPDATE product SET productType_id = 1 WHERE id IN (1,2,3);
-- UPDATE product SET productType_id = 2 WHERE id IN (4,5,6);
-- UPDATE product SET category_id = 2 WHERE id IN (2,4,6);
-- etc.

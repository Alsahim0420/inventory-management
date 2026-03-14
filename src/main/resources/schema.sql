-- Database: inventario
-- Connection: jdbc:mysql://localhost:3306/inventario  user: root  password: root

CREATE DATABASE IF NOT EXISTS inventario;
USE inventario;

CREATE TABLE IF NOT EXISTS product_type (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS category (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS vendor (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(150),
  contact VARCHAR(100),
  phone VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS purchase (
  id INT AUTO_INCREMENT PRIMARY KEY,
  vendor_id INT,
  purchase_date DATE,
  description TEXT
);

CREATE TABLE IF NOT EXISTS product (
  id INT AUTO_INCREMENT PRIMARY KEY,
  serialNumber VARCHAR(100),
  productType_id INT,
  category_id INT,
  vendor_id INT,
  purchase_id INT,
  statusType VARCHAR(50)
);

-- Optional sample data for combos
INSERT INTO product_type (name) VALUES ('Laptop'), ('Monitor'), ('Keyboard');
INSERT INTO category (name) VALUES ('Electronics'), ('Office');
INSERT INTO vendor (name, contact, phone) VALUES ('Vendor A', 'Contact A', '111'), ('Vendor B', 'Contact B', '222');

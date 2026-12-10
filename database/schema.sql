-- Courier Management System : MySQL 8 schema
-- Run:  mysql -u root -p < database/schema.sql

CREATE DATABASE IF NOT EXISTS courier_db
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE courier_db;

CREATE TABLE IF NOT EXISTS users (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  full_name     VARCHAR(60)  NOT NULL,
  email         VARCHAR(100) NOT NULL UNIQUE,
  username      VARCHAR(20)  NOT NULL UNIQUE,
  phone         CHAR(10)     NOT NULL,
  password_hash VARCHAR(100) NOT NULL,           -- BCrypt hash, never plaintext
  role          ENUM('CUSTOMER','ADMIN') NOT NULL DEFAULT 'CUSTOMER',
  created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS couriers (
  id               INT AUTO_INCREMENT PRIMARY KEY,
  tracking_no      CHAR(13)     NOT NULL UNIQUE,  -- CMS + 10 digits
  customer_id      INT          NOT NULL,
  sender_name      VARCHAR(60)  NOT NULL,
  sender_phone     CHAR(10)     NOT NULL,
  sender_address   VARCHAR(200) NOT NULL,
  sender_city      VARCHAR(40)  NOT NULL,
  sender_pincode   CHAR(6)      NOT NULL,
  receiver_name    VARCHAR(60)  NOT NULL,
  receiver_phone   CHAR(10)     NOT NULL,
  receiver_address VARCHAR(200) NOT NULL,
  receiver_city    VARCHAR(40)  NOT NULL,
  receiver_pincode CHAR(6)      NOT NULL,
  package_type     ENUM('DOCUMENT','PARCEL','FRAGILE','ELECTRONICS','CLOTHING') NOT NULL,
  weight_kg        DECIMAL(5,2) NOT NULL,
  service_type     ENUM('STANDARD','EXPRESS','OVERNIGHT') NOT NULL,
  description      VARCHAR(200) NULL,
  cost             DECIMAL(9,2) NOT NULL,
  status           ENUM('BOOKED','PICKED_UP','IN_TRANSIT','OUT_FOR_DELIVERY','DELIVERED','CANCELLED')
                   NOT NULL DEFAULT 'BOOKED',
  created_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_courier_user FOREIGN KEY (customer_id) REFERENCES users(id),
  INDEX idx_courier_customer (customer_id),
  INDEX idx_courier_status (status)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS tracking_events (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  courier_id  INT          NOT NULL,
  status      VARCHAR(20)  NOT NULL,
  location    VARCHAR(80)  NOT NULL,
  note        VARCHAR(150) NULL,
  created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_event_courier FOREIGN KEY (courier_id) REFERENCES couriers(id) ON DELETE CASCADE,
  INDEX idx_event_courier (courier_id)
) ENGINE=InnoDB;

-- The default administrator (admin / Admin@123) is created automatically
-- on first start-up by com.courier.listener.AppInitListener.

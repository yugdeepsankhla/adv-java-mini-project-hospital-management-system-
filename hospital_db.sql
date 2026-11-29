-- Hospital Management System - database setup
-- Run this once in MySQL (Workbench, or: mysql -u root -p < hospital_db.sql)

CREATE DATABASE IF NOT EXISTS hospital_db;
USE hospital_db;

CREATE TABLE IF NOT EXISTS patients (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    age INT,
    gender VARCHAR(10),
    phone VARCHAR(15),
    disease VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS appointments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id INT NOT NULL,
    doctor VARCHAR(100) NOT NULL,
    appt_date DATE NOT NULL,
    reason VARCHAR(200),
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE
);

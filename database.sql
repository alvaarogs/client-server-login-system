CREATE DATABASE login_system;
USE login_system;

CREATE TABLE usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50),
    password_hash VARCHAR(255)
);

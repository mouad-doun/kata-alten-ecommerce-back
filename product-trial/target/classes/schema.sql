CREATE TABLE PRODUCTS (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(255) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(1000),
    image VARCHAR(255),
    category VARCHAR(255),
    price DOUBLE,
    quantity INT,
    internal_reference VARCHAR(255),
    shell_id BIGINT,
    inventory_status VARCHAR(20),
    rating DOUBLE,
    created_at BIGINT,
    updated_at BIGINT
);

CREATE TABLE USERS (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    firstname VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL
);


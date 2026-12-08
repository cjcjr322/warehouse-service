CREATE TABLE products (
                          id BIGSERIAL PRIMARY KEY,
                          name VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE supplies (
                          id BIGSERIAL PRIMARY KEY,
                          supply_number VARCHAR(100) NOT NULL UNIQUE,
                          created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE batches (
                         id BIGSERIAL PRIMARY KEY,
                         supply_id BIGINT NOT NULL REFERENCES supplies(id) ON DELETE CASCADE,
                         product_id BIGINT NOT NULL REFERENCES products(id),
                         quantity NUMERIC(10, 3) NOT NULL CHECK (quantity > 0),
                         expiration_date DATE NOT NULL,
                         created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE dishes (
                        id BIGSERIAL PRIMARY KEY,
                        name VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE recipe_items (
                              id BIGSERIAL PRIMARY KEY,
                              dish_id BIGINT NOT NULL REFERENCES dishes(id) ON DELETE CASCADE,
                              product_id BIGINT NOT NULL REFERENCES products(id),
                              quantity NUMERIC(10, 3) NOT NULL CHECK (quantity > 0),
                              UNIQUE(dish_id, product_id)
);

CREATE TABLE orders (
                        id BIGSERIAL PRIMARY KEY,
                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        status VARCHAR(50) NOT NULL DEFAULT 'COMPLETED'
);

CREATE TABLE order_items (
                             id BIGSERIAL PRIMARY KEY,
                             order_id BIGINT NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
                             dish_id BIGINT NOT NULL REFERENCES dishes(id),
                             quantity INT NOT NULL CHECK (quantity > 0)
);
-- Garante unicidade do nome no nivel do banco (defesa real contra duplicado, mesmo em corrida).
-- A checagem no use case (existsByName) da o 409 amigavel; este UNIQUE e a garantia final.
ALTER TABLE products
    ADD CONSTRAINT uk_products_name UNIQUE (name);

-- Soft delete: coluna 'active'. Produtos nascem ativos; deletar = marcar active = false.
-- Linhas existentes recebem true (DEFAULT) para nao quebrar o NOT NULL.
ALTER TABLE products
    ADD COLUMN active BOOLEAN NOT NULL DEFAULT true;

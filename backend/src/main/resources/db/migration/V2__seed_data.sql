-- Senha: admin (BCrypt hash)
INSERT INTO users (username, email, password, role, active) 
VALUES ('admin', 'admin@lojamoda.com', '$2a$10$ByI78bLvYi96urT.2J.J1uy6.tG8FfG1aK5hUe/M5.b2vVzL4qDFe', 'ADMIN', 1);

INSERT INTO categories (id, name, description, active) VALUES
(1, 'Feminino', 'Moda feminina, vestidos, blusas e calças', 1),
(2, 'Masculino', 'Moda masculina, camisas, calças e casacos', 1),
(3, 'Infantil', 'Moda infantil para todas as idades', 1),
(4, 'Acessórios', 'Cintos, bolsas, bonés e outros acessórios', 1);

-- Produtos
INSERT INTO products (id, name, model, description, category_id, active) VALUES
(1, 'Camisa Polo', 'Slim Fit', 'Camisa polo masculina em algodão piquet de alta qualidade.', 2, 1),
(2, 'Vestido Midi', 'Casual Florido', 'Vestido midi soltinho com estampa floral, perfeito para o dia a dia.', 1, 1),
(3, 'Calça Jeans', 'Skinny High', 'Calça jeans feminina com cintura alta e elastano.', 1, 1),
(4, 'Camiseta Infantil', 'Algodão Fun', 'Camiseta infantil unissex estampada 100% algodão.', 3, 1),
(5, 'Cinto de Couro', 'Social Elegance', 'Cinto social masculino de couro legítimo com fivela de metal.', 4, 1),
(6, 'Jaqueta Corta Vento', 'Sport Active', 'Jaqueta corta vento leve e impermeável para atividades físicas.', 2, 1);

-- Variações de tamanho e cor
-- Camisa Polo (id 1)
INSERT INTO product_variants (product_id, size, color, stock_quantity, active) VALUES
(1, 'P', 'Azul Marinho', 10, 1),
(1, 'M', 'Azul Marinho', 15, 1),
(1, 'G', 'Azul Marinho', 8, 1),
(1, 'M', 'Branca', 12, 1),
(1, 'G', 'Branca', 5, 1);

-- Vestido Midi (id 2)
INSERT INTO product_variants (product_id, size, color, stock_quantity, active) VALUES
(2, 'P', 'Floral Vermelho', 5, 1),
(2, 'M', 'Floral Vermelho', 7, 1),
(2, 'G', 'Floral Vermelho', 4, 1);

-- Calça Jeans (id 3)
INSERT INTO product_variants (product_id, size, color, stock_quantity, active) VALUES
(3, '36', 'Jeans Claro', 6, 1),
(3, '38', 'Jeans Claro', 12, 1),
(3, '40', 'Jeans Claro', 10, 1),
(3, '38', 'Jeans Escuro', 8, 1);

-- Camiseta Infantil (id 4)
INSERT INTO product_variants (product_id, size, color, stock_quantity, active) VALUES
(4, '4 anos', 'Amarela', 20, 1),
(4, '6 anos', 'Amarela', 15, 1),
(4, '8 anos', 'Verde', 10, 1);

-- Cinto de Couro (id 5)
INSERT INTO product_variants (product_id, size, color, stock_quantity, active) VALUES
(5, 'U', 'Preto', 25, 1),
(5, 'U', 'Café', 15, 1);

-- Jaqueta Corta Vento (id 6)
INSERT INTO product_variants (product_id, size, color, stock_quantity, active) VALUES
(6, 'M', 'Preta', 10, 1),
(6, 'G', 'Preta', 12, 1),
(6, 'GG', 'Preta', 4, 1);

-- Mídias
INSERT INTO product_media (product_id, media_type, file_path, file_name, is_primary, display_order) VALUES
(1, 'IMAGE', '/uploads/products/polo_navy.jpg', 'polo_navy.jpg', 1, 1),
(2, 'IMAGE', '/uploads/products/vestido_floral.jpg', 'vestido_floral.jpg', 1, 1),
(3, 'IMAGE', '/uploads/products/jeans_skinny.jpg', 'jeans_skinny.jpg', 1, 1),
(4, 'IMAGE', '/uploads/products/kids_fun.jpg', 'kids_fun.jpg', 1, 1),
(5, 'IMAGE', '/uploads/products/cinto_preto.jpg', 'cinto_preto.jpg', 1, 1),
(6, 'IMAGE', '/uploads/products/cortavento_preto.jpg', 'cortavento_preto.jpg', 1, 1);

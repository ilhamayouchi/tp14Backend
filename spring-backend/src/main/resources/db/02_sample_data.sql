-- À exécuter APRÈS le premier démarrage de l'application (les tables doivent exister).
-- Les ids explicites + INSERT IGNORE permettent de rejouer le script sans doublons.
USE lab3_db;

INSERT IGNORE INTO categories (id, name) VALUES
  (1, 'Électronique'),
  (2, 'Livres');

INSERT IGNORE INTO products (id, name, price, category_id) VALUES
  (1, 'Smartphone', 699.99, 1),
  (2, 'Laptop', 1199.00, 1),
  (3, 'Roman', 19.90, 2);

INSERT IGNORE INTO orders (id, order_date) VALUES
  (1, NOW());

INSERT IGNORE INTO order_items (id, product_id, quantity, order_id) VALUES
  (1, 1, 2, 1),
  (2, 3, 1, 1);

-- Vérifications
SELECT * FROM categories;
SELECT * FROM products;
SELECT o.id, o.order_date, i.product_id, i.quantity
FROM orders o JOIN order_items i ON i.order_id = o.id;

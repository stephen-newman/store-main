INSERT INTO product (id, description) VALUES (1, 'Widget');
INSERT INTO product (id, description) VALUES (2, 'Gadget');
INSERT INTO product (id, description) VALUES (3, 'Doohickey');
INSERT INTO product (id, description) VALUES (4, 'Thingamajig');
INSERT INTO product (id, description) VALUES (5, 'Gizmo');

INSERT INTO order_product (order_id, product_id) VALUES (1, 1);
INSERT INTO order_product (order_id, product_id) VALUES (1, 2);
INSERT INTO order_product (order_id, product_id) VALUES (2, 3);
INSERT INTO order_product (order_id, product_id) VALUES (3, 1);
INSERT INTO order_product (order_id, product_id) VALUES (3, 4);
INSERT INTO order_product (order_id, product_id) VALUES (4, 5);
INSERT INTO order_product (order_id, product_id) VALUES (5, 2);
INSERT INTO order_product (order_id, product_id) VALUES (5, 3);

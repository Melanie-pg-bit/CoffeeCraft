-- CoffeeCraft - Avance 4: datos de ejemplo (ejecutar después de 01_esquema.sql)

INSERT INTO cliente (id, nombre, email, telefono, direccion) VALUES
 (1, 'Hillary Morales',  'hmorales@correo.com',  '(054) 555-0101', 'Av. Ejército 101, Arequipa'),
 (2, 'Melany Gomez',     'mgomez@correo.com',    '(054) 555-0102', 'Calle Mercaderes 45, Arequipa'),
 (3, 'Melanie Paredes',  'mparedes@correo.com',  '(054) 555-0103', NULL),
 (4, 'Carlos Quispe',    'cquispe@otro.org',     NULL,             NULL);

INSERT INTO grano (nombre, origen, precio_extra, tiempo_extra) VALUES
 ('Arábica', 'Etiopía', 2.50, 1),
 ('Typica',  'Perú',    1.50, 0),
 ('Robusta', 'Vietnam', 1.00, 0),
 ('Geisha',  'Panamá',  4.50, 2);

INSERT INTO agregado (nombre, categoria, precio, tiempo) VALUES
 ('Leche entera',            'Leche',   2.00, 1),
 ('Leche deslactosada',      'Leche',   2.00, 1),
 ('Leche almendra',          'Leche',   2.00, 1),
 ('Leche avena',             'Leche',   2.00, 1),
 ('Jarabe de vainilla',      'Jarabe',  1.50, 0),
 ('Jarabe de caramelo',      'Jarabe',  1.50, 0),
 ('Jarabe de avellana',      'Jarabe',  1.50, 0),
 ('Topping de canela',       'Topping', 1.00, 1),
 ('Topping de crema batida', 'Topping', 1.00, 1),
 ('Topping de chocolate',    'Topping', 1.00, 1);

INSERT INTO pedido (id, id_cliente, fecha, estado, descuento_pct) VALUES
 (1, 1, '2026-11-20 09:15:00', 'ENTREGADO',      0),
 (2, 1, '2026-11-28 10:40:00', 'LISTO',         10),
 (3, 2, '2026-11-29 08:05:00', 'EN_PREPARACION', 0),
 (4, 3, '2026-12-01 16:30:00', 'PENDIENTE',      0);

INSERT INTO bebida (id, id_pedido, tipo, tamano, temperatura, grano, valor_extra, precio, tiempo) VALUES
 (1, 1, 'LATTE',      'MEDIANO', 'CALIENTE', 'Arábica', 80, 12.50, 5),
 (2, 1, 'ESPRESSO',   'PEQUENO', 'CALIENTE', 'Robusta',  2,  7.00, 3),
 (3, 2, 'CAPPUCCINO', 'GRANDE',  'CALIENTE', 'Geisha',   3, 18.90, 7),
 (4, 3, 'FRAPPE',     'GRANDE',  'FRIO',     'Typica',   8, 16.40, 6),
 (5, 4, 'AMERICANO',  'MEDIANO', 'CALIENTE', 'Typica', 150, 10.20, 4);

INSERT INTO bebida_agregado (id_bebida, agregado, cantidad) VALUES
 (1, 'Leche avena',        1),
 (1, 'Jarabe de vainilla', 2),
 (3, 'Leche entera',       1),
 (3, 'Topping de canela',  1),
 (4, 'Jarabe de caramelo', 1),
 (4, 'Topping de crema batida', 1);
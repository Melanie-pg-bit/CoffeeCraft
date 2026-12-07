-- CoffeeCraft - Avance 4: consultas (ejecutar después de 02_datos.sql)

-- Consulta 1 (JOIN + GROUP BY + SUM): cuánto ha gastado cada cliente
SELECT c.nombre AS cliente, COUNT(DISTINCT p.id) AS pedidos, SUM(b.precio) AS gastado
FROM cliente c
INNER JOIN pedido p ON p.id_cliente = c.id
INNER JOIN bebida b ON b.id_pedido = p.id
GROUP BY c.nombre
ORDER BY gastado DESC;

-- Consulta 2 (LEFT JOIN + IS NULL): clientes que aún no han hecho pedidos
SELECT c.id, c.nombre
FROM cliente c
LEFT JOIN pedido p ON p.id_cliente = c.id
WHERE p.id IS NULL;

-- Extra: UPDATE y DELETE (DML)
UPDATE pedido SET estado = 'ENTREGADO' WHERE id = 2;
SELECT id, estado FROM pedido ORDER BY id;
DELETE FROM cliente WHERE id = 3;   -- borra también sus pedidos y bebidas (ON DELETE CASCADE)
SELECT COUNT(*) AS pedidos_restantes FROM pedido;
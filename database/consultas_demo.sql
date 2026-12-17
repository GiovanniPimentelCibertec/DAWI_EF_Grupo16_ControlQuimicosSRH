USE BD_QUIMICOS_SRH;
GO

SELECT t.name AS tabla, SUM(p.rows) AS filas
FROM sys.tables t
JOIN sys.partitions p ON p.object_id = t.object_id AND p.index_id IN (0, 1)
GROUP BY t.name
ORDER BY t.name;

SELECT codigo, nombre, kg_por_galon, stock_kg, stock_minimo_kg
FROM quimico;

SELECT TOP 10 c.id_consumo, c.fecha_hora, c.turno, q.nombre AS quimico, c.kg
FROM consumo c
JOIN quimico q ON q.id_quimico = c.id_quimico
ORDER BY c.fecha_hora DESC;

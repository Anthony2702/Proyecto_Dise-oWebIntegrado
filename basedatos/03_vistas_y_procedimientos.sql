-- ============================================================
-- Portal de Gestion de Clientes y Licencias - AUTODEV
-- Vistas y procedimientos almacenados (MySQL)
-- Se puede ejecutar varias veces: reemplaza los objetos existentes.
-- Anthony Flores - U24221515
-- ============================================================

USE autodev_db;

-- ------------------------------------------------------------
-- Vista: detalle de licencias con cliente, producto y dias restantes.
-- Sirve para reportes y consultas directas sin repetir los JOIN.
-- ------------------------------------------------------------
CREATE OR REPLACE VIEW vw_licencia_detalle AS
SELECT l.id_licencia,
       c.ruc,
       c.razon_social,
       c.contacto,
       p.codigo                           AS codigo_producto,
       p.nombre                           AS producto,
       l.fecha_inicio,
       l.fecha_fin,
       l.monto_contrato,
       l.estado,
       DATEDIFF(l.fecha_fin, CURDATE())   AS dias_restantes
FROM licencia l
INNER JOIN cliente  c ON c.id_cliente  = l.id_cliente
INNER JOIN producto p ON p.id_producto = l.id_producto;

-- ------------------------------------------------------------
-- Vista: recaudacion por anio y medio de pago.
-- ------------------------------------------------------------
CREATE OR REPLACE VIEW vw_recaudacion_anual AS
SELECT YEAR(fecha_pago) AS anio,
       medio_pago,
       COUNT(*)         AS cantidad_pagos,
       SUM(monto)       AS total
FROM pago
GROUP BY YEAR(fecha_pago), medio_pago;

-- ------------------------------------------------------------
-- Procedimiento: marca como VENCIDA las licencias vigentes cuya fecha de fin ya paso.
-- La aplicacion hace lo mismo cada dia; este procedimiento permite hacerlo desde MySQL.
-- Uso: CALL sp_marcar_licencias_vencidas(@n); SELECT @n;
-- ------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_marcar_licencias_vencidas;

DELIMITER //
CREATE PROCEDURE sp_marcar_licencias_vencidas(OUT p_actualizadas INT)
BEGIN
    UPDATE licencia
       SET estado = 'VENCIDA'
     WHERE estado = 'VIGENTE'
       AND fecha_fin < CURDATE();
    SET p_actualizadas = ROW_COUNT();
END //
DELIMITER ;

-- ============================================================
-- Portal AUTODEV - Usuario de MySQL para la aplicacion (minimo privilegio)
--
-- La aplicacion NO debe conectarse como root. Este usuario solo puede leer,
-- insertar y actualizar datos de autodev_db: no puede borrar filas, ni borrar
-- o crear tablas, ni entrar a otras bases de datos.
--
-- Despues de ejecutarlo, poner en autodev.properties (archivo externo):
--   autodev.db.usuario=autodev_portal
--   autodev.db.clave=<la clave de abajo>
-- CAMBIAR la clave antes de usarlo en un servidor real.
-- ============================================================

CREATE USER IF NOT EXISTS 'autodev_portal'@'localhost' IDENTIFIED BY 'Autodev_Portal_2026!';

GRANT SELECT, INSERT, UPDATE ON autodev_db.* TO 'autodev_portal'@'localhost';
GRANT EXECUTE ON PROCEDURE autodev_db.sp_marcar_licencias_vencidas TO 'autodev_portal'@'localhost';

FLUSH PRIVILEGES;

-- Verificacion
SHOW GRANTS FOR 'autodev_portal'@'localhost';

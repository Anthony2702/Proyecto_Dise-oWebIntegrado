-- ============================================================
-- Portal AUTODEV - Migracion de claves a BCrypt
-- Para bases creadas con la version 1.0 (APF1), que guardaba las claves en texto plano.
-- Solo cambia las filas que todavia tienen la clave de prueba original.
-- ============================================================

USE autodev_db;

UPDATE usuario
   SET clave = '$2a$10$edQcqV1vkz4hTCh9i7sP6eMZPp.SQHGDgShpMhPTwcKtPY5Grkc9G'
 WHERE correo = 'admin@autodev.pe' AND clave = 'admin123';

UPDATE usuario
   SET clave = '$2a$10$eHKLfcyRWdCLxu5QdMwpguWoQPPZ5ahcqjNibZpvb0.aO189/6/Dy'
 WHERE correo = 'ventas@autodev.pe' AND clave = 'ventas123';

-- Verificacion: ninguna clave debe tener menos de 60 caracteres
SELECT correo, LENGTH(clave) AS longitud_clave FROM usuario;

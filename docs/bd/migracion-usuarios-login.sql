-- =====================================================================
--  MIGRACION: USUARIOS para registro de cuentas y login
--  Sistema Web de Tickets de Soporte Tecnico
--
--  Para actualizar la BD ACTUAL sin perder informacion.
--  - NO usa DROP TABLE, TRUNCATE ni DELETE.
--  - NO toca TICKETS ni HISTORIAL_ATENCION (T-001 y sus relaciones se conservan).
--  - Se puede ejecutar mas de una vez sin danar nada (es idempotente).
--
--  Ejecutar en Oracle Cloud: Database actions > SQL, conectado como ADMIN,
--  Aqui solo esta su PASSWORD_HASH (PBKDF2-HMAC-SHA256, ver security/PasswordHash.java).
-- =====================================================================

SET SERVEROUTPUT ON

ALTER SESSION SET CURRENT_SCHEMA = TICKETS_APP;


-- ---------------------------------------------------------------------
-- PASO 1. Agregar columnas NOMBRE y PASSWORD_HASH (solo si no existen)
-- ---------------------------------------------------------------------
DECLARE
v_existe NUMBER;
BEGIN
SELECT COUNT(*) INTO v_existe FROM ALL_TAB_COLUMNS
WHERE OWNER = 'TICKETS_APP' AND TABLE_NAME = 'USUARIOS' AND COLUMN_NAME = 'NOMBRE';
IF v_existe = 0 THEN
        EXECUTE IMMEDIATE 'ALTER TABLE TICKETS_APP.USUARIOS ADD (NOMBRE VARCHAR2(100))';
        DBMS_OUTPUT.PUT_LINE('Columna NOMBRE agregada.');
ELSE
        DBMS_OUTPUT.PUT_LINE('Columna NOMBRE ya existia.');
END IF;

SELECT COUNT(*) INTO v_existe FROM ALL_TAB_COLUMNS
WHERE OWNER = 'TICKETS_APP' AND TABLE_NAME = 'USUARIOS' AND COLUMN_NAME = 'PASSWORD_HASH';
IF v_existe = 0 THEN
        EXECUTE IMMEDIATE 'ALTER TABLE TICKETS_APP.USUARIOS ADD (PASSWORD_HASH VARCHAR2(255))';
        DBMS_OUTPUT.PUT_LINE('Columna PASSWORD_HASH agregada.');
ELSE
        DBMS_OUTPUT.PUT_LINE('Columna PASSWORD_HASH ya existia.');
END IF;
END;
/


-- ---------------------------------------------------------------------
-- PASO 2. Las cuentas nuevas son USUARIO por defecto (registro)
--         El CHECK CK_USUARIOS_ROL ya limita a USUARIO o TECNICO.
-- ---------------------------------------------------------------------
ALTER TABLE USUARIOS MODIFY (ROL DEFAULT 'USUARIO');


-- ---------------------------------------------------------------------
-- PASO 3. Nombre y contrasena de prueba para las cuentas existentes.
--         Se actualizan por CORREO (se conserva su ID_USUARIO).
--         Si alguna no existiera, se crea.
-- ---------------------------------------------------------------------
MERGE INTO USUARIOS u
    USING (SELECT 'usuario@utez.edu.mx' AS CORREO,
                  'Usuario de Prueba'   AS NOMBRE,
                  'USUARIO'             AS ROL,
                  'pbkdf2_sha256$210000$gonXFrFar37LORl2ukH/wQ==$FqzPfF6Tc1UD/cej35NBqcrA2nVEF+890VqI1fFZnXU=' AS PASSWORD_HASH
           FROM DUAL) s
    ON (u.CORREO = s.CORREO)
    WHEN MATCHED THEN
        UPDATE SET u.NOMBRE = s.NOMBRE, u.ROL = s.ROL, u.PASSWORD_HASH = s.PASSWORD_HASH
    WHEN NOT MATCHED THEN
        INSERT (CORREO, NOMBRE, ROL, PASSWORD_HASH) VALUES (s.CORREO, s.NOMBRE, s.ROL, s.PASSWORD_HASH);

MERGE INTO USUARIOS u
    USING (SELECT 'tecnico@utez.edu.mx' AS CORREO,
                  'Tecnico de Soporte'  AS NOMBRE,
                  'TECNICO'             AS ROL,
                  'pbkdf2_sha256$210000$uf8xvZ+YBHPvPVhsVJAkKg==$M+GenpS7N1uJcNxbLoQCj/yR5Vo5wuhdFxFqKjgZll0=' AS PASSWORD_HASH
           FROM DUAL) s
    ON (u.CORREO = s.CORREO)
    WHEN MATCHED THEN
        UPDATE SET u.NOMBRE = s.NOMBRE, u.ROL = s.ROL, u.PASSWORD_HASH = s.PASSWORD_HASH
    WHEN NOT MATCHED THEN
        INSERT (CORREO, NOMBRE, ROL, PASSWORD_HASH) VALUES (s.CORREO, s.NOMBRE, s.ROL, s.PASSWORD_HASH);

COMMIT;


-- ---------------------------------------------------------------------
-- PASO 4. NOMBRE y PASSWORD_HASH obligatorios (NOT NULL).
--         Solo se aplica si TODAS las filas ya tienen valor; si hay
--         otras cuentas sin nombre o sin contrasena, avisa y no cambia nada.
-- ---------------------------------------------------------------------
DECLARE
v_vacios   NUMBER;
    v_nullable VARCHAR2(1);
BEGIN
SELECT COUNT(*) INTO v_vacios FROM TICKETS_APP.USUARIOS
WHERE NOMBRE IS NULL OR PASSWORD_HASH IS NULL;

IF v_vacios > 0 THEN
        DBMS_OUTPUT.PUT_LINE('AVISO: ' || v_vacios || ' cuenta(s) sin NOMBRE o PASSWORD_HASH. '
                             || 'No se aplico NOT NULL. Completen esas cuentas y vuelvan a ejecutar.');
ELSE
SELECT NULLABLE INTO v_nullable FROM ALL_TAB_COLUMNS
WHERE OWNER = 'TICKETS_APP' AND TABLE_NAME = 'USUARIOS' AND COLUMN_NAME = 'NOMBRE';
IF v_nullable = 'Y' THEN
            EXECUTE IMMEDIATE 'ALTER TABLE TICKETS_APP.USUARIOS MODIFY (NOMBRE NOT NULL)';
END IF;

SELECT NULLABLE INTO v_nullable FROM ALL_TAB_COLUMNS
WHERE OWNER = 'TICKETS_APP' AND TABLE_NAME = 'USUARIOS' AND COLUMN_NAME = 'PASSWORD_HASH';
IF v_nullable = 'Y' THEN
            EXECUTE IMMEDIATE 'ALTER TABLE TICKETS_APP.USUARIOS MODIFY (PASSWORD_HASH NOT NULL)';
END IF;

        DBMS_OUTPUT.PUT_LINE('NOMBRE y PASSWORD_HASH ahora son NOT NULL.');
END IF;
END;
/


-- ---------------------------------------------------------------------
-- PASO 5. Verificacion
-- ---------------------------------------------------------------------
-- Columnas de USUARIOS (debe incluir NOMBRE y PASSWORD_HASH)
SELECT COLUMN_NAME, DATA_TYPE, DATA_LENGTH, NULLABLE
FROM ALL_TAB_COLUMNS
WHERE OWNER = 'TICKETS_APP' AND TABLE_NAME = 'USUARIOS'
ORDER BY COLUMN_ID;

-- Cuentas (mismos ID_USUARIO que antes; el hash se muestra recortado)
SELECT ID_USUARIO, NOMBRE, CORREO, ROL,
       SUBSTR(PASSWORD_HASH, 1, 25) || '...' AS PASSWORD_HASH
FROM USUARIOS
ORDER BY ID_USUARIO;

-- Tickets intactos (T-001 debe seguir aqui con su ID_USUARIO)
SELECT FOLIO, TITULO, ESTADO, ID_USUARIO FROM TICKETS ORDER BY FOLIO;

-- Historial intacto
SELECT COUNT(*) AS REGISTROS_HISTORIAL FROM HISTORIAL_ATENCION;
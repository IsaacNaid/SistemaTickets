-- =====================================================================
--  SISTEMA WEB DE TICKETS DE SOPORTE TECNICO - Base de datos (Oracle)
--  Autonomous AI Database "sistematickets" (Always Free, Transaction Processing)
--
--  Ejecutar en Oracle Cloud: Database actions > SQL, conectado como ADMIN.
--  Ejecutar con el boton "Run Script" (F5), no con "Run Statement".
-- =====================================================================


-- ---------------------------------------------------------------------
-- PARTE 1. Usuario propio de la aplicacion (el sistema NO usa ADMIN)
-- ---------------------------------------------------------------------
CREATE USER TICKETS_APP IDENTIFIED BY "CambiaEsta_Clave2026";

GRANT CREATE SESSION, CREATE TABLE, CREATE SEQUENCE, CREATE VIEW TO TICKETS_APP;

ALTER USER TICKETS_APP QUOTA UNLIMITED ON DATA;


-- ---------------------------------------------------------------------
-- PARTE 2. Tablas. Se crean dentro del esquema TICKETS_APP.
-- ---------------------------------------------------------------------
ALTER SESSION SET CURRENT_SCHEMA = TICKETS_APP;

-- Personas que entran al sistema (solicitantes y tecnicos)
-- PASSWORD_HASH guarda la contrasena cifrada (PBKDF2), NUNCA en texto plano.
-- ROL toma USUARIO por defecto: las cuentas de "Crear cuenta" no pueden ser TECNICO.
CREATE TABLE USUARIOS (
                          ID_USUARIO      NUMBER GENERATED ALWAYS AS IDENTITY,
                          NOMBRE          VARCHAR2(100)                 NOT NULL,
                          CORREO          VARCHAR2(120)                 NOT NULL,
                          PASSWORD_HASH   VARCHAR2(255)                 NOT NULL,
                          ROL             VARCHAR2(20) DEFAULT 'USUARIO' NOT NULL,
                          FECHA_REGISTRO  TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
                          CONSTRAINT PK_USUARIOS        PRIMARY KEY (ID_USUARIO),
                          CONSTRAINT UQ_USUARIOS_CORREO UNIQUE (CORREO),
                          CONSTRAINT CK_USUARIOS_ROL    CHECK (ROL IN ('USUARIO', 'TECNICO'))
);

-- Cada reporte (equivale a la clase Ticket.java)
CREATE TABLE TICKETS (
                         FOLIO           VARCHAR2(10)                  NOT NULL,
                         TITULO          VARCHAR2(80)                  NOT NULL,
                         DESCRIPCION     VARCHAR2(1000)                NOT NULL,
                         CATEGORIA       VARCHAR2(20)                  NOT NULL,
                         PRIORIDAD       VARCHAR2(10)                  NOT NULL,
                         ESTADO          VARCHAR2(15) DEFAULT 'PENDIENTE' NOT NULL,
                         ID_USUARIO      NUMBER                        NOT NULL,
                         FECHA_CREACION  TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
                         CONSTRAINT PK_TICKETS           PRIMARY KEY (FOLIO),
                         CONSTRAINT FK_TICKETS_USUARIO   FOREIGN KEY (ID_USUARIO) REFERENCES USUARIOS (ID_USUARIO),
                         CONSTRAINT CK_TICKETS_CATEGORIA CHECK (CATEGORIA IN ('Hardware', 'Software', 'Red', 'Acceso', 'Otros')),
                         CONSTRAINT CK_TICKETS_PRIORIDAD CHECK (PRIORIDAD IN ('Baja', 'Media', 'Alta')),
                         CONSTRAINT CK_TICKETS_ESTADO    CHECK (ESTADO IN ('PENDIENTE', 'EN_PROCESO', 'RESUELTO'))
);

-- Para reconstruir la cola FIFO: pendientes en orden de llegada
CREATE INDEX IX_TICKETS_ESTADO_FECHA ON TICKETS (ESTADO, FECHA_CREACION);
CREATE INDEX IX_TICKETS_USUARIO      ON TICKETS (ID_USUARIO);

-- Cada vez que un tecnico atiende o resuelve un ticket (respalda la pila LIFO)
CREATE TABLE HISTORIAL_ATENCION (
                                    ID_HISTORIAL    NUMBER GENERATED ALWAYS AS IDENTITY,
                                    FOLIO           VARCHAR2(10)                  NOT NULL,
                                    ID_TECNICO      NUMBER,
                                    ACCION          VARCHAR2(15)                  NOT NULL,
                                    FECHA           TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
                                    CONSTRAINT PK_HISTORIAL         PRIMARY KEY (ID_HISTORIAL),
                                    CONSTRAINT FK_HISTORIAL_TICKET  FOREIGN KEY (FOLIO)      REFERENCES TICKETS (FOLIO),
                                    CONSTRAINT FK_HISTORIAL_TECNICO FOREIGN KEY (ID_TECNICO) REFERENCES USUARIOS (ID_USUARIO),
                                    CONSTRAINT CK_HISTORIAL_ACCION  CHECK (ACCION IN ('ATENDIDO', 'RESUELTO'))
);

CREATE INDEX IX_HISTORIAL_FOLIO ON HISTORIAL_ATENCION (FOLIO);
CREATE INDEX IX_HISTORIAL_FECHA ON HISTORIAL_ATENCION (FECHA);


-- ---------------------------------------------------------------------
-- PARTE 3. Datos minimos para probar la conexion
-- ---------------------------------------------------------------------
-- Contrasenas de prueba: solo por mensaje privado. Aqui solo va su hash
-- (ver src/main/java/.../security/PasswordHash.java).
INSERT INTO USUARIOS (NOMBRE, CORREO, PASSWORD_HASH, ROL) VALUES (
                                                                     'Usuario de Prueba', 'usuario@utez.edu.mx',
                                                                     'pbkdf2_sha256$210000$gonXFrFar37LORl2ukH/wQ==$FqzPfF6Tc1UD/cej35NBqcrA2nVEF+890VqI1fFZnXU=',
                                                                     'USUARIO');
INSERT INTO USUARIOS (NOMBRE, CORREO, PASSWORD_HASH, ROL) VALUES (
                                                                     'Tecnico de Soporte', 'tecnico@utez.edu.mx',
                                                                     'pbkdf2_sha256$210000$uf8xvZ+YBHPvPVhsVJAkKg==$M+GenpS7N1uJcNxbLoQCj/yR5Vo5wuhdFxFqKjgZll0=',
                                                                     'TECNICO');
COMMIT;


-- ---------------------------------------------------------------------
-- PARTE 4. Verificacion (debe mostrar 3 tablas y 2 usuarios)
-- ---------------------------------------------------------------------
SELECT TABLE_NAME FROM ALL_TABLES WHERE OWNER = 'TICKETS_APP' ORDER BY TABLE_NAME;
SELECT ID_USUARIO, NOMBRE, CORREO, ROL FROM USUARIOS;


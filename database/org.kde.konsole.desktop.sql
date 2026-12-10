-- 1. CREAR BASE DE DATOS Y USUARIO ESPECÍFICO (NO ROOT)
DROP DATABASE IF EXISTS BD_TallerBD_2026;
CREATE DATABASE BD_TallerBD_2026;
USE BD_TallerBD_2026;

CREATE USER IF NOT EXISTS 'JOSUEMIRAMONTES'@'localhost' IDENTIFIED BY 'Mysql1234!';
GRANT ALL PRIVILEGES ON BD_TallerBD_2026.* TO 'JOSUEMIRAMONTES'@'localhost';
FLUSH PRIVILEGES;

-- 2. TABLAS NORMALIZADAS (3FN)
CREATE TABLE Carreras (
    id_carrera INT AUTO_INCREMENT PRIMARY KEY,
    clave VARCHAR(10) NOT NULL UNIQUE,
    nombre_carrera VARCHAR(100) NOT NULL
);

CREATE TABLE Alumnos (
    num_control VARCHAR(15) PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL,
    primer_ap VARCHAR(50) NOT NULL,
    segundo_ap VARCHAR(50) DEFAULT '-',
    fecha_nac DATE NOT NULL,
    semestre TINYINT NOT NULL CHECK (semestre BETWEEN 1 AND 12),
    id_carrera INT NOT NULL,
    FOREIGN KEY (id_carrera) REFERENCES Carreras(id_carrera)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

CREATE TABLE Usuarios (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    rol ENUM('ADMIN', 'OPERADOR') DEFAULT 'OPERADOR'
);

CREATE TABLE Bitacora_Alumnos (
    id_log INT AUTO_INCREMENT PRIMARY KEY,
    num_control VARCHAR(15) NOT NULL,
    accion VARCHAR(20) NOT NULL,
    fecha_hora DATETIME DEFAULT CURRENT_TIMESTAMP,
    detalle VARCHAR(255)
);

-- 3. DATOS INICIALES
INSERT INTO Carreras (clave, nombre_carrera) VALUES 
('ISC', 'Ingeniería en Sistemas Computacionales'),
('IM', 'Ingeniería Mecatrónica'),
('LA', 'Licenciatura en Administración');

INSERT INTO Usuarios (username, password_hash, rol) VALUES 
('admin', 'admin123', 'ADMIN'),
('salvatore', '12345', 'OPERADOR');

-- 4. VISTA CON JOIN (Requisito: Listado multitabla)
CREATE VIEW vw_alumnos_detalle AS
SELECT 
    a.num_control,
    a.nombre,
    a.primer_ap,
    a.segundo_ap,
    a.fecha_nac,
    a.semestre,
    c.clave AS clave_carrera,
    c.nombre_carrera
FROM Alumnos a
INNER JOIN Carreras c ON a.id_carrera = c.id_carrera;

-- 5. DOS FUNCIONES
DELIMITER //

CREATE FUNCTION fn_calcular_edad(p_fecha_nac DATE) 
RETURNS INT
DETERMINISTIC
BEGIN
    RETURN TIMESTAMPDIFF(YEAR, p_fecha_nac, CURDATE());
END //

CREATE FUNCTION fn_total_alumnos_carrera(p_id_carrera INT) 
RETURNS INT
READS SQL DATA
BEGIN
    DECLARE v_total INT;
    SELECT COUNT(*) INTO v_total FROM Alumnos WHERE id_carrera = p_id_carrera;
    RETURN v_total;
END //

-- 6. DOS PROCEDIMIENTOS ALMACENADOS (El primero incluye TRANSACCIÓN)
CREATE PROCEDURE sp_insertar_alumno(
    IN p_num_control VARCHAR(15),
    IN p_nombre VARCHAR(50),
    IN p_primer_ap VARCHAR(50),
    IN p_segundo_ap VARCHAR(50),
    IN p_fecha_nac DATE,
    IN p_semestre TINYINT,
    IN p_id_carrera INT
)
BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;
        INSERT INTO Alumnos (num_control, nombre, primer_ap, segundo_ap, fecha_nac, semestre, id_carrera)
        VALUES (p_num_control, p_nombre, p_primer_ap, p_segundo_ap, p_fecha_nac, p_semestre, p_id_carrera);
    COMMIT;
END //

CREATE PROCEDURE sp_actualizar_semestre(
    IN p_num_control VARCHAR(15),
    IN p_nuevo_semestre TINYINT
)
BEGIN
    UPDATE Alumnos 
    SET semestre = p_nuevo_semestre 
    WHERE num_control = p_num_control;
END //

-- 7. DOS TRIGGERS (Auditoría automática en Bitacora_Alumnos)
CREATE TRIGGER trg_after_insert_alumno
AFTER INSERT ON Alumnos
FOR EACH ROW
BEGIN
    INSERT INTO Bitacora_Alumnos (num_control, accion, detalle)
    VALUES (NEW.num_control, 'ALTA', CONCAT('Se registró a ', NEW.nombre, ' ', NEW.primer_ap));
END //

CREATE TRIGGER trg_after_delete_alumno
AFTER DELETE ON Alumnos
FOR EACH ROW
BEGIN
    INSERT INTO Bitacora_Alumnos (num_control, accion, detalle)
    VALUES (OLD.num_control, 'BAJA', CONCAT('Se eliminó a ', OLD.nombre, ' ', OLD.primer_ap));
END //

DELIMITER ;
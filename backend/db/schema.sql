-- Exam Rush: base de datos MariaDB
-- Ejecutar como root:   sudo mariadb < db/schema.sql      (o abrirlo y ejecutarlo en HeidiSQL)
-- Crea las bases de datos, el usuario y las tablas. Se puede volver a ejecutar sin perder datos.
--
--   examrush       -> la que usa el servidor
--   examrush_test  -> la que usan los tests (mvn test la vacía en cada prueba)

CREATE DATABASE IF NOT EXISTS examrush CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE DATABASE IF NOT EXISTS examrush_test CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE USER IF NOT EXISTS 'examrush'@'localhost' IDENTIFIED BY 'examrush';
GRANT ALL PRIVILEGES ON examrush.* TO 'examrush'@'localhost';
GRANT ALL PRIVILEGES ON examrush_test.* TO 'examrush'@'localhost';
FLUSH PRIVILEGES;

USE examrush;

-- El nombre de la tabla y de las columnas es el mismo que el de la clase y sus atributos,
-- porque el ORM (QueryHelper) genera el SQL a partir de la clase Java.
CREATE TABLE IF NOT EXISTS Jugador (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(30)  NOT NULL,
    email        VARCHAR(80)  NOT NULL UNIQUE,
    passwordHash VARCHAR(64)  NOT NULL,
    saldo        DOUBLE       NOT NULL DEFAULT 100
);

CREATE TABLE IF NOT EXISTS Objeto (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(50)  NOT NULL,
    descripcion VARCHAR(200),
    precio      DOUBLE       NOT NULL,
    existencias INT          NOT NULL,
    ventaja     VARCHAR(200)
);

CREATE TABLE IF NOT EXISTS Inventario (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    jugadorId    INT          NOT NULL,
    objetoId     INT          NOT NULL,
    nombreObjeto VARCHAR(50)  NOT NULL,
    cantidad     INT          NOT NULL,
    UNIQUE (jugadorId, objetoId),
    CONSTRAINT fk_inventario_jugador FOREIGN KEY (jugadorId) REFERENCES Jugador(id) ON DELETE CASCADE,
    CONSTRAINT fk_inventario_objeto FOREIGN KEY (objetoId) REFERENCES Objeto(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Partida (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    jugadorId        INT          NOT NULL,
    puntuacion       INT          NOT NULL,
    duracionSegundos INT          NOT NULL,
    notaExamen       DOUBLE       NOT NULL,
    fecha            VARCHAR(20)  NOT NULL,
    CONSTRAINT fk_partida_jugador FOREIGN KEY (jugadorId) REFERENCES Jugador(id) ON DELETE CASCADE
);

-- Niveles (iteración 3): cada partida es de un nivel/asignatura y da estrellas y monedas
ALTER TABLE Partida ADD COLUMN IF NOT EXISTS nivel     INT NOT NULL DEFAULT 1;
ALTER TABLE Partida ADD COLUMN IF NOT EXISTS estrellas INT NOT NULL DEFAULT 0;
ALTER TABLE Partida ADD COLUMN IF NOT EXISTS monedas   INT NOT NULL DEFAULT 0;

-- Mejor resultado de cada jugador en cada nivel (una fila por jugador y nivel)
CREATE TABLE IF NOT EXISTS Progreso (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    jugadorId  INT    NOT NULL,
    nivel      INT    NOT NULL,
    mejorNota  DOUBLE NOT NULL,
    estrellas  INT    NOT NULL,
    UNIQUE (jugadorId, nivel),
    CONSTRAINT fk_progreso_jugador FOREIGN KEY (jugadorId) REFERENCES Jugador(id) ON DELETE CASCADE
);

-- Mismas tablas en la base de datos de los tests
USE examrush_test;

-- El nombre de la tabla y de las columnas es el mismo que el de la clase y sus atributos,
-- porque el ORM (QueryHelper) genera el SQL a partir de la clase Java.
CREATE TABLE IF NOT EXISTS Jugador (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(30)  NOT NULL,
    email        VARCHAR(80)  NOT NULL UNIQUE,
    passwordHash VARCHAR(64)  NOT NULL,
    saldo        DOUBLE       NOT NULL DEFAULT 100
);

CREATE TABLE IF NOT EXISTS Objeto (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(50)  NOT NULL,
    descripcion VARCHAR(200),
    precio      DOUBLE       NOT NULL,
    existencias INT          NOT NULL,
    ventaja     VARCHAR(200)
);

CREATE TABLE IF NOT EXISTS Inventario (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    jugadorId    INT          NOT NULL,
    objetoId     INT          NOT NULL,
    nombreObjeto VARCHAR(50)  NOT NULL,
    cantidad     INT          NOT NULL,
    UNIQUE (jugadorId, objetoId),
    CONSTRAINT fk_inventario_jugador FOREIGN KEY (jugadorId) REFERENCES Jugador(id) ON DELETE CASCADE,
    CONSTRAINT fk_inventario_objeto FOREIGN KEY (objetoId) REFERENCES Objeto(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Partida (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    jugadorId        INT          NOT NULL,
    puntuacion       INT          NOT NULL,
    duracionSegundos INT          NOT NULL,
    notaExamen       DOUBLE       NOT NULL,
    fecha            VARCHAR(20)  NOT NULL,
    CONSTRAINT fk_partida_jugador FOREIGN KEY (jugadorId) REFERENCES Jugador(id) ON DELETE CASCADE
);

-- Niveles (iteración 3): cada partida es de un nivel/asignatura y da estrellas y monedas
ALTER TABLE Partida ADD COLUMN IF NOT EXISTS nivel     INT NOT NULL DEFAULT 1;
ALTER TABLE Partida ADD COLUMN IF NOT EXISTS estrellas INT NOT NULL DEFAULT 0;
ALTER TABLE Partida ADD COLUMN IF NOT EXISTS monedas   INT NOT NULL DEFAULT 0;

-- Mejor resultado de cada jugador en cada nivel (una fila por jugador y nivel)
CREATE TABLE IF NOT EXISTS Progreso (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    jugadorId  INT    NOT NULL,
    nivel      INT    NOT NULL,
    mejorNota  DOUBLE NOT NULL,
    estrellas  INT    NOT NULL,
    UNIQUE (jugadorId, nivel),
    CONSTRAINT fk_progreso_jugador FOREIGN KEY (jugadorId) REFERENCES Jugador(id) ON DELETE CASCADE
);

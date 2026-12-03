CREATE DATABASE IF NOT EXISTS gestor_canchas
	DEFAULT CHARACTER SET utf8mb4
	COLLATE utf8mb4_general_ci;

USE gestor_canchas;

DROP TABLE IF EXISTS reservas;
DROP TABLE IF EXISTS clientes;
DROP TABLE IF EXISTS canchas;

CREATE TABLE clientes (
	id INT NOT NULL AUTO_INCREMENT,
	nombre VARCHAR(60) NOT NULL,
	telefono VARCHAR(30) NOT NULL,
	email VARCHAR(80),
	PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE canchas (
	id INT NOT NULL AUTO_INCREMENT,
	nombre VARCHAR(40) NOT NULL,
	tipo VARCHAR(10) NOT NULL,
	precio_hora DOUBLE NOT NULL,
	techada TINYINT(1) NOT NULL DEFAULT 0,
	PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE reservas (
	id INT NOT NULL AUTO_INCREMENT,
	fecha DATE NOT NULL,
	hora_inicio INT NOT NULL,
	hora_fin INT NOT NULL,
	estado VARCHAR(15) NOT NULL DEFAULT 'CONFIRMADA',
	cliente_id INT NOT NULL,
	cancha_id INT NOT NULL,
	PRIMARY KEY (id),
	CONSTRAINT fk_reservas_cliente FOREIGN KEY (cliente_id) REFERENCES clientes (id),
	CONSTRAINT fk_reservas_cancha FOREIGN KEY (cancha_id) REFERENCES canchas (id)
) ENGINE=InnoDB;

INSERT INTO canchas (nombre, tipo, precio_hora, techada) VALUES
	('Cancha 1', 'FUTBOL5', 18000, 0),
	('Cancha 2', 'FUTBOL5', 20000, 1),
	('Padel A', 'PADEL', 12000, 0),
	('Padel B', 'PADEL', 14000, 1);

INSERT INTO clientes (nombre, telefono, email) VALUES
	('Martin Quiroga', '1155480132', 'martin.quiroga@mail.com'),
	('Lucia Bermudez', '1162390447', 'lbermudez@mail.com'),
	('Equipo Los Pibes', '1148871205', NULL);

INSERT INTO reservas (fecha, hora_inicio, hora_fin, estado, cliente_id, cancha_id) VALUES
	('2026-12-05', 20, 21, 'CONFIRMADA', 1, 1),
	('2026-12-05', 21, 22, 'CONFIRMADA', 3, 1),
	('2026-12-05', 10, 12, 'CONFIRMADA', 2, 4),
	('2026-12-06', 19, 20, 'CANCELADA', 1, 2);

USE banco_academico;

CREATE TABLE IF NOT EXISTS transacciones (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tipo ENUM('DEPOSITO','RETIRO','TRANSFERENCIA') NOT NULL,
    cuenta_origen_id INT NULL,
    cuenta_destino_id INT NULL,
    monto DECIMAL(15,2) NOT NULL,
    fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    descripcion VARCHAR(255),
    FOREIGN KEY (cuenta_origen_id) REFERENCES cuentas_bancarias(id),
    FOREIGN KEY (cuenta_destino_id) REFERENCES cuentas_bancarias(id),
    CONSTRAINT chk_monto_positivo CHECK (monto > 0)
) ENGINE=InnoDB;

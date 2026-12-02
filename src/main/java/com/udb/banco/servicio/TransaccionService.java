package com.udb.banco.servicio;

import com.udb.banco.conexion.ConexionBD;
import com.udb.banco.excepcion.BancoException;
import java.math.BigDecimal;
import java.sql.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TransaccionService {

    private static final Logger log =
        LogManager.getLogger(TransaccionService.class);

    public void depositar(int cuenta, BigDecimal monto)
            throws BancoException {
        ejecutar("DEPOSITO", null, cuenta, monto);
    }

    public void retirar(int cuenta, BigDecimal monto)
            throws BancoException {
        ejecutar("RETIRO", cuenta, null, monto);
    }

    public void transferir(int origen, int destino, BigDecimal monto)
            throws BancoException {
        ejecutar("TRANSFERENCIA", origen, destino, monto);
    }

    private void ejecutar(String tipo, Integer origen,
                          Integer destino, BigDecimal monto)
            throws BancoException {

        try {
            if (monto == null || monto.signum() <= 0)
                throw new BancoException("El monto debe ser positivo");

            if (monto.stripTrailingZeros().scale() > 2)
                throw new BancoException("Maximo dos decimales");

            if (monto.compareTo(new BigDecimal("9999999999999.99")) > 0)
                throw new BancoException("Monto fuera del limite permitido");

            if (origen != null && origen.equals(destino))
                throw new BancoException("Las cuentas deben ser diferentes");

            try (Connection con = ConexionBD.conectar()) {

                con.setAutoCommit(false);

                try {
                    // Bloquear cuentas en orden para reducir interbloqueos.
                    if (origen != null && destino != null) {
                        validarCuenta(con, Math.min(origen, destino));
                        validarCuenta(con, Math.max(origen, destino));
                    } else {
                        validarCuenta(con, origen != null ? origen : destino);
                    }

                    if (origen != null) {
                        String sql = """
                            UPDATE cuentas_bancarias
                            SET saldo = saldo - ?
                            WHERE id = ? AND saldo >= ?
                            """;

                        try (PreparedStatement ps = con.prepareStatement(sql)) {
                            ps.setBigDecimal(1, monto);
                            ps.setInt(2, origen);
                            ps.setBigDecimal(3, monto);

                            if (ps.executeUpdate() != 1)
                                throw new BancoException("Saldo insuficiente");
                        }
                    }

                    if (destino != null) {
                        String sql = """
                            UPDATE cuentas_bancarias
                            SET saldo = saldo + ?
                            WHERE id = ?
                            """;

                        try (PreparedStatement ps = con.prepareStatement(sql)) {
                            ps.setBigDecimal(1, monto);
                            ps.setInt(2, destino);

                            if (ps.executeUpdate() != 1)
                                throw new BancoException("Cuenta destino invalida");
                        }
                    }

                    registrar(con, tipo, origen, destino, monto);

                    con.commit();

                } catch (SQLException | BancoException e) {
                    try {
                        con.rollback();
                    } catch (SQLException rollbackError) {
                        e.addSuppressed(rollbackError);
                    }
                    throw e;
                }
            }

            log.info("Operacion exitosa: {} origen={} destino={} monto={}",
                     tipo, origen, destino, monto);

        } catch (SQLException e) {
            log.error("Error SQL durante {}", tipo, e);
            throw new BancoException("Error de base de datos", e);

        } catch (BancoException e) {
            log.warn("Operacion rechazada: {} - {}", tipo, e.getMessage());
            throw e;
        }
    }

    private void validarCuenta(Connection con, int id)
            throws SQLException, BancoException {

        String sql = """
            SELECT estado FROM cuentas_bancarias
            WHERE id = ? FOR UPDATE
            """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next())
                    throw new BancoException("Cuenta no encontrada: " + id);

                if (!"Activa".equals(rs.getString("estado")))
                    throw new BancoException("La cuenta no esta activa: " + id);
            }
        }
    }

    private void registrar(Connection con, String tipo,
                           Integer origen, Integer destino,
                           BigDecimal monto) throws SQLException {

        String sql = """
            INSERT INTO transacciones
            (tipo, cuenta_origen_id, cuenta_destino_id, monto, descripcion)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tipo);
            ps.setObject(2, origen, Types.INTEGER);
            ps.setObject(3, destino, Types.INTEGER);
            ps.setBigDecimal(4, monto);
            ps.setString(5, "Operacion bancaria: " + tipo);
            ps.executeUpdate();
        }
    }
}

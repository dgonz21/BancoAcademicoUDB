package com.udb.banco.vista;

import com.udb.banco.servicio.TransaccionService;
import com.udb.banco.conexion.ConexionBD;
import com.udb.banco.dao.CuentaDAO;
import com.udb.banco.modelo.CuentaBancaria;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;

public class PanelTransacciones extends JPanel {

    private final TransaccionService servicio = new TransaccionService();
    private final CuentaDAO cuentaDAO = new CuentaDAO();

    private final JComboBox<CuentaItem> origen = new JComboBox<>();
    private final JComboBox<CuentaItem> destino = new JComboBox<>();

    private final JTextField monto = new JTextField("0.00");

    private final JComboBox<String> operacion = new JComboBox<>(
        new String[]{"DEPOSITO", "RETIRO", "TRANSFERENCIA"}
    );

    private final JComboBox<String> filtro = new JComboBox<>(
        new String[]{"TODAS", "DEPOSITO", "RETIRO", "TRANSFERENCIA"}
    );

    private final JLabel resumen = new JLabel("Total: $0.00");

    private final DefaultTableModel modelo = new DefaultTableModel(
        new String[]{"ID", "Tipo", "Origen", "Destino", "Monto", "Fecha"}, 0
    ) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    public PanelTransacciones() {

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel formulario = new JPanel(new GridLayout(4, 2, 8, 8));

        formulario.setBorder(
            BorderFactory.createTitledBorder("Operaciones bancarias")
        );

        formulario.add(new JLabel("Tipo de operacion:"));
        formulario.add(operacion);

        formulario.add(new JLabel("Cuenta origen:"));
        formulario.add(origen);

        formulario.add(new JLabel("Cuenta destino:"));
        formulario.add(destino);

        formulario.add(new JLabel("Monto ($):"));
        formulario.add(monto);

        JButton ejecutar = new JButton("Ejecutar operacion");
        JButton actualizar = new JButton("Actualizar saldos");
        JButton consultar = new JButton("Consultar reporte");

        JPanel botones = new JPanel(new FlowLayout());

        botones.add(ejecutar);
        botones.add(actualizar);
        botones.add(new JLabel("Filtrar:"));
        botones.add(filtro);
        botones.add(consultar);

        JPanel superior = new JPanel(new BorderLayout());

        superior.add(formulario, BorderLayout.CENTER);
        superior.add(botones, BorderLayout.SOUTH);

        add(superior, BorderLayout.NORTH);

        JTable tabla = new JTable(modelo);
        tabla.setAutoCreateRowSorter(true);

        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(resumen, BorderLayout.SOUTH);

        operacion.addActionListener(e -> ajustarCampos());

        ejecutar.addActionListener(e -> ejecutarOperacion());

        actualizar.addActionListener(e -> refrescar());

        consultar.addActionListener(e -> {
            try {
                cargarHistorial();
            } catch (Exception ex) {
                mostrarError(ex);
            }
        });

        ajustarCampos();
        refrescar();
    }

    private void ajustarCampos() {

        String tipo = operacion.getSelectedItem().toString();

        origen.setEnabled(!tipo.equals("DEPOSITO"));
        destino.setEnabled(!tipo.equals("RETIRO"));
    }

    private int obtenerId(JComboBox<CuentaItem> combo) {

        CuentaItem item = (CuentaItem) combo.getSelectedItem();

        if (item == null)
            throw new IllegalArgumentException("Seleccione una cuenta");

        return item.id;
    }

    private void ejecutarOperacion() {

        try {

            BigDecimal cantidad = new BigDecimal(monto.getText().trim());

            String tipo = operacion.getSelectedItem().toString();

            switch (tipo) {

                case "DEPOSITO" ->
                    servicio.depositar(obtenerId(destino), cantidad);

                case "RETIRO" ->
                    servicio.retirar(obtenerId(origen), cantidad);

                case "TRANSFERENCIA" ->
                    servicio.transferir(
                        obtenerId(origen),
                        obtenerId(destino),
                        cantidad
                    );
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                this, "Ingrese un monto numerico valido",
                "Monto invalido", JOptionPane.ERROR_MESSAGE
            );
            return;

        } catch (Exception ex) {

            mostrarError(ex);
            return;
        }

        JOptionPane.showMessageDialog(
            this, "Operacion realizada correctamente"
        );

        monto.setText("0.00");

        refrescar();
    }

    private void cargarCuentas() throws SQLException {

        origen.removeAllItems();
        destino.removeAllItems();

        for (CuentaBancaria c : cuentaDAO.listar()) {

            String texto = c.getNumeroCuenta()
                + " | $" + c.getSaldo()
                + " | " + c.getEstado();

            origen.addItem(new CuentaItem(c.getId(), texto));
            destino.addItem(new CuentaItem(c.getId(), texto));
        }
    }

    private void cargarHistorial() throws SQLException {

        String tipo = filtro.getSelectedItem().toString();

        String sql = """
            SELECT t.id, t.tipo,
                   o.numero_cuenta AS origen,
                   d.numero_cuenta AS destino,
                   t.monto, t.fecha
            FROM transacciones t
            LEFT JOIN cuentas_bancarias o
                ON t.cuenta_origen_id = o.id
            LEFT JOIN cuentas_bancarias d
                ON t.cuenta_destino_id = d.id
            WHERE (? = 'TODAS' OR t.tipo = ?)
            ORDER BY t.id DESC
            """;

        modelo.setRowCount(0);

        BigDecimal total = BigDecimal.ZERO;

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, tipo);
            ps.setString(2, tipo);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    modelo.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("tipo"),
                        rs.getString("origen"),
                        rs.getString("destino"),
                        rs.getBigDecimal("monto"),
                        rs.getTimestamp("fecha")
                    });

                    total = total.add(rs.getBigDecimal("monto"));
                }
            }
        }

        resumen.setText(
            "Operaciones: " + modelo.getRowCount()
            + " | Monto total de movimientos: $" + total
        );
    }

    public void refrescar() {

        try {
            cargarCuentas();
            cargarHistorial();
        } catch (Exception ex) {
            mostrarError(ex);
        }
    }

    private void mostrarError(Exception ex) {

        JOptionPane.showMessageDialog(
            this, ex.getMessage(),
            "Error", JOptionPane.ERROR_MESSAGE
        );
    }

    private static class CuentaItem {

        final int id;
        final String texto;

        CuentaItem(int id, String texto) {
            this.id = id;
            this.texto = texto;
        }

        @Override
        public String toString() {
            return texto;
        }
    }
}

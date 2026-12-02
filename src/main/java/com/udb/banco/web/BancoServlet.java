package com.udb.banco.web;

import com.udb.banco.modelo.UsuarioBean;
import com.udb.banco.dao.CuentaDAO;
import com.udb.banco.servicio.TransaccionService;
import com.udb.banco.conexion.ConexionBD;
import com.udb.banco.excepcion.BancoException;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BancoServlet extends HttpServlet {

    private final CuentaDAO cuentas = new CuentaDAO();
    private final TransaccionService servicio = new TransaccionService();

    private static final Logger log =
        LogManager.getLogger(BancoServlet.class);

    private UsuarioBean usuario(HttpServletRequest req) {

        HttpSession sesion = req.getSession(false);

        return sesion == null ? null :
            (UsuarioBean) sesion.getAttribute("usuario");
    }

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws ServletException, IOException {

        UsuarioBean u = usuario(req);

        if (u == null) {
            resp.sendRedirect(req.getContextPath() + "/");
            return;
        }

        resp.setHeader("Cache-Control", "no-store");

        try {

            req.setAttribute("cuentas", cuentas.listar());

            List<String[]> movimientos = new ArrayList<>();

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
                ORDER BY t.id DESC
                """;

            try (Connection con = ConexionBD.conectar();
                 PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    movimientos.add(new String[]{
                        rs.getString("id"),
                        rs.getString("tipo"),
                        rs.getString("origen"),
                        rs.getString("destino"),
                        rs.getString("monto"),
                        rs.getString("fecha")
                    });
                }
            }

            req.setAttribute("movimientos", movimientos);

            HttpSession sesion = req.getSession();

            if (sesion.getAttribute("csrf") == null) {
                sesion.setAttribute("csrf",
                    UUID.randomUUID().toString());
            }

            req.setAttribute("mensaje",
                sesion.getAttribute("mensaje"));

            sesion.removeAttribute("mensaje");

            req.getRequestDispatcher(
                "/WEB-INF/views/banco.jsp"
            ).forward(req, resp);

        } catch (SQLException ex) {

            log.error("Error consultando datos bancarios", ex);

            resp.sendError(500,
                "Error consultando la base de datos");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
            throws IOException {

        UsuarioBean u = usuario(req);

        if (u == null) {
            resp.sendRedirect(req.getContextPath() + "/");
            return;
        }

        HttpSession sesion = req.getSession(false);

        Object token = sesion.getAttribute("csrf");

        if (token == null ||
            !token.equals(req.getParameter("csrf"))) {

            resp.sendError(403);
            return;
        }

        String tipo = req.getParameter("tipo");

        if ("SALIR".equals(tipo)) {

            sesion.invalidate();

            resp.sendRedirect(req.getContextPath() + "/");
            return;
        }

        if (!"ADMIN".equals(u.getRol())) {

            log.warn("Operacion no autorizada: {}", u.getUsuario());

            resp.sendError(403, "Acceso denegado");
            return;
        }

        try {

            BigDecimal monto =
                new BigDecimal(req.getParameter("monto"));

            switch (tipo) {

                case "DEPOSITO" ->
                    servicio.depositar(
                        Integer.parseInt(req.getParameter("destino")),
                        monto);

                case "RETIRO" ->
                    servicio.retirar(
                        Integer.parseInt(req.getParameter("origen")),
                        monto);

                case "TRANSFERENCIA" ->
                    servicio.transferir(
                        Integer.parseInt(req.getParameter("origen")),
                        Integer.parseInt(req.getParameter("destino")),
                        monto);

                default ->
                    throw new BancoException("Operacion invalida");
            }

            sesion.setAttribute("mensaje",
                "Operacion realizada correctamente");

        } catch (BancoException ex) {

            sesion.setAttribute("mensaje", ex.getMessage());

        } catch (RuntimeException ex) {

            log.warn("Datos de operacion invalidos");

            sesion.setAttribute("mensaje",
                "Ingrese datos validos");
        }

        resp.sendRedirect(req.getContextPath() + "/banco");
    }
}

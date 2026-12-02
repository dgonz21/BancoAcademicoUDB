package com.udb.banco.web;

import com.udb.banco.controlador.CuentaController;
import com.udb.banco.controlador.ClienteController;
import com.udb.banco.modelo.CuentaBancaria;
import com.udb.banco.modelo.UsuarioBean;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CuentaServlet extends HttpServlet {

    private final CuentaController cuentas = new CuentaController();
    private final ClienteController clientes = new ClienteController();

    private static final Logger log =
        LogManager.getLogger(CuentaServlet.class);

    private UsuarioBean usuario(HttpServletRequest req) {
        HttpSession sesion = req.getSession(false);
        return sesion == null ? null :
            (UsuarioBean) sesion.getAttribute("usuario");
    }

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws ServletException, IOException {

        if (usuario(req) == null) {
            resp.sendRedirect("/");
            return;
        }

        resp.setHeader("Cache-Control", "no-store");

        try {
            req.setAttribute("cuentas", cuentas.consultar());
            req.setAttribute("clientes", clientes.consultar());

            HttpSession sesion = req.getSession();

            if (sesion.getAttribute("csrf") == null) {
                sesion.setAttribute("csrf",
                    UUID.randomUUID().toString());
            }

            req.setAttribute("mensaje",
                sesion.getAttribute("mensaje"));

            sesion.removeAttribute("mensaje");

            req.getRequestDispatcher(
                "/WEB-INF/views/cuentas.jsp"
            ).forward(req, resp);

        } catch (SQLException ex) {
            log.error("Error consultando cuentas", ex);
            resp.sendError(500);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
            throws IOException {

        UsuarioBean u = usuario(req);

        if (u == null) {
            resp.sendRedirect("/");
            return;
        }

        HttpSession sesion = req.getSession(false);
        Object token = sesion.getAttribute("csrf");

        if (!"ADMIN".equals(u.getRol()) ||
            token == null ||
            !token.equals(req.getParameter("csrf"))) {
            resp.sendError(403);
            return;
        }

        try {

            String accion = req.getParameter("accion");

            if ("REGISTRAR".equals(accion)) {

                int clienteId = Integer.parseInt(
                    req.getParameter("cliente"));

                boolean activo = clientes.consultar().stream()
                    .anyMatch(c -> c.getId() == clienteId
                        && "Activo".equals(c.getEstado()));

                if (!activo)
                    throw new IllegalArgumentException(
                        "Seleccione un cliente activo");

                CuentaBancaria cuenta = new CuentaBancaria(
                    0,
                    req.getParameter("numero"),
                    clienteId,
                    req.getParameter("tipo"),
                    BigDecimal.ZERO,
                    "Activa"
                );

                cuentas.registrar(cuenta);

            } else if ("ACTUALIZAR".equals(accion)) {

                cuentas.actualizar(
                    Integer.parseInt(req.getParameter("id")),
                    req.getParameter("tipo"),
                    req.getParameter("estado")
                );

            } else if ("DESACTIVAR".equals(accion)) {

                cuentas.desactivar(
                    Integer.parseInt(req.getParameter("id"))
                );

            } else {
                throw new IllegalArgumentException(
                    "Accion invalida");
            }

            log.info("Gestion de cuentas: {}", accion);

            sesion.setAttribute("mensaje",
                "Operacion realizada correctamente");

        } catch (SQLException ex) {

            log.error("Error gestionando cuentas", ex);

            sesion.setAttribute("mensaje",
                "No se pudo guardar. Revise los datos.");

        } catch (IllegalArgumentException ex) {

            log.warn("Datos de cuenta invalidos");

            sesion.setAttribute("mensaje", ex.getMessage());
        }

        resp.sendRedirect("/cuentas");
    }
}

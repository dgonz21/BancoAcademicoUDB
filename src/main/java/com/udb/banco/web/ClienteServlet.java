package com.udb.banco.web;

import com.udb.banco.controlador.ClienteController;
import com.udb.banco.modelo.Cliente;
import com.udb.banco.modelo.UsuarioBean;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ClienteServlet extends HttpServlet {

    private final ClienteController controlador =
        new ClienteController();

    private static final Logger log =
        LogManager.getLogger(ClienteServlet.class);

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
            resp.sendRedirect(req.getContextPath() + "/");
            return;
        }

        resp.setHeader("Cache-Control", "no-store");

        try {
            req.setAttribute("clientes", controlador.consultar());

            HttpSession sesion = req.getSession();

            if (sesion.getAttribute("csrf") == null) {
                sesion.setAttribute("csrf",
                    UUID.randomUUID().toString());
            }

            req.setAttribute("mensaje",
                sesion.getAttribute("mensaje"));

            sesion.removeAttribute("mensaje");

            req.getRequestDispatcher(
                "/WEB-INF/views/clientes.jsp"
            ).forward(req, resp);

        } catch (SQLException ex) {
            log.error("Error consultando clientes", ex);
            resp.sendError(500);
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

        if (!"ADMIN".equals(u.getRol()) ||
            token == null ||
            !token.equals(req.getParameter("csrf"))) {
            resp.sendError(403);
            return;
        }

        req.setCharacterEncoding("UTF-8");

        try {

            String accion = req.getParameter("accion");

            if ("DESACTIVAR".equals(accion)) {

                controlador.desactivar(
                    Integer.parseInt(req.getParameter("id"))
                );

            } else {

                int id = "ACTUALIZAR".equals(accion)
                    ? Integer.parseInt(req.getParameter("id"))
                    : 0;

                Cliente cliente = new Cliente(
                    id,
                    req.getParameter("codigo"),
                    req.getParameter("dui"),
                    req.getParameter("nombre"),
                    req.getParameter("telefono"),
                    req.getParameter("correo"),
                    req.getParameter("direccion"),
                    req.getParameter("estado")
                );

                if ("REGISTRAR".equals(accion)) {
                    controlador.registrar(cliente);
                } else if ("ACTUALIZAR".equals(accion)) {
                    controlador.actualizar(cliente);
                } else {
                    throw new IllegalArgumentException(
                        "Accion invalida");
                }
            }

            log.info("Gestion de clientes: {}", accion);

            sesion.setAttribute("mensaje",
                "Operacion realizada correctamente");

        } catch (SQLException ex) {

            log.error("Error gestionando clientes", ex);

            sesion.setAttribute("mensaje",
                "No se pudo guardar. Revise los datos duplicados.");

        } catch (IllegalArgumentException ex) {

            log.warn("Datos de cliente invalidos");

            sesion.setAttribute("mensaje", ex.getMessage());
        }

        resp.sendRedirect(req.getContextPath() + "/clientes");
    }
}

package com.udb.banco.web;

import com.udb.banco.modelo.UsuarioBean;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LoginServlet extends HttpServlet {

    private static final Logger log =
        LogManager.getLogger(LoginServlet.class);

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
            throws ServletException, IOException {

        String usuario = req.getParameter("usuario");
        String clave = req.getParameter("clave");

        String rol = null;

        String adminClave = System.getenv("BANCO_ADMIN_PASSWORD");
        String consultaClave = System.getenv("BANCO_CONSULTA_PASSWORD");

        if ("admin".equals(usuario) && adminClave != null
                && adminClave.equals(clave)) {
            rol = "ADMIN";
        } else if ("consulta".equals(usuario) && consultaClave != null
                && consultaClave.equals(clave)) {
            rol = "CONSULTA";
        }

        if (rol == null) {
            log.warn("Intento de acceso rechazado");
            resp.sendRedirect(req.getContextPath() + "/?error=1");
            return;
        }

        HttpSession anterior = req.getSession(false);

        if (anterior != null) {
            anterior.invalidate();
        }

        HttpSession sesion = req.getSession(true);

        sesion.setAttribute("usuario",
            new UsuarioBean(usuario, rol));

        sesion.setMaxInactiveInterval(900);

        log.info("Inicio de sesion correcto: {}", usuario);

        resp.sendRedirect(req.getContextPath() + "/banco");
    }
}

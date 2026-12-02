package com.udb.banco.web;

import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.Context;
import java.io.File;

public class WebMain {

    public static void main(String[] args) throws Exception {

        Tomcat tomcat = new Tomcat();

        tomcat.setPort(8080);
        tomcat.setBaseDir("target/tomcat");

        tomcat.getConnector().setProperty("address", "127.0.0.1");

        Context contexto = tomcat.addWebapp(
            "",
            new File("src/main/webapp").getAbsolutePath()
        );

        contexto.setParentClassLoader(
            WebMain.class.getClassLoader()
        );

        Tomcat.addServlet(contexto, "login", new LoginServlet());
        contexto.addServletMappingDecoded("/login", "login");

        Tomcat.addServlet(contexto, "banco", new BancoServlet());
        contexto.addServletMappingDecoded("/banco", "banco");

        Tomcat.addServlet(contexto, "clientes", new ClienteServlet());
        contexto.addServletMappingDecoded("/clientes", "clientes");

        Tomcat.addServlet(contexto, "cuentas", new CuentaServlet());
        contexto.addServletMappingDecoded("/cuentas", "cuentas");

        tomcat.start();

        System.out.println("Banco Academico Web iniciado");
        System.out.println("http://localhost:8080");

        tomcat.getServer().await();
    }
}

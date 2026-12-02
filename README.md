# Banco Academico UDB

Proyecto de Programacion Orientada a Objetos - POO941
Universidad Don Bosco

## Descripcion

Sistema bancario academico con aplicaciones Desktop y Web,
conectadas a una misma base de datos MySQL.

## Tecnologias

- Java 21
- Maven
- Java Swing
- JDBC
- MySQL
- Apache Tomcat 10.1
- Jakarta Servlets
- JSP y HTML
- JavaBeans
- Log4j 2

## Fase I - Aplicacion Desktop

- Registro y consulta de clientes.
- Actualizacion y desactivacion de clientes.
- Gestion de cuentas bancarias.
- Encapsulamiento y validacion de atributos.
- Arquitectura por capas.

## Fase II - Operaciones bancarias

- Depositos.
- Retiros.
- Transferencias.
- Historial y reportes de movimientos.
- Validacion de saldo insuficiente.
- Manejo de excepciones personalizadas.
- Transacciones JDBC.
- Registro de eventos mediante Log4j.

## Fase III - Aplicacion Web

- Inicio de sesion.
- Gestion de sesiones.
- Roles ADMIN y CONSULTA.
- Gestion de clientes y cuentas.
- Operaciones bancarias desde el navegador.
- Reutilizacion de modelos, controladores, DAO y servicios.
- Proteccion CSRF.
- Validacion de permisos en el servidor.

## Arquitectura

- modelo: entidades y JavaBeans.
- dao: acceso a datos mediante JDBC.
- controlador: coordinacion de operaciones.
- vista: interfaces Desktop con Swing.
- servicio: logica de transacciones bancarias.
- excepcion: excepciones personalizadas.
- conexion: conexion con MySQL.
- web: Servlets y servidor Tomcat.
- webapp: paginas JSP.

## Instalacion

1. Instalar Java 21, Maven y MySQL.
2. Crear la base de datos utilizando los scripts de database.
3. Ejecutar primero banco_academico.sql.
4. Ejecutar despues fase2_transacciones.sql.
5. Configurar las variables de entorno correspondientes.

## Compilacion

    mvn clean compile

## Ejecutar Desktop

    mvn exec:java

## Configurar credenciales Web en PowerShell

    $env:BANCO_ADMIN_PASSWORD = "SuClaveAdmin"
    $env:BANCO_CONSULTA_PASSWORD = "SuClaveConsulta"

Usuarios: admin y consulta.

Si MySQL requiere contrasena:

    $env:BANCO_DB_PASSWORD = "SuClaveMySQL"

## Ejecutar Web

    mvn exec:java "-Dexec.mainClass=com.udb.banco.web.WebMain"

Abrir http://localhost:8080

## Permisos

| Funcion | ADMIN | CONSULTA |
|---|---|---|
| Consultar clientes | Si | Si |
| Consultar cuentas | Si | Si |
| Consultar movimientos | Si | Si |
| Modificar clientes | Si | No |
| Modificar cuentas | Si | No |
| Realizar transacciones | Si | No |

## Evidencias

La carpeta documentacion/evidencias contiene registros
de compilacion y operaciones bancarias.

## Alcance

Sistema desarrollado con fines academicos.
No destinado a operaciones financieras reales.

## Documentacion tecnica

- [Informe tecnico final](docs/Informe_Tecnico_Final.md)
- [Manual de usuario](docs/Manual_Usuario.md)
- [Diagrama de clases UML](docs/diagramas/diagrama_clases.mmd)
- [Modelo relacional](docs/diagramas/modelo_relacional.mmd)
- [Arquitectura del sistema](docs/diagramas/arquitectura_sistema.mmd)
- [Secuencia de transferencia](docs/diagramas/secuencia_transferencia.mmd)

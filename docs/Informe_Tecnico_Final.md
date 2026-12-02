# Informe Tecnico Final - Banco Academico UDB

Universidad Don Bosco
Asignatura: Programacion Orientada a Objetos (POO941)
Fecha: 1 de diciembre de 2026

## 1. Introduccion

Sistema bancario academico desarrollado en Java,
integrando aplicaciones Desktop y Web mediante una
base de datos MySQL compartida.

## 2. Objetivo general

Implementar un sistema bancario aplicando principios
de programacion orientada a objetos, persistencia,
transacciones y desarrollo de aplicaciones Web.

## 3. Fase I

Implementacion de clientes y cuentas bancarias mediante
Java Swing, controladores, modelos y clases DAO.

Se utiliza encapsulamiento mediante atributos privados,
constructores, getters y validaciones.

## 4. Fase II

Implementacion de depositos, retiros, transferencias,
historial de movimientos y reportes.

TransaccionService centraliza las operaciones bancarias.

Se utiliza BigDecimal para cantidades monetarias,
PreparedStatement para consultas parametrizadas,
commit para confirmar operaciones y rollback para
revertir cambios ante errores.

SELECT FOR UPDATE permite bloquear las cuentas durante
las operaciones. El bloqueo se realiza en orden de ID
para reducir el riesgo de interbloqueos.

BancoException representa errores propios del negocio.

Log4j registra operaciones exitosas, advertencias
y errores de base de datos.

## 5. Fase III

Aplicacion Web desarrollada mediante JSP, HTML,
Jakarta Servlets y Apache Tomcat integrado.

UsuarioBean representa los datos de usuario y rol.

LoginServlet gestiona la autenticacion.
BancoServlet gestiona las operaciones bancarias.
ClienteServlet gestiona los clientes.
CuentaServlet gestiona las cuentas.
WebMain inicia el servidor Tomcat.

Los modulos reutilizan modelos, controladores,
DAO y servicios de las fases anteriores.

## 6. Seguridad

- Autenticacion mediante credenciales configurables.
- Roles ADMIN y CONSULTA.
- Validacion de permisos en el servidor.
- Sesiones con tiempo de expiracion.
- Proteccion CSRF.
- Consultas SQL parametrizadas.
- Validacion de entradas.
- Escape de contenido dinamico en JSP.

## 7. Resultados verificados

- Compilacion Maven: BUILD SUCCESS.
- Depositos, retiros y transferencias exitosos.
- Rechazo de operaciones por saldo insuficiente.
- Inicio de sesion con ambos roles.
- Registro Web de clientes y cuentas.
- Generacion de registros mediante Log4j.

Las evidencias se encuentran en documentacion/evidencias.

## 8. Limitaciones

Sistema academico ejecutado localmente.
No destinado a operaciones financieras reales.

La autenticacion utiliza credenciales configuradas
mediante variables de entorno.

No se acredita una suite de pruebas unitarias automatizadas.
Las verificaciones funcionales realizadas fueron manuales.

## 9. Conclusion

El proyecto integra las tres fases mediante una
arquitectura por capas que favorece la reutilizacion,
el encapsulamiento y la separacion de responsabilidades.

<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.udb.banco.modelo.CuentaBancaria" %>

<%!
private String escapar(Object valor) {
    if (valor == null) return "-";
    return valor.toString()
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;");
}
%>

<jsp:useBean id="usuario"
    class="com.udb.banco.modelo.UsuarioBean"
    scope="session"/>

<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<title>Banco Academico UDB</title>

<style>
* { box-sizing: border-box; }
body {
    margin: 0;
    font-family: Arial, sans-serif;
    background: #eef2f7;
    color: #243447;
}
header {
    background: #16365c;
    color: white;
    padding: 20px 5%;
    display: flex;
    justify-content: space-between;
    align-items: center;
}
main { width: 92%; margin: 25px auto; }
section {
    background: white;
    padding: 22px;
    margin-bottom: 20px;
    border-radius: 10px;
    box-shadow: 0 3px 12px #0001;
}
table {
    border-collapse: collapse;
    width: 100%;
}
th, td {
    padding: 12px;
    border-bottom: 1px solid #ddd;
    text-align: left;
}
th { background: #16365c; color: white; }
input, select, button {
    padding: 10px;
    border: 1px solid #ccd5df;
    border-radius: 5px;
    margin: 5px;
}
button {
    background: #16365c;
    color: white;
    cursor: pointer;
}
.mensaje {
    padding: 15px;
    background: #e2e8f0;
    border-radius: 6px;
}
</style>
</head>
<body>

<header>
<div>
<h1>Banco Academico UDB</h1>
<p>Sistema bancario Web - Fase III</p>
</div>

<div>
Usuario: <jsp:getProperty name="usuario" property="usuario"/>
|
Rol: <jsp:getProperty name="usuario" property="rol"/>

<form method="post" action="banco">
<input type="hidden" name="tipo" value="SALIR">
<input type="hidden" name="csrf"
       value="<%= escapar(session.getAttribute("csrf")) %>">
<button>Cerrar sesion</button>
</form>
</div>
</header>

<main>
        <section>
        <a href="clientes">Gestion de clientes</a>
        &nbsp; | &nbsp;
        <a href="cuentas">Gestion de cuentas bancarias</a>
        </section>

<%
List<CuentaBancaria> cuentas =
    (List<CuentaBancaria>) request.getAttribute("cuentas");

List<String[]> movimientos =
    (List<String[]>) request.getAttribute("movimientos");
%>

<% if (request.getAttribute("mensaje") != null) { %>
<p class="mensaje">
<%= escapar(request.getAttribute("mensaje")) %>
</p>
<% } %>

<section>
<h2>Cuentas bancarias</h2>

<table>
<tr>
<th>Numero de cuenta</th>
<th>Tipo</th>
<th>Saldo</th>
<th>Estado</th>
</tr>

<% for (CuentaBancaria c : cuentas) { %>
<tr>
<td><%= escapar(c.getNumeroCuenta()) %></td>
<td><%= escapar(c.getTipoCuenta()) %></td>
<td>$<%= c.getSaldo() %></td>
<td><%= escapar(c.getEstado()) %></td>
</tr>
<% } %>
</table>
</section>

<% if ("ADMIN".equals(usuario.getRol())) { %>

<section>
<h2>Operaciones bancarias</h2>

<form method="post" action="banco">

<input type="hidden" name="csrf"
       value="<%= escapar(session.getAttribute("csrf")) %>">

<label>Operacion</label>

<select name="tipo" id="tipo" onchange="ajustar()">
<option>DEPOSITO</option>
<option>RETIRO</option>
<option>TRANSFERENCIA</option>
</select>

<label>Origen</label>
<select name="origen" id="origen">

<% for (CuentaBancaria c : cuentas) { %>
<option value="<%= c.getId() %>">
<%= escapar(c.getNumeroCuenta()) %>
| $<%= c.getSaldo() %>
</option>
<% } %>

</select>

<label>Destino</label>
<select name="destino" id="destino">

<% for (CuentaBancaria c : cuentas) { %>
<option value="<%= c.getId() %>">
<%= escapar(c.getNumeroCuenta()) %>
| $<%= c.getSaldo() %>
</option>
<% } %>

</select>

<input type="number" name="monto"
       min="0.01" step="0.01"
       placeholder="Monto" required>

<button>Ejecutar operacion</button>

</form>
</section>

<% } %>

<section>
<h2>Historial de transacciones</h2>

<p>Total de operaciones: <%= movimientos.size() %></p>

<table>
<tr>
<th>ID</th>
<th>Tipo</th>
<th>Origen</th>
<th>Destino</th>
<th>Monto</th>
<th>Fecha</th>
</tr>

<% for (String[] fila : movimientos) { %>
<tr>
<% for (String dato : fila) { %>
<td><%= escapar(dato) %></td>
<% } %>
</tr>
<% } %>

</table>
</section>

</main>

<script>
function ajustar() {
    const tipo = document.getElementById("tipo");
    if (!tipo) return;

    document.getElementById("origen").disabled =
        tipo.value === "DEPOSITO";

    document.getElementById("destino").disabled =
        tipo.value === "RETIRO";
}
ajustar();
</script>

</body>
</html>

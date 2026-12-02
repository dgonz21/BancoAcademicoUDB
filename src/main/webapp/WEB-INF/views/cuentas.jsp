<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.udb.banco.modelo.*" %>

<%!
private String esc(Object valor) {
    if (valor == null) return "";
    return valor.toString()
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;");
}
%>

<%
UsuarioBean u = (UsuarioBean) session.getAttribute("usuario");

boolean admin = "ADMIN".equals(u.getRol());

List<CuentaBancaria> cuentas =
    (List<CuentaBancaria>) request.getAttribute("cuentas");

List<Cliente> clientes =
    (List<Cliente>) request.getAttribute("clientes");
%>

<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<title>Gestion de cuentas</title>

<style>
body {
    margin: 0;
    font-family: Arial, sans-serif;
    background: #eef2f7;
    color: #243447;
}
header {
    background: #16365c;
    color: white;
    padding: 20px 4%;
}
header a { color: white; }
main { width: 94%; margin: 25px auto; }
section {
    background: white;
    padding: 22px;
    border-radius: 10px;
    margin-bottom: 20px;
    overflow: auto;
}
table {
    width: 100%;
    border-collapse: collapse;
}
th, td {
    padding: 12px;
    border-bottom: 1px solid #ddd;
    text-align: left;
}
th {
    background: #16365c;
    color: white;
}
input, select, button {
    padding: 10px;
    margin: 5px;
    border: 1px solid #ccd5df;
    border-radius: 5px;
}
button {
    background: #16365c;
    color: white;
    cursor: pointer;
}
</style>
</head>

<body>

<header>
<h1>Banco Academico UDB</h1>
<p>Gestion de cuentas | Rol: <%= esc(u.getRol()) %></p>
<a href="banco">Volver al panel bancario</a>
</header>

<main>

<% if (request.getAttribute("mensaje") != null) { %>
<section>
<%= esc(request.getAttribute("mensaje")) %>
</section>
<% } %>

<% if (admin) { %>

<section>
<h2>Registrar cuenta bancaria</h2>

<form method="post" action="cuentas">

<input type="hidden" name="csrf"
value="<%= esc(session.getAttribute("csrf")) %>">

<input name="numero" placeholder="Numero de cuenta"
maxlength="20" required>

<select name="cliente" required>

<% for (Cliente c : clientes) {
    if ("Activo".equals(c.getEstado())) { %>

<option value="<%= c.getId() %>">
<%= esc(c.getNombreCompleto()) %>
</option>

<% }} %>

</select>

<select name="tipo">
<option>Ahorro</option>
<option>Corriente</option>
</select>

<button name="accion" value="REGISTRAR">
Registrar cuenta
</button>

</form>

<p>Las cuentas nuevas comienzan con saldo de $0.00.</p>

</section>

<% } %>

<section>

<h2>Cuentas registradas</h2>

<table>

<tr>
<th>ID</th>
<th>Numero</th>
<th>Cliente</th>
<th>Tipo</th>
<th>Saldo</th>
<th>Estado</th>
<% if (admin) { %><th>Acciones</th><% } %>
</tr>

<% for (CuentaBancaria c : cuentas) { %>

<tr>

<td><%= c.getId() %></td>
<td><%= esc(c.getNumeroCuenta()) %></td>

<td>
<% for (Cliente cliente : clientes) {
    if (cliente.getId() == c.getClienteId()) { %>
<%= esc(cliente.getNombreCompleto()) %>
<% }} %>
</td>

<td><%= esc(c.getTipoCuenta()) %></td>
<td>$<%= c.getSaldo() %></td>
<td><%= esc(c.getEstado()) %></td>

<% if (admin) { %>

<td>

<form method="post" action="cuentas">

<input type="hidden" name="csrf"
value="<%= esc(session.getAttribute("csrf")) %>">

<input type="hidden" name="id"
value="<%= c.getId() %>">

<select name="tipo">

<% for (String tipo : new String[]{"Ahorro","Corriente"}) { %>

<option <%= tipo.equals(c.getTipoCuenta()) ? "selected" : "" %>>
<%= tipo %>
</option>

<% } %>

</select>

<select name="estado">

<% for (String estado : new String[]{
    "Activa","Inactiva","Bloqueada"}) { %>

<option <%= estado.equals(c.getEstado()) ? "selected" : "" %>>
<%= estado %>
</option>

<% } %>

</select>

<button name="accion" value="ACTUALIZAR">
Actualizar
</button>

<button name="accion" value="DESACTIVAR">
Desactivar
</button>

</form>

</td>

<% } %>

</tr>

<% } %>

</table>
</section>
</main>
</body>
</html>

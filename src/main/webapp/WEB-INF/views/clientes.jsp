<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.udb.banco.modelo.Cliente" %>
<%@ page import="com.udb.banco.modelo.UsuarioBean" %>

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
List<Cliente> clientes =
    (List<Cliente>) request.getAttribute("clientes");
boolean admin = "ADMIN".equals(u.getRol());
%>

<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<title>Gestion de clientes</title>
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
table { width: 100%; border-collapse: collapse; }
th, td {
    padding: 10px;
    border-bottom: 1px solid #ddd;
    text-align: left;
}
th { background: #16365c; color: white; }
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
<p>Gestion de clientes | Rol: <%= esc(u.getRol()) %></p>
<a href="banco">Volver al panel bancario</a>
</header>

<main>

<% if (request.getAttribute("mensaje") != null) { %>
<section><%= esc(request.getAttribute("mensaje")) %></section>
<% } %>

<% if (admin) { %>
<section>
<h2>Registrar o actualizar cliente</h2>

<form method="post" action="clientes" id="formulario">

<input type="hidden" name="csrf"
       value="<%= esc(session.getAttribute("csrf")) %>">

<input type="hidden" name="id" id="id" value="0">

<input name="codigo" id="codigo"
       placeholder="Codigo" maxlength="20" required>

<input name="dui" id="dui"
       placeholder="DUI" maxlength="10" required>

<input name="nombre" id="nombre"
       placeholder="Nombre completo" maxlength="120" required>

<input name="telefono" id="telefono"
       placeholder="Telefono" maxlength="20" required>

<input name="correo" id="correo" type="email"
       placeholder="Correo" maxlength="120" required>

<input name="direccion" id="direccion"
       placeholder="Direccion" maxlength="255" required>

<select name="estado" id="estado">
<option>Activo</option>
<option>Inactivo</option>
<option>Bloqueado</option>
</select>

<button name="accion" value="REGISTRAR">Registrar</button>
<button name="accion" value="ACTUALIZAR">Actualizar</button>
<button type="button" onclick="limpiar()">Limpiar</button>

</form>
</section>
<% } %>

<section>
<h2>Clientes registrados</h2>

<input id="buscar" placeholder="Buscar cliente"
       oninput="filtrar()">

<table id="tabla">
<thead>
<tr>
<th>ID</th>
<th>Codigo</th>
<th>DUI</th>
<th>Nombre</th>
<th>Telefono</th>
<th>Correo</th>
<th>Direccion</th>
<th>Estado</th>
<% if (admin) { %><th>Acciones</th><% } %>
</tr>
</thead>
<tbody>

<% for (Cliente c : clientes) { %>
<tr>
<td><%= c.getId() %></td>
<td><%= esc(c.getCodigoCliente()) %></td>
<td><%= esc(c.getDui()) %></td>
<td><%= esc(c.getNombreCompleto()) %></td>
<td><%= esc(c.getTelefono()) %></td>
<td><%= esc(c.getCorreo()) %></td>
<td><%= esc(c.getDireccion()) %></td>
<td><%= esc(c.getEstado()) %></td>

<% if (admin) { %>
<td>
<button type="button" onclick="editar(this)">Editar</button>

<form method="post" action="clientes"
      style="display:inline">

<input type="hidden" name="csrf"
       value="<%= esc(session.getAttribute("csrf")) %>">

<input type="hidden" name="id" value="<%= c.getId() %>">

<button name="accion" value="DESACTIVAR">
Desactivar
</button>

</form>
</td>
<% } %>
</tr>
<% } %>

</tbody>
</table>
</section>
</main>

<script>
function editar(boton) {
    const celdas = boton.closest("tr").cells;
    const campos = [
        "id", "codigo", "dui", "nombre",
        "telefono", "correo", "direccion", "estado"
    ];

    campos.forEach((campo, i) => {
        document.getElementById(campo).value =
            celdas[i].textContent.trim();
    });

    window.scrollTo(0, 0);
}

function limpiar() {
    document.getElementById("formulario").reset();
    document.getElementById("id").value = "0";
}

function filtrar() {
    const texto = document.getElementById("buscar")
        .value.toLowerCase();

    document.querySelectorAll("#tabla tbody tr")
        .forEach(fila => {
            fila.hidden =
                !fila.textContent.toLowerCase().includes(texto);
        });
}
</script>

</body>
</html>

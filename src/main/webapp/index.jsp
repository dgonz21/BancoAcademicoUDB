<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<title>Banco Academico UDB</title>
<style>
body {
    font-family: Arial, sans-serif;
    background: #eef2f7;
    display: grid;
    place-items: center;
    min-height: 100vh;
    margin: 0;
}
.login {
    background: white;
    padding: 35px;
    border-radius: 12px;
    width: 340px;
    box-shadow: 0 8px 30px #0002;
}
h1 { color: #16365c; font-size: 25px; }
input, button {
    box-sizing: border-box;
    width: 100%;
    padding: 12px;
    margin: 8px 0;
    border: 1px solid #ccd5df;
    border-radius: 5px;
}
button {
    background: #16365c;
    color: white;
    cursor: pointer;
}
.error { color: #b91c1c; }
</style>
</head>
<body>
<div class="login">
    <h1>Banco Academico UDB</h1>
    <p>Sistema bancario Web - Fase III</p>

    <% if (request.getParameter("error") != null) { %>
        <p class="error">Credenciales incorrectas</p>
    <% } %>

    <form action="login" method="post">
        <label>Usuario</label>
        <input name="usuario" required>
        <label>Contrasena</label>
        <input name="clave" type="password" required>
        <button type="submit">Iniciar sesion</button>
    </form>
</div>
</body>
</html>

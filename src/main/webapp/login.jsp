<%--
  Created by IntelliJ IDEA.
  User: Usuario
  Date: 10/11/2025
  Time: 08:18 a. m.
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>Inicio de Sesion</title>
</head>
<body>
<h1>Inicio de sesion</h1>
<div>
    <form action="login" method="post">
        <div>
            <label for="user">Ingrese el usuario:</label>
            <input type="text" id="user" name="user" required>
        </div>
        <br>
        <div>
            <label for="password">Ingrese el password:</label>
            <input type="password" id="password" name="password" required>
        </div>
        <br>
        <div>
            <input type="submit" value="Entrar">
        </div>
    </form>
</div>
</body>
</html>

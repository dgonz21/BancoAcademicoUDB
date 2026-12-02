# Manual de Usuario - Banco Academico UDB

## Aplicacion Desktop

Ejecutar:

    mvn clean compile
    mvn exec:java

## Aplicacion Web

Configurar las variables de entorno:

    $env:BANCO_ADMIN_PASSWORD = "SuClaveAdmin"
    $env:BANCO_CONSULTA_PASSWORD = "SuClaveConsulta"

Ejecutar:

    mvn exec:java "-Dexec.mainClass=com.udb.banco.web.WebMain"

Abrir http://localhost:8080

## Administrador

Usuario: admin

Funciones:

1. Registrar clientes.
2. Consultar y actualizar clientes.
3. Desactivar clientes.
4. Registrar cuentas para clientes activos.
5. Actualizar y desactivar cuentas.
6. Realizar depositos.
7. Realizar retiros.
8. Realizar transferencias.
9. Consultar movimientos y saldos.

## Usuario de consulta

Usuario: consulta

Puede consultar clientes, cuentas y movimientos.
No tiene permisos para modificar registros ni saldos.

## Transferencias

1. Seleccionar la operacion Transferencia.
2. Seleccionar la cuenta de origen.
3. Seleccionar una cuenta de destino diferente.
4. Introducir un monto positivo.
5. Confirmar la operacion.
6. Consultar el historial y los saldos actualizados.

## Restricciones

- Las cuentas deben estar activas.
- Los montos deben ser positivos.
- Se permiten hasta dos decimales.
- No se permiten retiros superiores al saldo disponible.
- No se permiten transferencias a la misma cuenta.

## Cerrar sesion

Utilizar la opcion de salida del panel bancario.

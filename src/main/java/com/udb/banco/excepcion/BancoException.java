package com.udb.banco.excepcion;

public class BancoException extends Exception {

    public BancoException(String mensaje) {
        super(mensaje);
    }

    public BancoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}

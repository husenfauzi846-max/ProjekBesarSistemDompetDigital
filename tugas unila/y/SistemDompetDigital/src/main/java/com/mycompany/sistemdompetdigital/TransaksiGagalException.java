package com.mycompany.sistemdompetdigital;

public class TransaksiGagalException extends Exception {
    public TransaksiGagalException(String pesan) {
        super(pesan);
    }
}
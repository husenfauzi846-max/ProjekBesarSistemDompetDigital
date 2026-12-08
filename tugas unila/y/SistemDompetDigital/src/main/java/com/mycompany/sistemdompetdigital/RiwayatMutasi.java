package com.mycompany.sistemdompetdigital;

import java.io.Serializable;

public class RiwayatMutasi implements Serializable {
    private static final long serialVersionUID = 1L;
    private String tanggal;
    private String jenisMutasi;
    private double nominal;

    public RiwayatMutasi(String tanggal, String jenisMutasi, double nominal) {
        this.tanggal = tanggal;
        this.jenisMutasi = jenisMutasi;
        this.nominal = nominal;
    }

    public String getTanggal() {
        return tanggal;
    }

    public String getJenisMutasi() {
        return jenisMutasi;
    }

    public double getNominal() {
        return nominal;
    }

    public String getInfoTeks() {
        return String.format("[%s] %-15s : Rp %.2f", 
                this.tanggal, 
                this.jenisMutasi, 
                this.nominal);
    }

    public void tampilkanMutasi() {
        System.out.printf("[%s] %-15s : Rp %.2f%n", 
                this.tanggal, 
                this.jenisMutasi, 
                this.nominal);
    }
}
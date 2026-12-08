package com.mycompany.sistemdompetdigital;

import java.io.Serializable;

public class MitraKerjasama implements Serializable {
    private static final long serialVersionUID = 1L;
    private String idMitra;
    private String namaMitra;
    private String kategori;

    public MitraKerjasama(String idMitra, String namaMitra, String kategori) {
        this.idMitra = idMitra;
        this.namaMitra = namaMitra;
        this.kategori = kategori;
    }

    public String getIdMitra() {
        return idMitra;
    }

    public String getNamaMitra() {
        return namaMitra;
    }

    public String getKategori() {
        return kategori;
    }

    public String getInfoTeks() {
        return String.format("ID Mitra: %-8s | Nama: %-15s | Kategori: %s", 
                this.idMitra, 
                this.namaMitra, 
                this.kategori);
    }

    public void tampilkanInfoMitra() {
        System.out.printf("ID Mitra: %-8s | Nama: %-15s | Kategori: %s%n", 
                this.idMitra, 
                this.namaMitra, 
                this.kategori);
    }
}
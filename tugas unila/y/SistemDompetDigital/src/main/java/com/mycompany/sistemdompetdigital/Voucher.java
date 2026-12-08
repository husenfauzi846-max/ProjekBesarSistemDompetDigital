package com.mycompany.sistemdompetdigital;

import java.io.Serializable;

public class Voucher implements Serializable {
    private static final long serialVersionUID = 1L;
    private String kodeVoucher;
    private double nilaiDiskon;
    private boolean statusAktif;

    public Voucher(String kodeVoucher, double nilaiDiskon) {
        this.kodeVoucher = kodeVoucher;
        this.nilaiDiskon = nilaiDiskon;
        this.statusAktif = true;
    }

    public String getKodeVoucher() {
        return kodeVoucher;
    }

    public double getNilaiDiskon() {
        return nilaiDiskon;
    }

    public boolean isStatusAktif() {
        return statusAktif;
    }

    public String getInfoTeks() {
        String status = statusAktif ? "Aktif" : "Sudah Digunakan";
        return String.format("Kode: %-12s | Diskon: Rp %.0f | Status: %s", 
                this.kodeVoucher, 
                this.nilaiDiskon, 
                status);
    }

    public void gunakanVoucher() {
        if (statusAktif) {
            statusAktif = false;
            System.out.println("Voucher " + kodeVoucher + " berhasil digunakan! Potongan: Rp " + (long)nilaiDiskon);
        } else {
            System.out.println("Voucher sudah pernah digunakan / kedaluwarsa.");
        }
    }

    public void tampilkanInfoVoucher() {
        String status = statusAktif ? "Aktif" : "Sudah Digunakan";
        System.out.printf("Kode: %-12s | Diskon: Rp %.0f | Status: %s%n", 
                this.kodeVoucher, 
                this.nilaiDiskon, 
                status);
    }
}
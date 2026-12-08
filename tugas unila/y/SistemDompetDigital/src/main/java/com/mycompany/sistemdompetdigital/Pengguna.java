package com.mycompany.sistemdompetdigital;

import java.io.Serializable;

public class Pengguna implements Serializable {
    private static final long serialVersionUID = 1L; // Versi serialisasi
    protected String noHp;
    protected String nama;
    protected double saldo;

    public Pengguna(String noHp, String nama, double saldo) throws TransaksiGagalException {
        // Validasi wajib tepat 12 digit
        if (noHp == null || noHp.length() != 12) {
            throw new TransaksiGagalException("Validasi Gagal: Nomor HP harus tepat 12 digit! (Panjang Anda: " + (noHp != null ? noHp.length() : 0) + " digit)");
        }
        this.noHp = noHp;
        this.nama = nama;
        this.saldo = saldo;
    }

    public void kurangiSaldo(double jumlah) throws TransaksiGagalException {
        if (jumlah > saldo) {
            throw new TransaksiGagalException("Transaksi Gagal: Saldo tidak mencukupi untuk melakukan pembayaran/transfer!");
        }
        saldo -= jumlah;
    }

    public void tambahSaldo(double jumlah) {
        saldo += jumlah;
    }

    public String getInfoTeks() {
        return "No HP: " + noHp + " | Nama: " + nama + " | Saldo: Rp " + saldo;
    }

    public void tampilkanInfo() {
        System.out.print("No HP: " + noHp + " | Nama: " + nama + " | Saldo: Rp " + saldo);
    }

    public void infoLayanan() {
        System.out.println("Layanan umum dompet digital.");
    }

    public void prosesTransaksi(double jumlah) throws TransaksiGagalException {
        kurangiSaldo(jumlah);
    }

    public String getNoHp() { return noHp; }
    public String getNama() { return nama; }
    public double getSaldo() { return saldo; }
    public void setSaldo(double saldo) { this.saldo = saldo; }
}
package com.mycompany.sistemdompetdigital;

public class Transfer extends Pengguna {
    private String nomorTujuan;
    private String namaPenerima;
    private String namaEWallet;

    public Transfer(String noHp, String nama, double saldo, String nomorTujuan, String namaPenerima, String namaEWallet) throws TransaksiGagalException {
        super(noHp, nama, saldo);
        if (nomorTujuan == null || nomorTujuan.length() != 12) {
            throw new TransaksiGagalException("Validasi Gagal: Nomor HP tujuan transfer harus tepat 12 digit!");
        }
        this.nomorTujuan = nomorTujuan;
        this.namaPenerima = namaPenerima;
        this.namaEWallet = namaEWallet;
    }

    public String getNomorTujuan() {
        return nomorTujuan;
    }

    public String getNamaPenerima() {
        return namaPenerima;
    }

    public String getNamaEWallet() {
        return namaEWallet;
    }

    @Override
    public String getInfoTeks() {
        return super.getInfoTeks() + " | Transfer ke: " + this.namaPenerima + " (" + this.nomorTujuan + " - " + this.namaEWallet + ") | Status: Sukses";
    }

    @Override
    public void tampilkanInfo() {
        super.tampilkanInfo();
        System.out.print(" | Transfer ke: " + this.namaPenerima + " (" + this.nomorTujuan + " - " + this.namaEWallet + ") | Status: Sukses");
    }

    @Override
    public void infoLayanan() {
        System.out.println("Layanan transfer saldo antar E-Wallet.");
    }

    @Override
    public void prosesTransaksi(double jumlah) throws TransaksiGagalException {
        kurangiSaldo(jumlah);
        System.out.println("Transfer ke " + this.namaPenerima + " (" + this.namaEWallet + " - " + this.nomorTujuan + ") berhasil.");
    }
}
package com.mycompany.sistemdompetdigital;

public class TopUp extends Pengguna {
    private String metodeBank;

    public TopUp(String noHp, String nama, double saldo, String metodeBank) throws TransaksiGagalException {
        super(noHp, nama, saldo);
        this.metodeBank = metodeBank;
    }

    public String getMetodeBank() {
        return metodeBank;
    }

    @Override
    public String getInfoTeks() {
        return super.getInfoTeks() + " | Top Up Bank: " + this.metodeBank + " | Status: Sukses";
    }

    @Override
    public void tampilkanInfo() {
        super.tampilkanInfo();
        System.out.print(" | Top Up Bank: " + this.metodeBank + " | Status: Sukses");
    }

    @Override
    public void infoLayanan() {
        System.out.println("Layanan Top Up saldo via transfer bank.");
    }

    @Override
    public void prosesTransaksi(double jumlah) {
        tambahSaldo(jumlah);
        System.out.println("Top Up berhasil! Saldo bertambah Rp " + jumlah);
    }
}
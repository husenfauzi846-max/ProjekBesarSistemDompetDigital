package com.mycompany.sistemdompetdigital;

public class AkunDompet extends Pengguna implements MendapatkanPoin {
    private String levelAkun;

    public AkunDompet(String noHp, String nama, double saldo, String levelAkun) throws TransaksiGagalException {
        super(noHp, nama, saldo);
        this.levelAkun = levelAkun;
    }

    public String getLevelAkun() {
        return levelAkun;
    }

    @Override
    public String getInfoTeks() {
        return super.getInfoTeks() + " | Level: " + this.levelAkun;
    }

    @Override
    public void tampilkanInfo() {
        super.tampilkanInfo();
        System.out.print(" | Level: " + this.levelAkun);
    }

    @Override
    public void infoLayanan() {
        System.out.println("Akun Dompet Digital aktif untuk transaksi harian.");
    }

    @Override
    public void prosesTransaksi(double jumlah) throws TransaksiGagalException {
        kurangiSaldo(jumlah);
        System.out.println("Transaksi Akun Dompet berhasil sebesar Rp " + jumlah);
    }

    @Override
    public void hitungPoin(double nominal) {
        int poin = (int) (nominal / 10000);
        System.out.println("Poin rewards didapatkan: " + poin + " poin.");
    }
}
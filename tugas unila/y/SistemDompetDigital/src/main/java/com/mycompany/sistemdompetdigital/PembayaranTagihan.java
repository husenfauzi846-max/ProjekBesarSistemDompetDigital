package com.mycompany.sistemdompetdigital;

public class PembayaranTagihan extends Pengguna implements DapatDicicil, MendapatkanPoin {
    private String jenisTagihan;
    private double totalTagihan;
    private String namaBank;

    public PembayaranTagihan(String noHp, String nama, double saldo, String jenisTagihan, double totalTagihan, String namaBank) throws TransaksiGagalException {
        super(noHp, nama, saldo);
        this.jenisTagihan = jenisTagihan;
        this.totalTagihan = totalTagihan;
        this.namaBank = namaBank;
    }

    public String getJenisTagihan() {
        return jenisTagihan;
    }

    public double getTotalTagihan() {
        return totalTagihan;
    }

    public String getNamaBank() {
        return namaBank;
    }

    @Override
    public String getInfoTeks() {
        return super.getInfoTeks() + " | Tagihan: " + this.jenisTagihan + " | Total: Rp " + this.totalTagihan + " | Bank: " + this.namaBank + " | Status: Sukses";
    }

    @Override
    public void tampilkanInfo() {
        super.tampilkanInfo();
        System.out.print(" | Tagihan: " + this.jenisTagihan + " | Total: Rp " + this.totalTagihan + " | Bank: " + this.namaBank + " | Status: Sukses");
    }

    @Override
    public void infoLayanan() {
        System.out.println("Layanan pembayaran tagihan bulanan.");
    }

    @Override
    public void prosesTransaksi(double jumlah) throws TransaksiGagalException {
        kurangiSaldo(jumlah);
        System.out.println("Bayar tagihan " + this.jenisTagihan + " sebesar Rp " + jumlah + " via Bank " + this.namaBank + " sukses.");
    }

    @Override
    public void hitungCicilan(int bulan) {
        System.out.println("Tagihan " + this.jenisTagihan + " dicicil selama " + bulan + " bulan.");
    }

    @Override
    public void hitungPoin(double nominal) {
        int poin = (int) (nominal / 20000);
        System.out.println("Poin cashback tagihan: " + poin + " poin.");
    }
}
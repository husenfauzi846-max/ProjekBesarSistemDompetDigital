package com.mycompany.sistemdompetdigital;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.InputMismatchException;
import java.util.Scanner;

public class SistemDompetDigital {

    // --- FITUR MODUL 11: FILE I/O TEKS (FileWriter & Scanner) ---
    public static void tulisLogTeks(String aktivitas) {
        try (FileWriter writer = new FileWriter("log_transaksi.txt", true)) {
            writer.write(aktivitas + "\n");
            System.out.println("[FILE I/O] Log aktivitas berhasil dicatat ke log_transaksi.txt");
        } catch (IOException e) {
            System.out.println("[ERROR] Gagal menulis file teks: " + e.getMessage());
        }
    }

    public static void bacaLogTeks() {
        System.out.println("\n--- ISI FILE LOG AKTIVITAS (.TXT) ---");
        File file = new File("log_transaksi.txt");
        if (!file.exists()) {
            System.out.println("Belum ada file log yang tersimpan.");
            return;
        }
        try (Scanner fileScanner = new Scanner(file)) {
            while (fileScanner.hasNextLine()) {
                System.out.println(fileScanner.nextLine());
            }
        } catch (FileNotFoundException e) {
            System.out.println("[ERROR] File log tidak ditemukan.");
        }
    }

    // --- FITUR MODUL 11: SERIALIZATION & DESERIALIZATION ---
    public static void simpanDataObjek(ArrayList<Pengguna> daftarAkun) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("data_wallet.ser"))) {
            oos.writeObject(daftarAkun);
            System.out.println("[SERIALIZATION] Data objek berhasil disimpan ke data_wallet.ser");
        } catch (IOException e) {
            System.out.println("[ERROR] Gagal menyimpan data objek: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public static ArrayList<Pengguna> muatDataObjek() {
        File file = new File("data_wallet.ser");
        if (!file.exists()) {
            return null;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            ArrayList<Pengguna> dataLoaded = (ArrayList<Pengguna>) ois.readObject();
            System.out.println("[DESERIALIZATION] Data objek berhasil dimuat dari data_wallet.ser");
            return dataLoaded;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("[ERROR] Gagal memuat data objek: " + e.getMessage());
            return null;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== SELAMAT DATANG DI APLIKASI E-WALLET ===");  
        AkunDompet PenggunaAktif = null;
        
        while (PenggunaAktif == null) {
            try {
                System.out.print("Masukkan Nama Anda: ");
                String namaPengguna = scanner.nextLine();
                System.out.print("Masukkan Nomor HP Anda: ");
                String hpPengguna = scanner.nextLine();

                PenggunaAktif = new AkunDompet(hpPengguna, namaPengguna, 100000.0, "Gold");
            } catch (TransaksiGagalException e) {
                System.out.println("[CUSTOM EXCEPTION] " + e.getMessage() + " Silakan coba lagi.\n");
            } catch (Exception e) {
                System.out.println("[ERROR] Terjadi kesalahan input.\n");
            }
        }

        // Deserialization Memuat daftar akun dari file biner jika ada, atau buat baru
        ArrayList<Pengguna> daftarAkun = muatDataObjek();
        if (daftarAkun == null) {
            daftarAkun = new ArrayList<>();
            try {
                daftarAkun.add(PenggunaAktif);
                daftarAkun.add(new AkunDompet("081398765432", "Mohamad Fadli", 700000.0, "Silver"));
                daftarAkun.add(new AkunDompet("081511223344", "Sindy Aulia", 25000.0, "Platinum"));
                daftarAkun.add(new AkunDompet("081899887766", "Buang Saputra", 5000.0, "Bronze"));
            } catch (TransaksiGagalException e) {
                System.out.println(e.getMessage());
            }
        }

        // ArrayList untuk menyimpan Riwayat Transaksi 
        ArrayList<Pengguna> riwayatTransaksi = new ArrayList<>();
        try {
            riwayatTransaksi.add(new TopUp(PenggunaAktif.getNoHp(), PenggunaAktif.getNama(), 50000.0, "GOPAY"));
            riwayatTransaksi.add(new Transfer(PenggunaAktif.getNoHp(), PenggunaAktif.getNama(), 100000.0, "081299998888", "Sindy Aulia", "OVO"));
            riwayatTransaksi.add(new PembayaranTagihan(PenggunaAktif.getNoHp(), PenggunaAktif.getNama(), 15000.0, "Listrik PLN", 7500.0, "DANA"));
        } catch (TransaksiGagalException e) {
            System.out.println(e.getMessage());
        }

        // HashMap untuk menyimpan data Key-Value (Kontak Favorit)
        HashMap<String, String> kontakFavorit = new HashMap<>();
        kontakFavorit.put("FAV01", "Ibu - 085396782253 (GOPAY)");
        kontakFavorit.put("FAV02", "Kakak - 081366732896 (DANA)");
        kontakFavorit.put("FAV03", "Teman - 081256782837 (OVO)");

        // 3 Class Baru ( Agregasi & Komposisi)
        ArrayList<MitraKerjasama> daftarMitra = new ArrayList<>();
        daftarMitra.add(new MitraKerjasama("MCH01", "Kopi Kenangan", "Kuliner"));
        daftarMitra.add(new MitraKerjasama("MCH02", "Alfamart", "Retail"));

        ArrayList<Voucher> daftarVoucher = new ArrayList<>();
        daftarVoucher.add(new Voucher("PROMO5RB", 5000.0));
        daftarVoucher.add(new Voucher("HEMAT10RB", 10000.0));

        ArrayList<RiwayatMutasi> daftarMutasi = new ArrayList<>();
        daftarMutasi.add(new RiwayatMutasi("2026-11-16", "Top Up Saldo", 50000.0));
        daftarMutasi.add(new RiwayatMutasi("2026-11-16", "Bayar Tagihan Listrik", 15000.0));

        int pilihan = 0;
        do {
            System.out.println("\n--- MENU UTAMA E-WALLET ---");
            System.out.println("1. Isi Saldo ");
            System.out.println("2. Transfer ");
            System.out.println("3. Bayar Tagihan");
            System.out.println("4. Daftar Akun ");
            System.out.println("5. Riwayat Transaksi ");
            System.out.println("6. Kelola Kontak Favorit ");
            System.out.println("7. Kelola Mitra & Voucher ");
            System.out.println("8. Lihat Log Aktivitas ");
            System.out.println("9. Simpan Data Objek  ");
            System.out.println("10. Keluar");
            System.out.print("Pilih menu (1-10): ");

            try {
                pilihan = scanner.nextInt();
                scanner.nextLine();

                switch (pilihan) {
                    case 1: // Isi Saldo
                        System.out.println("\n--- MENU ISI SALDO (TOP UP) ---");
                        System.out.print("Masukkan Nama E-Wallet Pengirim (cth: DANA, OVO, GOPAY): ");
                        String EWalletTopUp = scanner.nextLine();
                        System.out.print("Masukkan nominal isi saldo: Rp ");
                        double jmlTopUp = scanner.nextDouble();
                        scanner.nextLine();
                        
                        PenggunaAktif.tambahSaldo(jmlTopUp);
                        
                        // Catat ke riwayat transaksi & File I/O Teks
                        riwayatTransaksi.add(new TopUp(PenggunaAktif.getNoHp(), PenggunaAktif.getNama(), jmlTopUp, EWalletTopUp));
                        daftarMutasi.add(new RiwayatMutasi("2026-11-16", "Top Up Saldo", jmlTopUp));
                        tulisLogTeks("Top Up Saldo sebesar Rp " + jmlTopUp + " via " + EWalletTopUp);
                        
                        System.out.println("Top Up berhasil! Saldo sekarang: Rp " + PenggunaAktif.getSaldo());
                        break;

                    case 2: // Transfer
                        System.out.println("\n--- MENU TRANSFER SALDO ---");
                        System.out.print("Masukkan Nama Penerima: ");
                        String namaPenerima = scanner.nextLine();
                        System.out.print("Masukkan Nama E-Wallet Tujuan (cth: DANA, OVO, GOPAY): ");
                        String namaEWalletTransfer = scanner.nextLine();
                        System.out.print("Masukkan Nomor HP Tujuan: ");
                        String noTujuan = scanner.nextLine();
                        System.out.print("Masukkan nominal transfer: Rp ");
                        double jmlTransfer = scanner.nextDouble();
                        scanner.nextLine();

                        PenggunaAktif.kurangiSaldo(jmlTransfer);

                        // Catat ke riwayat transaksi & File I/O Teks 
                        riwayatTransaksi.add(new Transfer(PenggunaAktif.getNoHp(), PenggunaAktif.getNama(), jmlTransfer, noTujuan, namaPenerima, namaEWalletTransfer));
                        daftarMutasi.add(new RiwayatMutasi("2026-11-16", "Transfer Saldo", jmlTransfer));
                        tulisLogTeks("Transfer ke " + namaPenerima + " (" + noTujuan + ") sebesar Rp " + jmlTransfer);

                        System.out.println("Transfer ke " + namaPenerima + " (E-Wallet " + namaEWalletTransfer + ") sebesar Rp " + jmlTransfer + " berhasil!");
                        System.out.println("Sisa saldo Anda: Rp " + PenggunaAktif.getSaldo());
                        break;

                    case 3: // Bayar Tagihan
                        System.out.println("\n--- MENU PEMBAYARAN TAGIHAN ---");
                        System.out.print("Masukkan Nomor HP Anda: ");
                        String noHpTagihan = scanner.nextLine();
                        if (noHpTagihan.length() != 12) {
                            throw new TransaksiGagalException("Validasi Gagal: Nomor HP pada tagihan harus tepat 12 digit!");
                        }
                        System.out.print("Masukkan Nama / Jenis Tagihan (cth: Listrik PLN, BPJS, PDAM): ");
                        String jenisTagihan = scanner.nextLine();
                        System.out.print("Masukkan Total Nominal Tagihan: Rp ");
                        double totalTagihan = scanner.nextDouble();
                        scanner.nextLine();
                        System.out.print("Masukkan Metode Pembayaran (cth: DANA, OVO, GOPAY): ");
                        String namaEWalletTagihan = scanner.nextLine();

                        PenggunaAktif.kurangiSaldo(totalTagihan);

                        // Catat ke riwayat transaksi & File I/O Teks
                        riwayatTransaksi.add(new PembayaranTagihan(noHpTagihan, PenggunaAktif.getNama(), totalTagihan, jenisTagihan, totalTagihan, namaEWalletTagihan));
                        daftarMutasi.add(new RiwayatMutasi("2026-11-16", jenisTagihan, totalTagihan));
                        tulisLogTeks("Bayar Tagihan " + jenisTagihan + " sebesar Rp " + totalTagihan);

                        System.out.println("Pembayaran tagihan " + jenisTagihan + " sebesar Rp " + totalTagihan + " via Bank " + namaEWalletTagihan + " sukses!");
                        System.out.println("Sisa saldo Anda: Rp " + PenggunaAktif.getSaldo());
                        break;

                    case 4: // Tampilkan Daftar Akun
                        System.out.println("\n--- DAFTAR AKUN / PENGGUNA  ---");
                        System.out.println("Total Akun Terdaftar: " + daftarAkun.size());
                        if (daftarAkun.isEmpty()) {
                            System.out.println("Belum ada data akun.");
                        } else {
                            for (int i = 0; i < daftarAkun.size(); i++) {
                                System.out.print((i + 1) + ". ");
                                daftarAkun.get(i).tampilkanInfo();
                                System.out.println();
                            }
                        }
                        break;

                    case 5: // Tampilkan Riwayat Transaksi & Mutasi
                        System.out.println("\n--- RIWAYAT TRANSAKSI ANDA ---");
                        System.out.println("Total Riwayat Transaksi: " + riwayatTransaksi.size());
                        if (riwayatTransaksi.isEmpty()) {
                            System.out.println("Belum ada riwayat transaksi.");
                        } else {
                            for (int i = 0; i < riwayatTransaksi.size(); i++) {
                                System.out.print((i + 1) + ". ");
                                riwayatTransaksi.get(i).tampilkanInfo();
                                System.out.println();
                            }
                        }

                        System.out.println("\n--- DAFTAR MUTASI SALDO ---");
                        for (RiwayatMutasi rm : daftarMutasi) {
                            rm.tampilkanMutasi();
                        }
                        break;

                    case 6: // HashMap Kontak Favorit
                        System.out.println("\n--- KELOLA KONTAK FAVORIT ---");
                        System.out.println("1. Tambah Kontak ");
                        System.out.println("2. Cari Kontak ");
                        System.out.println("3. Tampilkan Semua Kontak ");
                        System.out.print("Pilih sub-menu: ");
                        int subPilihan = scanner.nextInt();
                        scanner.nextLine();

                        if (subPilihan == 1) {
                            System.out.print("Masukkan Kode Unik (Key, cth: FAV04): ");
                            String key = scanner.nextLine();
                            System.out.print("Masukkan Info Kontak & E-Wallet (Value): ");
                            String val = scanner.nextLine();
                            kontakFavorit.put(key, val);
                            System.out.println("Kontak favorit berhasil ditambahkan!");
                        } else if (subPilihan == 2) {
                            System.out.print("Masukkan Kode Unik yang dicari: ");
                            String searchKey = scanner.nextLine();
                            if (kontakFavorit.containsKey(searchKey)) {
                                System.out.println("Ditemukan! Info: " + kontakFavorit.get(searchKey));
                            } else {
                                System.out.println("Kode kontak tidak ditemukan di HashMap.");
                            }
                        } else if (subPilihan == 3) {
                            System.out.println("Daftar Seluruh Kontak Favorit:");
                            for (String k : kontakFavorit.keySet()) {
                                System.out.println("Key [" + k + "] -> " + kontakFavorit.get(k));
                            }
                        }
                        break;

                    case 7: // Menu Baru Mitra & Voucher
                        System.out.println("\n--- KELOLA MITRA & VOUCHER ---");
                        System.out.println("1. Tampilkan Daftar Mitra Kerjasama");
                        System.out.println("2. Tampilkan & Gunakan Voucher");
                        System.out.print("Pilih opsi: ");
                        int kOpt = scanner.nextInt();
                        scanner.nextLine();

                        if (kOpt == 1) {
                            System.out.println("\nDaftar Mitra Kerjasama:");
                            for (MitraKerjasama mk : daftarMitra) {
                                mk.tampilkanInfoMitra();
                            }
                        } else if (kOpt == 2) {
                            System.out.println("\nDaftar Voucher Tersedia:");
                            for (int i = 0; i < daftarVoucher.size(); i++) {
                                System.out.print((i + 1) + ". ");
                                daftarVoucher.get(i).tampilkanInfoVoucher();
                            }
                            System.out.print("Pilih nomor voucher yang ingin digunakan: ");
                            int vIdx = scanner.nextInt();
                            scanner.nextLine();

                            if (vIdx > 0 && vIdx <= daftarVoucher.size()) {
                                daftarVoucher.get(vIdx - 1).gunakanVoucher();
                            } else {
                                System.out.println("Pilihan voucher tidak valid.");
                            }
                        }
                        break;

                    case 8: // Baca Log File Teks
                        bacaLogTeks();
                        break;

                    case 9: // Simpan Objek Serialization
                        simpanDataObjek(daftarAkun);
                        break;

                    case 10: // Keluar
                        simpanDataObjek(daftarAkun); // Otomatis simpan data saat keluar
                        System.out.println("Terima kasih telah menggunakan Sistem Dompet Digital, " + PenggunaAktif.getNama() + "!");
                        break;

                    default:
                        System.out.println("Pilihan menu tidak valid!");
                }

            } catch (InputMismatchException e) {
                System.out.println("[EXCEPTION CAUGHT] Input Salah: Harap masukkan angka yang valid!");
                scanner.nextLine();
            } catch (TransaksiGagalException e) {
                System.out.println("[CUSTOM EXCEPTION] " + e.getMessage());
            } catch (Exception e) {
                System.out.println("[EXCEPTION] Terjadi kesalahan: " + e.getMessage());
            } finally {
                System.out.println("[FINALLY BLOCK] Siklus menu selesai diproses.\n");
            }

        } while (pilihan != 10);

        scanner.close();
    }
}
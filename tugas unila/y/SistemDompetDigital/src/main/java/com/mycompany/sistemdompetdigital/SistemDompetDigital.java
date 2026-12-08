package com.mycompany.sistemdompetdigital;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class SistemDompetDigital extends Application {

    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    private AkunDompet penggunaAktif;
    private ArrayList<Pengguna> daftarAkun;
    private ArrayList<Pengguna> riwayatTransaksi;
    private ArrayList<RiwayatMutasi> daftarMutasi;
    private HashMap<String, String> kontakFavorit;

    // Komponen Dashboard yang diperbarui dinamis
    private Label lblInfoAkun;
    private Label lblSaldo;
    private Label lblStatusBar;
    private TextArea taMutasi;
    private TextField tfCari;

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

    private void inisialisasiDataAwal() {
        daftarAkun = muatDataObjek();
        if (daftarAkun == null) {
            daftarAkun = new ArrayList<>();
            try {
                daftarAkun.add(new AkunDompet("081234567890", "Ahmad Husen Fauzi", 100000.0, "Gold"));
                daftarAkun.add(new AkunDompet("081398765432", "Mohamad Fadli", 700000.0, "Silver"));
                daftarAkun.add(new AkunDompet("081511223344", "Sindy Aulia", 25000.0, "Platinum"));
                daftarAkun.add(new AkunDompet("081899887766", "Buang Saputra", 5000.0, "Bronze"));
            } catch (TransaksiGagalException e) {
                System.out.println(e.getMessage());
            }
        }

        penggunaAktif = (AkunDompet) daftarAkun.get(0);

        riwayatTransaksi = new ArrayList<>();
        daftarMutasi = new ArrayList<>();
        try {
            riwayatTransaksi.add(new TopUp(penggunaAktif.getNoHp(), penggunaAktif.getNama(), 50000.0, "GOPAY"));
            riwayatTransaksi.add(new Transfer(penggunaAktif.getNoHp(), penggunaAktif.getNama(), 100000.0, "081299998888", "Sindy Aulia", "OVO"));
            riwayatTransaksi.add(new PembayaranTagihan(penggunaAktif.getNoHp(), penggunaAktif.getNama(), 15000.0, "Listrik PLN", 15000.0, "DANA"));
        } catch (TransaksiGagalException e) {
            System.out.println(e.getMessage());
        }

        // Minimal 3-5 objek mutasi awal untuk ditampilkan di GUI
        daftarMutasi.add(new RiwayatMutasi("2026-11-16", "Top Up Saldo (GOPAY)", 50000.0));
        daftarMutasi.add(new RiwayatMutasi("2026-11-16", "Transfer ke Sindy Aulia", 100000.0));
        daftarMutasi.add(new RiwayatMutasi("2026-11-16", "Bayar Tagihan Listrik PLN", 15000.0));
        daftarMutasi.add(new RiwayatMutasi("2026-11-17", "Top Up Saldo (DANA)", 75000.0));

        kontakFavorit = new HashMap<>();
        kontakFavorit.put("FAV01", "Ibu - 085396782253 (GOPAY)");
        kontakFavorit.put("FAV02", "Kakak - 081366732896 (DANA)");
        kontakFavorit.put("FAV03", "Teman - 081256782837 (OVO)");
    }

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        inisialisasiDataAwal();

        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        // Pengaturan Stage
        primaryStage.setTitle("Sistem Dompet Digital - Masuk Akun");
        primaryStage.setScene(sceneLogin);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.centerOnScreen();

        primaryStage.setOnCloseRequest(event -> simpanDataObjek(daftarAkun));
        primaryStage.show();
    }

    // SCENE 1: LOGIN / MASUK AKUN (VBox, GridPane, HBox)
    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(14);
        rootLogin.setPadding(new Insets(24));
        rootLogin.setAlignment(Pos.CENTER);

        Label lblJudul = new Label("SISTEM DOMPET DIGITAL");
        lblJudul.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        GridPane gridLogin = new GridPane();
        gridLogin.setHgap(10);
        gridLogin.setVgap(10);
        gridLogin.setAlignment(Pos.CENTER);

        TextField tfNama = new TextField(penggunaAktif.getNama());
        tfNama.setPromptText("Nama pengguna");

        PasswordField pfPin = new PasswordField();
        pfPin.setPromptText("PIN / Sandi (bebas / 1234)");

        gridLogin.add(new Label("Nama Pengguna:"), 0, 0);
        gridLogin.add(tfNama, 1, 0);
        gridLogin.add(new Label("PIN / Sandi:"), 0, 1);
        gridLogin.add(pfPin, 1, 1);

        Button btnMasuk = new Button("Masuk");
        Button btnReset = new Button("Reset");
        HBox boxTombol = new HBox(10, btnMasuk, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        Label lblPesanLogin = new Label("Tekan Enter di PIN atau ESC untuk reset.");

        Runnable aksiMasuk = () -> {
            String namaInput = tfNama.getText().trim();
            if (namaInput.isEmpty()) {
                lblPesanLogin.setText("Nama pengguna tidak boleh kosong!");
                return;
            }
            for (Pengguna p : daftarAkun) {
                if (p instanceof AkunDompet && p.getNama().equalsIgnoreCase(namaInput)) {
                    penggunaAktif = (AkunDompet) p;
                    break;
                }
            }
            perbaruiTampilanDashboard();
            lblStatusBar.setText("Masuk sebagai " + penggunaAktif.getNama());

            
            primaryStage.setTitle("Sistem Dompet Digital - Dashboard");
            primaryStage.setScene(sceneDashboard);
            primaryStage.setMinWidth(820);
            primaryStage.setMinHeight(540);
            primaryStage.centerOnScreen();
        };

        // ActionEvent
        btnMasuk.setOnAction(e -> aksiMasuk.run());
        pfPin.setOnAction(e -> aksiMasuk.run());
        btnReset.setOnAction(e -> {
            tfNama.clear();
            pfPin.clear();
            lblPesanLogin.setText("Form login direset.");
        });

        // MouseEvent (hover)
        btnMasuk.setOnMouseEntered(e -> lblPesanLogin.setText("Klik Masuk untuk membuka Dashboard."));
        btnMasuk.setOnMouseExited(e -> lblPesanLogin.setText("Tekan Enter di PIN atau ESC untuk reset."));

        // KeyEvent (ESC)
        rootLogin.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                tfNama.clear();
                pfPin.clear();
                lblPesanLogin.setText("Shortcut [ESC]: Form direset.");
            }
        });

        rootLogin.getChildren().addAll(lblJudul, gridLogin, boxTombol, lblPesanLogin);
        return new Scene(rootLogin, 420, 320);
    }

    // SCENE 2: DASHBOARD UTAMA (BorderPane, VBox, HBox, GridPane)
    private Scene buatSceneDashboard() {
        BorderPane rootDashboard = new BorderPane();

        // TOP: HBox
        Button btnLogout = new Button("Logout");
        HBox topBar = new HBox(15, new Label("DASHBOARD E-WALLET"), btnLogout);
        topBar.setPadding(new Insets(12));
        topBar.setAlignment(Pos.CENTER_LEFT);
        rootDashboard.setTop(topBar);

        // LEFT: VBox
        lblInfoAkun = new Label();
        lblSaldo = new Label();
        Button btnSimpan = new Button("Simpan Data (.ser)");
        VBox leftPanel = new VBox(10, new Label("INFO AKUN"), lblInfoAkun, lblSaldo, btnSimpan);
        leftPanel.setPadding(new Insets(14));
        leftPanel.setPrefWidth(220);
        rootDashboard.setLeft(leftPanel);

        // CENTER: VBox berisi GridPane form + HBox cari + TextArea mutasi
        ComboBox<String> cbJenis = new ComboBox<>();
        cbJenis.getItems().addAll("Top Up", "Transfer", "Bayar Tagihan");
        cbJenis.setValue("Top Up");

        TextField tfKeterangan = new TextField();
        tfKeterangan.setPromptText("Sumber E-Wallet / Tujuan / Tagihan");

        TextField tfNominal = new TextField();
        tfNominal.setPromptText("Nominal (contoh: 25000)");

        Button btnProses = new Button("Proses Transaksi");

        GridPane gridTransaksi = new GridPane();
        gridTransaksi.setHgap(10);
        gridTransaksi.setVgap(8);
        gridTransaksi.add(new Label("Jenis Transaksi:"), 0, 0);
        gridTransaksi.add(cbJenis, 1, 0);
        gridTransaksi.add(new Label("Keterangan/Tujuan:"), 0, 1);
        gridTransaksi.add(tfKeterangan, 1, 1);
        gridTransaksi.add(new Label("Nominal (Rp):"), 0, 2);
        gridTransaksi.add(tfNominal, 1, 2);
        gridTransaksi.add(btnProses, 1, 3);

        tfCari = new TextField();
        tfCari.setPromptText("Ketik kata kunci mutasi untuk live search...");
        HBox boxCari = new HBox(10, new Label("Cari Mutasi:"), tfCari);
        boxCari.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(tfCari, Priority.ALWAYS);

        taMutasi = new TextArea();
        taMutasi.setEditable(false);
        taMutasi.setPrefRowCount(10);
        VBox.setVgrow(taMutasi, Priority.ALWAYS);

        VBox centerPanel = new VBox(12, gridTransaksi, boxCari, taMutasi);
        centerPanel.setPadding(new Insets(14));
        rootDashboard.setCenter(centerPanel);

        // BOTTOM: HBox status bar
        lblStatusBar = new Label("Siap digunakan.");
        HBox bottomBar = new HBox(lblStatusBar);
        bottomBar.setPadding(new Insets(8, 14, 8, 14));
        rootDashboard.setBottom(bottomBar);

        // ActionEvent: Proses Transaksi
        btnProses.setOnAction(e -> {
            try {
                String jenis = cbJenis.getValue();
                String ket = tfKeterangan.getText().trim();
                if (ket.isEmpty()) {
                    ket = "Transaksi " + jenis;
                }
                double nominal = Double.parseDouble(tfNominal.getText().trim());

                if ("Top Up".equals(jenis)) {
                    penggunaAktif.tambahSaldo(nominal);
                    riwayatTransaksi.add(new TopUp(penggunaAktif.getNoHp(), penggunaAktif.getNama(), nominal, ket));
                    daftarMutasi.add(new RiwayatMutasi("2026-12-08", "Top Up (" + ket + ")", nominal));
                    tulisLogTeks("Top Up Rp " + nominal + " via " + ket);
                } else if ("Transfer".equals(jenis)) {
                    penggunaAktif.kurangiSaldo(nominal);
                    riwayatTransaksi.add(new Transfer(penggunaAktif.getNoHp(), penggunaAktif.getNama(), nominal, "081200000000", ket, "E-Wallet"));
                    daftarMutasi.add(new RiwayatMutasi("2026-12-08", "Transfer ke " + ket, nominal));
                    tulisLogTeks("Transfer Rp " + nominal + " ke " + ket);
                } else {
                    penggunaAktif.kurangiSaldo(nominal);
                    riwayatTransaksi.add(new PembayaranTagihan(penggunaAktif.getNoHp(), penggunaAktif.getNama(), nominal, ket, nominal, "E-Wallet"));
                    daftarMutasi.add(new RiwayatMutasi("2026-12-08", "Tagihan " + ket, nominal));
                    tulisLogTeks("Bayar Tagihan " + ket + " Rp " + nominal);
                }

                tfKeterangan.clear();
                tfNominal.clear();
                perbaruiTampilanDashboard();
                lblStatusBar.setText("Transaksi " + jenis + " berhasil diproses.");
            } catch (NumberFormatException ex) {
                lblStatusBar.setText("Error: Nominal harus berupa angka!");
            } catch (TransaksiGagalException ex) {
                lblStatusBar.setText("Gagal: " + ex.getMessage());
            }
        });

        btnSimpan.setOnAction(e -> {
            simpanDataObjek(daftarAkun);
            lblStatusBar.setText("Data akun disimpan ke data_wallet.ser");
        });

        // Logout -> kembali ke Scene 1
        btnLogout.setOnAction(e -> {
            simpanDataObjek(daftarAkun);
            primaryStage.setTitle("Sistem Dompet Digital - Masuk Akun");
            primaryStage.setScene(sceneLogin);
            primaryStage.setMinWidth(420);
            primaryStage.setMinHeight(320);
            primaryStage.centerOnScreen();
        });

        // KeyEvent: Live search mutasi
        tfCari.setOnKeyReleased(e -> {
            String key = tfCari.getText().trim().toLowerCase();
            StringBuilder sb = new StringBuilder();
            int no = 1;
            for (RiwayatMutasi rm : daftarMutasi) {
                String baris = no + ". [" + rm.getTanggal() + "] " + rm.getKeterangan() + " - Rp " + rm.getNominal();
                if (key.isEmpty() || baris.toLowerCase().contains(key)) {
                    sb.append(baris).append("\n");
                    no++;
                }
            }
            taMutasi.setText(sb.length() == 0 ? "Tidak ada mutasi yang cocok." : sb.toString());
        });

        // MouseEvent: hover & double-click
        btnProses.setOnMouseEntered(e -> lblStatusBar.setText("Klik untuk menjalankan transaksi pada akun aktif."));
        btnProses.setOnMouseExited(e -> lblStatusBar.setText("Siap digunakan."));
        taMutasi.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                tfCari.clear();
                perbaruiTampilanDashboard();
                lblStatusBar.setText("Double-click: Daftar mutasi diperbarui.");
            }
        });

        perbaruiTampilanDashboard();
        return new Scene(rootDashboard, 840, 560);
    }

    private void perbaruiTampilanDashboard() {
        lblInfoAkun.setText("Nama: " + penggunaAktif.getNama() + "\nHP: " + penggunaAktif.getNoHp());
        lblSaldo.setText("Saldo: Rp " + penggunaAktif.getSaldo());

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < daftarMutasi.size(); i++) {
            RiwayatMutasi rm = daftarMutasi.get(i);
            sb.append((i + 1))
              .append(". [").append(rm.getTanggal()).append("] ")
              .append(rm.getKeterangan()).append(" - Rp ").append(rm.getNominal())
              .append("\n");
        }
        taMutasi.setText(sb.toString());
    }

    public static void main(String[] args) {
        launch(args);
    }
}
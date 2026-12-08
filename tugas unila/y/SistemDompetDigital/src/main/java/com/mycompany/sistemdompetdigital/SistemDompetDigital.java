package com.mycompany.sistemdompetdigital;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class SistemDompetDigital extends Application {

    private Stage primaryStage;
    private Scene sceneLogin;

    private AkunDompet penggunaAktif;
    private ArrayList<Pengguna> daftarAkun;
    private ArrayList<Pengguna> riwayatTransaksi;
    private ArrayList<RiwayatMutasi> daftarMutasi;
    private HashMap<String, String> kontakFavorit;

    // --- FITUR FILE I/O TEKS (FileWriter & Scanner) ---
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

    // --- FITUR SERIALIZATION & DESERIALIZATION ---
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

        primaryStage.setTitle("Sistem Dompet Digital - Masuk Akun");
        primaryStage.setScene(sceneLogin);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.centerOnScreen();

        // WindowEvent: konfirmasi sebelum menutup aplikasi & event.consume() jika dibatalkan
        primaryStage.setOnCloseRequest(event -> {
            boolean keluar = DialogHelper.tampilkanKonfirmasi(
                    "Konfirmasi Keluar",
                    "Tutup Aplikasi Dompet Digital",
                    "Simpan data dan tutup aplikasi?"
            );
            if (!keluar) {
                event.consume();
                return;
            }
            simpanDataObjek(daftarAkun);
        });

        primaryStage.show();
    }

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
                DialogHelper.tampilkanAlert(
                        AlertType.WARNING,
                        "Validasi Login",
                        "Nama pengguna wajib diisi sebelum masuk."
                );
                return;
            }

            for (Pengguna p : daftarAkun) {
                if (p instanceof AkunDompet ad && p.getNama().equalsIgnoreCase(namaInput)) {
                    penggunaAktif = ad;
                    break;
                }
            }

            bukaDashboardFXML();
        };

        btnMasuk.setOnAction(e -> aksiMasuk.run());
        pfPin.setOnAction(e -> aksiMasuk.run());
        btnReset.setOnAction(e -> {
            tfNama.clear();
            pfPin.clear();
            lblPesanLogin.setText("Form login direset.");
        });

        btnMasuk.setOnMouseEntered(e -> lblPesanLogin.setText("Klik Masuk untuk membuka Dashboard FXML."));
        btnMasuk.setOnMouseExited(e -> lblPesanLogin.setText("Tekan Enter di PIN atau ESC untuk reset."));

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

    private void bukaDashboardFXML() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/mycompany/sistemdompetdigital/DashboardView.fxml")
            );
            Parent rootDashboard = loader.load();

            DashboardController controller = loader.getController();
            ArrayList<AkunDompet> listAkunDompet = new ArrayList<>();
            for (Pengguna p : daftarAkun) {
                if (p instanceof AkunDompet ad) {
                    listAkunDompet.add(ad);
                }
            }

            controller.initData(
                    penggunaAktif,
                    listAkunDompet,
                    daftarMutasi,
                    () -> simpanDataObjek(daftarAkun),
                    () -> {
                        primaryStage.setTitle("Sistem Dompet Digital - Masuk Akun");
                        primaryStage.setScene(sceneLogin);
                        primaryStage.setMinWidth(420);
                        primaryStage.setMinHeight(320);
                        primaryStage.centerOnScreen();
                    }
            );

            Scene sceneDashboard = new Scene(rootDashboard, 960, 650);
            primaryStage.setTitle("Sistem Dompet Digital - Dashboard FXML");
            primaryStage.setScene(sceneDashboard);
            primaryStage.setMinWidth(860);
            primaryStage.setMinHeight(580);
            primaryStage.centerOnScreen();
        } catch (Exception ex) {
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Gagal Memuat FXML",
                    "Terjadi kesalahan saat membuka DashboardView.fxml: " + ex.getMessage()
            );
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
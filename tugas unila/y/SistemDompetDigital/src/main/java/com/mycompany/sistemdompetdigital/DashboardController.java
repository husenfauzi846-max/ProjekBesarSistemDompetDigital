package com.mycompany.sistemdompetdigital;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

public class DashboardController {

    private AkunDompet penggunaAktif;
    private List<AkunDompet> daftarAkun;
    private List<RiwayatMutasi> daftarMutasi;
    private Runnable onSimpanCallback;
    private Runnable onLogoutCallback;

    // Menyimpan indeks asli agar ListView tetap akurat saat difilter Live Search
    private final List<Integer> indeksTampil = new ArrayList<>();

    // --- TOP & BOTTOM ---
    @FXML private Label lblJudulApp;
    @FXML private Label lblPenggunaAktif;
    @FXML private Label lblSaldo;
    @FXML private Label lblInfoAkun;
    @FXML private Label lblStatusBar;

    // --- FORM INPUT (5+ VARIASI KOMPONEN) ---
    @FXML private ToggleGroup tgModeTransaksi;
    @FXML private RadioButton rbMasuk;
    @FXML private RadioButton rbKeluar;
    @FXML private RadioButton rbTagihan;

    @FXML private ComboBox<String> cbMetode;
    @FXML private Label lblErrorMetode;

    @FXML private Label lblTujuan;
    @FXML private TextField tfTujuan;
    @FXML private Label lblErrorTujuan;

    @FXML private TextField tfNominal;
    @FXML private Label lblErrorNominal;

    @FXML private DatePicker dpTanggal;
    @FXML private Label lblErrorTanggal;

    @FXML private TextArea taCatatan;
    @FXML private CheckBox chkCatatLog;

    @FXML private Button btnProses;
    @FXML private Button btnReset;

    // --- MUTASI & LIVE SEARCH ---
    @FXML private TextField tfCariMutasi;
    @FXML private ListView<String> lvMutasi;

    @FXML
    public void initialize() {
        cbMetode.getItems().addAll("GOPAY", "OVO", "DANA", "Transfer Bank", "Listrik PLN");
        cbMetode.setValue("GOPAY");
        dpTanggal.setValue(LocalDate.now());
        perbaruiLabelMode();
    }

    public void initData(
            AkunDompet aktif,
            List<AkunDompet> akunList,
            List<RiwayatMutasi> mutasiList,
            Runnable onSimpan,
            Runnable onLogout
    ) {
        this.penggunaAktif = aktif;
        this.daftarAkun = akunList;
        this.daftarMutasi = mutasiList;
        this.onSimpanCallback = onSimpan;
        this.onLogoutCallback = onLogout;
        refreshTampilan();
    }

    // --- EVENT HANDLING DENGAN PARAMETER EVENT ---

    // 1. ActionEvent pada RadioButton mode transaksi
    @FXML
    private void handleUbahMode(ActionEvent event) {
        perbaruiLabelMode();
        if (event.getSource() instanceof RadioButton rb) {
            lblStatusBar.setText("Mode dipilih: " + rb.getText());
        }
    }

    // 2. ActionEvent dengan event.getSource() untuk 2 tombol berbeda
    @FXML
    private void handleAksiForm(ActionEvent event) {
        Object sumber = event.getSource();
        if (sumber == btnProses) {
            prosesTransaksi();
        } else if (sumber == btnReset) {
            resetForm();
            lblStatusBar.setText("Form transaksi direset.");
        }
    }

    // 3. KeyEvent dengan event.getCode() (ENTER untuk submit)
    @FXML
    private void handleKeyForm(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            event.consume();
            prosesTransaksi();
        }
    }

    // 4. KeyEvent untuk Live Search
    @FXML
    private void handleLiveSearch(KeyEvent event) {
        String keyword = tfCariMutasi.getText();
        muatListMutasi(keyword, "");
        lblStatusBar.setText("Live search: \"" + keyword + "\"");
    }

    // 5. MouseEvent dengan event.getClickCount() dan event.getButton()
    @FXML
    private void handleKlikMutasi(MouseEvent event) {
        int idx = lvMutasi.getSelectionModel().getSelectedIndex();
        if (idx < 0 || idx >= indeksTampil.size()) {
            return;
        }
        RiwayatMutasi item = daftarMutasi.get(indeksTampil.get(idx));

        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            DialogHelper.tampilkanAlert(
                    AlertType.INFORMATION,
                    "Detail Mutasi",
                    "Rincian Transaksi",
                    item.getInfoTeks()
            );
        } else if (event.getButton() == MouseButton.SECONDARY) {
            lblStatusBar.setText(String.format(
                    "Klik kanan pada '%s' di posisi (%.0f, %.0f)",
                    item.getInfoTeks(), event.getX(), event.getY()
            ));
        }
    }

    // --- DIALOG & ALERT (TERMASUK OPTIONAL) ---

    // ChoiceDialog<AkunDompet> menggunakan Optional
    @FXML
    private void handleGantiAkun(ActionEvent event) {
        if (daftarAkun == null || daftarAkun.isEmpty()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Akun Kosong", "Belum ada daftar akun tersedia.");
            return;
        }
        Optional<AkunDompet> pilihan = DialogHelper.tampilkanPilihan(
                "Ganti Akun Aktif",
                "Pilih Akun Dompet Digital",
                "Pilih akun yang ingin digunakan:",
                penggunaAktif,
                daftarAkun
        );
        pilihan.ifPresent(akunBaru -> {
            this.penggunaAktif = akunBaru;
            refreshTampilan();
            lblStatusBar.setText("Akun aktif diganti ke: " + akunBaru.getNama());
            DialogHelper.tampilkanAlert(
                    AlertType.INFORMATION,
                    "Akun Aktif",
                    "Sekarang aktif sebagai " + akunBaru.getNama()
            );
        });
    }

    // TextInputDialog menggunakan Optional<String>
    @FXML
    private void handleDialogFilter(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Filter Mutasi Cepat",
                "Pencarian Kata Kunci Mutasi",
                "Masukkan kata kunci mutasi:",
                tfCariMutasi.getText()
        );
        hasil.ifPresent(kata -> {
            tfCariMutasi.setText(kata);
            muatListMutasi(kata, "");
            lblStatusBar.setText("Filter dialog diterapkan: \"" + kata + "\"");
        });
    }

    // Alert CONFIRMATION menggunakan Optional<ButtonType> lewat DialogHelper
    @FXML
    private void handleHapusMutasi(ActionEvent event) {
        int idx = lvMutasi.getSelectionModel().getSelectedIndex();
        if (idx < 0 || idx >= indeksTampil.size()) {
            DialogHelper.tampilkanAlert(
                    AlertType.WARNING,
                    "Belum Dipilih",
                    "Pilih salah satu baris mutasi pada daftar terlebih dahulu."
            );
            return;
        }

        int idxAsli = indeksTampil.get(idx);
        RiwayatMutasi target = daftarMutasi.get(idxAsli);

        boolean yakin = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Hapus Mutasi",
                "Hapus Riwayat Mutasi",
                "Yakin ingin menghapus mutasi berikut?\n" + target.getInfoTeks()
        );
        if (yakin) {
            daftarMutasi.remove(idxAsli);
            refreshTampilan();
            lblStatusBar.setText("Mutasi berhasil dihapus.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Terhapus", "Riwayat mutasi telah dihapus.");
        }
    }

    @FXML
    private void handleSimpanData(ActionEvent event) {
        try {
            if (onSimpanCallback != null) {
                onSimpanCallback.run();
            }
            lblStatusBar.setText("Data berhasil disimpan.");
            DialogHelper.tampilkanAlert(
                    AlertType.INFORMATION,
                    "Simpan Berhasil",
                    "Data dompet digital telah disimpan."
            );
        } catch (Exception ex) {
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Gagal Menyimpan",
                    "Terjadi kesalahan saat menyimpan data: " + ex.getMessage()
            );
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean keluar = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout",
                "Keluar dari Dashboard",
                "Simpan data dan kembali ke halaman masuk?"
        );
        if (keluar) {
            if (onSimpanCallback != null) {
                onSimpanCallback.run();
            }
            if (onLogoutCallback != null) {
                onLogoutCallback.run();
            }
        }
    }

    // --- VALIDASI INPUT & ERROR HANDLING (TRY-CATCH) ---
    private void prosesTransaksi() {
        bersihkanError();
        boolean valid = true;

        String metode = cbMetode.getValue();
        String tujuan = tfTujuan.getText().trim();
        String nominalTeks = tfNominal.getText().trim();
        LocalDate tanggal = dpTanggal.getValue();
        String catatan = taCatatan.getText().trim();

        // Validasi 1: Kolom kosong (.trim().isEmpty()) & null check
        if (metode == null || metode.trim().isEmpty()) {
            lblErrorMetode.setText("Pilih metode/layanan.");
            valid = false;
        }
        if (tujuan.isEmpty()) {
            setError(tfTujuan, lblErrorTujuan, "Nomor tujuan/akun wajib diisi.");
            valid = false;
        } else if (!tujuan.matches("\\d{10,13}")) {
            // Validasi 2: Format Regex (10-13 digit angka)
            setError(tfTujuan, lblErrorTujuan, "Harus 10-13 digit angka (contoh: 081234567890).");
            valid = false;
        }

        if (tanggal == null) {
            dpTanggal.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal transaksi wajib dipilih.");
            valid = false;
        } else if (tanggal.isAfter(LocalDate.now())) {
            dpTanggal.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal tidak boleh melebihi hari ini.");
            valid = false;
        }

        if (nominalTeks.isEmpty()) {
            setError(tfNominal, lblErrorNominal, "Nominal wajib diisi.");
            valid = false;
        }

        if (!valid) {
            DialogHelper.tampilkanAlert(
                    AlertType.WARNING,
                    "Validasi Gagal",
                    "Periksa kembali isian form yang ditandai merah."
            );
            return;
        }

        // Error Handling dengan try-catch
        try {
            double nominal = Double.parseDouble(nominalTeks);

            // Validasi 3: Rentang nilai angka
            if (nominal < 1000 || nominal > 10_000_000) {
                throw new IllegalArgumentException("Nominal harus antara Rp 1.000 sampai Rp 10.000.000.");
            }

            String jenisLabel;
            if (rbMasuk.isSelected()) {
                jenisLabel = "Top Up";
                penggunaAktif.tambahSaldo(nominal);
            } else if (rbKeluar.isSelected()) {
                jenisLabel = "Transfer";
                penggunaAktif.kurangiSaldo(nominal);
            } else {
                jenisLabel = "Bayar Tagihan";
                penggunaAktif.kurangiSaldo(nominal);
            }

            String keterangan = jenisLabel + " (" + metode + " -> " + tujuan + ")"
                    + (catatan.isEmpty() ? "" : " - " + catatan);

            daftarMutasi.add(new RiwayatMutasi(tanggal.toString(), keterangan, nominal));

            if (chkCatatLog.isSelected()) {
                SistemDompetDigital.tulisLogTeks("[" + tanggal + "] " + penggunaAktif.getNama() + " | " + keterangan + " | Rp " + nominal);
            }

            resetForm();
            refreshTampilan();
            lblStatusBar.setText("Transaksi " + jenisLabel + " berhasil.");
            DialogHelper.tampilkanAlert(
                    AlertType.INFORMATION,
                    "Transaksi Berhasil",
                    jenisLabel + " sebesar Rp " + String.format("%,.0f", nominal) + " berhasil diproses."
            );
        } catch (NumberFormatException ex) {
            setError(tfNominal, lblErrorNominal, "Nominal harus berupa angka yang valid.");
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Kesalahan Format Angka",
                    "NumberFormatException: Nominal harus berupa angka."
            );
        } catch (IllegalArgumentException | TransaksiGagalException ex) {
            setError(tfNominal, lblErrorNominal, ex.getMessage());
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Transaksi Ditolak",
                    ex.getMessage()
            );
        } catch (Exception ex) {
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Kesalahan Sistem",
                    "Terjadi error tak terduga: " + ex.getMessage()
            );
        }
    }

    private void perbaruiLabelMode() {
        if (rbMasuk.isSelected()) {
            lblTujuan.setText("No. HP Akun / Sumber:");
        } else if (rbKeluar.isSelected()) {
            lblTujuan.setText("No. HP Tujuan:");
        } else {
            lblTujuan.setText("ID Pelanggan / Tagihan:");
        }
    }

    private void refreshTampilan() {
        if (penggunaAktif != null) {
            lblPenggunaAktif.setText("Akun: " + penggunaAktif.getNama());
            lblSaldo.setText("Saldo: Rp " + String.format("%,.0f", penggunaAktif.getSaldo()));
            lblInfoAkun.setText(penggunaAktif.getInfoTeks());
        }
        muatListMutasi(tfCariMutasi != null ? tfCariMutasi.getText() : "", "");
    }

    private void muatListMutasi(String filter, String unused) {
        lvMutasi.getItems().clear();
        indeksTampil.clear();
        if (daftarMutasi == null) {
            return;
        }
        String key = (filter == null) ? "" : filter.trim().toLowerCase();
        for (int i = 0; i < daftarMutasi.size(); i++) {
            RiwayatMutasi rm = daftarMutasi.get(i);
            String teks = (indeksTampil.size() + 1) + ". " + rm.getInfoTeks();
            if (key.isEmpty() || teks.toLowerCase().contains(key)) {
                lvMutasi.getItems().add(teks);
                indeksTampil.add(i);
            }
        }
    }

    private void resetForm() {
        bersihkanError();
        tfTujuan.clear();
        tfNominal.clear();
        taCatatan.clear();
        dpTanggal.setValue(LocalDate.now());
        rbMasuk.setSelected(true);
        perbaruiLabelMode();
    }

    private void bersihkanError() {
        tfTujuan.setStyle("");
        lblErrorTujuan.setText("");
        tfNominal.setStyle("");
        lblErrorNominal.setText("");
        dpTanggal.setStyle("");
        lblErrorTanggal.setText("");
        lblErrorMetode.setText("");
    }

    private void setError(TextField field, Label labelError, String pesan) {
        field.setStyle("-fx-border-color: #dc2626;");
        labelError.setText(pesan);
    }
}
package com.mycompany.sistemdompetdigital;

import java.util.List;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;

public class DialogHelper {

    // 1. Alert umum (INFORMATION, WARNING, ERROR)
    public static void tampilkanAlert(AlertType tipe, String judul, String header, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    public static void tampilkanAlert(AlertType tipe, String judul, String pesan) {
        tampilkanAlert(tipe, judul, null, pesan);
    }

    // 2. Alert CONFIRMATION dengan Optional<ButtonType>
    public static boolean tampilkanKonfirmasi(String judul, String header, String pesan) {
        Alert konfirmasi = new Alert(AlertType.CONFIRMATION);
        konfirmasi.setTitle(judul);
        konfirmasi.setHeaderText(header);
        konfirmasi.setContentText(pesan);

        Optional<ButtonType> hasil = konfirmasi.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

    // 3. TextInputDialog dengan Optional<String>
    public static Optional<String> tampilkanInputTeks(String judul, String header, String prompt, String nilaiDefault) {
        TextInputDialog dialog = new TextInputDialog(nilaiDefault);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(prompt);
        return dialog.showAndWait();
    }

    // 4. ChoiceDialog<T> dengan Optional<T>
    public static <T> Optional<T> tampilkanPilihan(String judul, String header, String prompt, T nilaiDefault, List<T> opsi) {
        ChoiceDialog<T> dialog = new ChoiceDialog<>(nilaiDefault, opsi);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(prompt);
        return dialog.showAndWait();
    }
}
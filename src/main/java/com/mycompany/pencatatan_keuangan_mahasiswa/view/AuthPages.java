package com.mycompany.pencatatan_keuangan_mahasiswa.view;

import com.mycompany.pencatatan_keuangan_mahasiswa.controller.AppSession;
import com.mycompany.pencatatan_keuangan_mahasiswa.model.KeuanganException;
import com.mycompany.pencatatan_keuangan_mahasiswa.model.Mahasiswa;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Halaman 1 (Login Mahasiswa) & Halaman 2 (Registrasi Mahasiswa).
 *
 * @author novik
 */
public class AuthPages {

    // =========================================================================
    // HALAMAN 1: LOGIN MAHASISWA
    // =========================================================================
    public static Node buatHalamanLogin(AppSession session, Consumer<AppSession.Page> navigator) {
        VBox wrapper = new VBox(16);
        wrapper.setAlignment(Pos.CENTER);
        wrapper.setPadding(new Insets(36));
        wrapper.getStyleClass().add("auth-background");

        VBox card = new VBox(16);
        card.setMaxWidth(450);
        card.setPadding(new Insets(32));
        card.setAlignment(Pos.CENTER);
        card.getStyleClass().add("auth-card");

        Label lblJudul = new Label("Pencatatan Keuangan Mahasiswa");
        lblJudul.getStyleClass().add("auth-title");

        Label lblSub = new Label("Masuk dengan akun mahasiswa Anda untuk mengelola keuangan");
        lblSub.getStyleClass().add("auth-subtitle");
        lblSub.setWrapText(true);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setMinWidth(100);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(c1, c2);

        TextField txtNpm = new TextField("2517051026");
        txtNpm.setPromptText("NPM / Username");

        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText("Password (default akun lama: 1234)");

        grid.add(new Label("NPM"), 0, 0);
        grid.add(txtNpm, 1, 0);
        grid.add(new Label("Password"), 0, 1);
        grid.add(txtPassword, 1, 1);

        Label lblFeedback = new Label("");
        lblFeedback.setWrapText(true);

        Button btnMasuk = new Button("MASUK");
        btnMasuk.setMaxWidth(Double.MAX_VALUE);
        btnMasuk.getStyleClass().add("btn-primary");

        HBox registerRow = new HBox(4);
        registerRow.setAlignment(Pos.CENTER);
        Label lblBelum = new Label("Belum punya akun?");
        lblBelum.getStyleClass().add("page-subtitle");
        Button btnKeDaftar = new Button("Daftar");
        btnKeDaftar.getStyleClass().add("btn-link");
        btnKeDaftar.setOnAction(e -> navigator.accept(AppSession.Page.REGISTRASI));
        registerRow.getChildren().addAll(lblBelum, btnKeDaftar);

        Label lblStatusSesi = new Label(session.isLoggedIn()
                ? "Status Sesi: Login sebagai " + session.getMahasiswaAktif().getNama()
                : "Status Sesi: " + session.getStatusPesan());
        lblStatusSesi.getStyleClass().add(session.isLoggedIn() ? "badge-success" : "badge-warning");

        Label lblHint = new Label("Akun bawaan: 2517051026, 23081010002, 23081010003 (PIN: 1234)");
        lblHint.getStyleClass().add("stat-label");
        lblHint.setWrapText(true);

        Runnable aksiLogin = () -> {
            try {
                session.login(txtNpm.getText(), txtPassword.getText());
                lblFeedback.setText("");
                navigator.accept(AppSession.Page.DASHBOARD);
            } catch (KeuanganException ex) {
                lblFeedback.getStyleClass().setAll("badge-danger");
                lblFeedback.setText(ex.getMessage());
                lblStatusSesi.getStyleClass().setAll("badge-danger");
                lblStatusSesi.setText("Status Sesi: Gagal Login");
            }
        };

        btnMasuk.setOnAction(e -> aksiLogin.run());
        txtNpm.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                aksiLogin.run();
            }
        });
        txtPassword.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                aksiLogin.run();
            }
        });

        card.getChildren().addAll(
                lblJudul,
                lblSub,
                new Separator(),
                grid,
                lblFeedback,
                btnMasuk,
                registerRow,
                lblStatusSesi,
                lblHint
        );

        wrapper.getChildren().add(card);
        return wrapper;
    }

    // =========================================================================
    // HALAMAN 2: REGISTRASI MAHASISWA
    // =========================================================================
    public static Node buatHalamanRegistrasi(AppSession session, Consumer<AppSession.Page> navigator) {
        VBox wrapper = new VBox(16);
        wrapper.setAlignment(Pos.CENTER);
        wrapper.setPadding(new Insets(28));
        wrapper.getStyleClass().add("auth-background");

        VBox card = new VBox(14);
        card.setMaxWidth(490);
        card.setPadding(new Insets(28));
        card.setAlignment(Pos.CENTER);
        card.getStyleClass().add("auth-card");

        Label lblJudul = new Label("Daftar Akun Mahasiswa Baru");
        lblJudul.getStyleClass().add("auth-title");

        Label lblSub = new Label("Akun baru otomatis tersimpan ke HashMap<String, Mahasiswa> & file .ser");
        lblSub.getStyleClass().add("auth-subtitle");
        lblSub.setWrapText(true);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(11);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setMinWidth(135);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(c1, c2);

        TextField txtNpm = new TextField();
        txtNpm.setPromptText("Contoh: 2517051099");

        TextField txtNama = new TextField();
        txtNama.setPromptText("Nama Lengkap");

        TextField txtJurusan = new TextField();
        txtJurusan.setPromptText("Contoh: Ilmu Komputer");

        PasswordField txtPass = new PasswordField();
        txtPass.setPromptText("Minimal 4 karakter");

        PasswordField txtKonf = new PasswordField();
        txtKonf.setPromptText("Ulangi Password");

        grid.add(new Label("NPM"), 0, 0);
        grid.add(txtNpm, 1, 0);
        grid.add(new Label("Nama Lengkap"), 0, 1);
        grid.add(txtNama, 1, 1);
        grid.add(new Label("Jurusan"), 0, 2);
        grid.add(txtJurusan, 1, 2);
        grid.add(new Label("Password"), 0, 3);
        grid.add(txtPass, 1, 3);
        grid.add(new Label("Konfirmasi Password"), 0, 4);
        grid.add(txtKonf, 1, 4);

        Label lblFeedback = new Label("");
        lblFeedback.setWrapText(true);

        Button btnDaftar = new Button("DAFTAR SEKARANG");
        btnDaftar.setMaxWidth(Double.MAX_VALUE);
        btnDaftar.getStyleClass().add("btn-primary");

        Button btnKembali = new Button("Kembali ke Login");
        btnKembali.getStyleClass().add("btn-link");
        btnKembali.setOnAction(e -> navigator.accept(AppSession.Page.LOGIN));

        btnDaftar.setOnAction(e -> {
            try {
                session.register(
                        txtNpm.getText(),
                        txtNama.getText(),
                        txtJurusan.getText(),
                        txtPass.getText(),
                        txtKonf.getText()
                );
                lblFeedback.getStyleClass().setAll("badge-success");
                lblFeedback.setText("Akun berhasil didaftarkan & disimpan! Silakan login.");
                txtNpm.clear();
                txtNama.clear();
                txtJurusan.clear();
                txtPass.clear();
                txtKonf.clear();
            } catch (KeuanganException ex) {
                lblFeedback.getStyleClass().setAll("badge-danger");
                lblFeedback.setText(ex.getMessage());
            }
        });

        card.getChildren().addAll(
                lblJudul,
                lblSub,
                new Separator(),
                grid,
                lblFeedback,
                btnDaftar,
                btnKembali
        );

        wrapper.getChildren().add(card);
        return wrapper;
    }
}

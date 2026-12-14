package com.mycompany.pencatatan_keuangan_mahasiswa.view;

import com.mycompany.pencatatan_keuangan_mahasiswa.controller.AppSession;
import com.mycompany.pencatatan_keuangan_mahasiswa.controller.Pencatatan_keuangan_mahasiswa;
import com.mycompany.pencatatan_keuangan_mahasiswa.model.CetakLaporan;
import com.mycompany.pencatatan_keuangan_mahasiswa.model.KeuanganException;
import com.mycompany.pencatatan_keuangan_mahasiswa.model.Mahasiswa;
import com.mycompany.pencatatan_keuangan_mahasiswa.model.Pemasukan;
import com.mycompany.pencatatan_keuangan_mahasiswa.model.Pengeluaran;
import com.mycompany.pencatatan_keuangan_mahasiswa.model.Transaksi;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Separator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Halaman 7 (Statistik & Analisis), Halaman 8 (Simulasi Association & Dompet),
 * Halaman 9 (Profil Mahasiswa), Halaman 10 (Direktori Mahasiswa),
 * Halaman 11 (Cetak & Pratinjau Laporan), dan Halaman 12 (Manajemen File & Log).
 *
 * @author novik
 */
public class FeaturePages {

    // =========================================================================
    // HALAMAN 7: STATISTIK & ANALISIS KEUANGAN
    // =========================================================================
    public static Node buatHalamanStatistik(AppSession session) {
        VBox root = new VBox(16);
        root.getStyleClass().add("page-container");

        ArrayList<Transaksi> daftar = session.getTransaksiUserAktif();
        double totalMasuk = session.getTotalPemasukanUser();
        double totalKeluar = session.getTotalPengeluaranUser();
        double totalMasukTercatat = session.getTotalPemasukanTercatatUser();
        double totalKeluarTercatat = session.getTotalPengeluaranTercatatUser();
        double surplus = totalMasuk - totalKeluar;

        Label lblTitle = new Label("Statistik & Analisis Keuangan");
        lblTitle.getStyleClass().add("page-title");
        Label lblSub = new Label("Visualisasi hanya transaksi diproses milik "
                + session.getMahasiswaAktif().getNama()
                + " | Tercatat: pemasukan Rp " + String.format("%,.0f", totalMasukTercatat)
                + ", pengeluaran Rp " + String.format("%,.0f", totalKeluarTercatat));
        lblSub.getStyleClass().add("page-subtitle");

        // Baris Grafik (BarChart & PieChart)
        HBox chartsRow = new HBox(14);
        VBox.setVgrow(chartsRow, Priority.ALWAYS);

        // BarChart: Pemasukan vs Pengeluaran
        VBox cardBar = new VBox(10);
        cardBar.getStyleClass().add("card");
        HBox.setHgrow(cardBar, Priority.ALWAYS);
        Label lblBarTitle = new Label("Tren Pemasukan vs Pengeluaran");
        lblBarTitle.getStyleClass().add("card-title");

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setAnimated(false);
        barChart.setPrefHeight(260);

        XYChart.Series<String, Number> sMasuk = new XYChart.Series<>();
        sMasuk.setName("Pemasukan");
        XYChart.Series<String, Number> sKeluar = new XYChart.Series<>();
        sKeluar.setName("Pengeluaran");

        Map<String, double[]> perTanggal = new HashMap<>();
        for (Transaksi t : daftar) {
            if (!t.isSudahDiproses()) {
                continue;
            }
            perTanggal.putIfAbsent(t.getTanggal(), new double[]{0, 0});
            if (t instanceof Pemasukan) {
                perTanggal.get(t.getTanggal())[0] += t.getNominal();
            } else {
                perTanggal.get(t.getTanggal())[1] += t.getNominal();
            }
        }
        perTanggal.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    sMasuk.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()[0]));
                    sKeluar.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()[1]));
                });

        barChart.getData().addAll(sMasuk, sKeluar);
        cardBar.getChildren().addAll(lblBarTitle, barChart);

        // PieChart: Komposisi Pengeluaran per Kategori
        VBox cardPie = new VBox(10);
        cardPie.getStyleClass().add("card");
        HBox.setHgrow(cardPie, Priority.ALWAYS);
        Label lblPieTitle = new Label("Komposisi Pengeluaran per Kategori");
        lblPieTitle.getStyleClass().add("card-title");

        PieChart pieChart = new PieChart();
        pieChart.setAnimated(false);
        pieChart.setPrefHeight(260);

        Map<String, Double> perKategori = new HashMap<>();
        for (Transaksi t : daftar) {
            if (t.isSudahDiproses() && t instanceof Pengeluaran) {
                String kat = ((Pengeluaran) t).getKategori();
                perKategori.put(kat, perKategori.getOrDefault(kat, 0.0) + t.getNominal());
            }
        }
        if (perKategori.isEmpty()) {
            pieChart.getData().add(new PieChart.Data("Belum Ada Pengeluaran", 1));
        } else {
            for (Map.Entry<String, Double> e : perKategori.entrySet()) {
                pieChart.getData().add(new PieChart.Data(
                        e.getKey() + " (Rp " + String.format("%,.0f", e.getValue()) + ")", e.getValue()));
            }
        }
        cardPie.getChildren().addAll(lblPieTitle, pieChart);
        chartsRow.getChildren().addAll(cardBar, cardPie);

        // Baris Bawah: Total Surplus & Rekomendasi
        HBox bottomRow = new HBox(14);
        VBox cardSurplus = new VBox(6);
        cardSurplus.getStyleClass().add("card");
        HBox.setHgrow(cardSurplus, Priority.ALWAYS);
        Label lSurTitle = new Label("Surplus Transaksi Diproses");
        lSurTitle.getStyleClass().add("stat-label");
        Label lSurVal = new Label((surplus >= 0 ? "+" : "-") + "Rp " + String.format("%,.0f", Math.abs(surplus)));
        lSurVal.getStyleClass().add(surplus >= 0 ? "stat-value-income" : "stat-value-expense");
        cardSurplus.getChildren().addAll(lSurTitle, lSurVal);

        VBox cardRekom = new VBox(6);
        cardRekom.getStyleClass().add("card");
        HBox.setHgrow(cardRekom, Priority.ALWAYS);
        Label lRekTitle = new Label("Rekomendasi & Status Kondisi Keuangan");
        lRekTitle.getStyleClass().add("stat-label");
        String pesanRekom = surplus > 0
                ? "Keuangan SEHAT: Pertahankan pengeluaran di bawah pemasukan dan alokasikan ke tabungan."
                : (surplus == 0
                        ? "Keuangan IMPAS: Tidak ada surplus tersisa. Kurangi pengeluaran non-prioritas."
                        : "Keuangan DEFISIT: Pengeluaran melebihi pemasukan! Evaluasi kategori terbesar.");
        Label lRekVal = new Label(pesanRekom);
        lRekVal.setWrapText(true);
        lRekVal.getStyleClass().add(surplus > 0 ? "badge-success" : (surplus == 0 ? "badge-warning" : "badge-danger"));
        cardRekom.getChildren().addAll(lRekTitle, lRekVal);

        bottomRow.getChildren().addAll(cardSurplus, cardRekom);
        root.getChildren().addAll(lblTitle, lblSub, chartsRow, bottomRow);
        return root;
    }

    // =========================================================================
    // HALAMAN 8: SIMULASI ASSOCIATION & DOMPET
    // =========================================================================
    public static Node buatHalamanAssociation(AppSession session, Runnable refreshShell) {
        VBox root = new VBox(16);
        root.getStyleClass().add("page-container");

        Mahasiswa user = session.getMahasiswaAktif();

        Label lblTitle = new Label("Simulasi Association & Dompet");
        lblTitle.getStyleClass().add("page-title");
        Label lblSub = new Label("Interaksi TransaksiAssociation hanya beroperasi pada mahasiswa login dan transaksi miliknya sendiri.");
        lblSub.getStyleClass().add("page-subtitle");

        VBox cardForm = new VBox(14);
        cardForm.getStyleClass().add("card");

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(12);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setMinWidth(160);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(c1, c2);

        Label lblMhsAktif = new Label(user.getNpm() + " - " + user.getNama() + " (" + user.getJurusan() + ")");
        lblMhsAktif.setStyle("-fx-font-weight: bold; -fx-text-fill: #1E3A8A;");

        ComboBox<String> cbTransaksi = new ComboBox<>();
        cbTransaksi.setMaxWidth(Double.MAX_VALUE);
        ArrayList<Transaksi> txMilik = session.getTransaksiUserAktif();
        Map<String, Transaksi> pilihanTransaksi = new HashMap<>();

        Label lblSaldoSaatIni = new Label("Rp " + String.format("%,.0f", user.getDompet().getSaldo()));
        lblSaldoSaatIni.getStyleClass().add("stat-value-primary");

        grid.add(new Label("Mahasiswa Login"), 0, 0);
        grid.add(lblMhsAktif, 1, 0);
        grid.add(new Label("Pilih Transaksi Anda"), 0, 1);
        grid.add(cbTransaksi, 1, 1);
        grid.add(new Label("Status Dompet Saat Ini"), 0, 2);
        grid.add(lblSaldoSaatIni, 1, 2);

        Label lblRingkasan = new Label("Belum ada transaksi yang dipilih.");
        lblRingkasan.setWrapText(true);
        lblRingkasan.getStyleClass().add("stat-label");
        grid.add(new Label("Ringkasan Transaksi"), 0, 3);
        grid.add(lblRingkasan, 1, 3);

        Label lblPetunjuk = new Label(
                "Pilih transaksi, lalu tekan \"JALANKAN ASOSIASI\". "
                        + "Association mengubah saldo dompet satu kali untuk transaksi tersebut.");
        lblPetunjuk.setWrapText(true);
        lblPetunjuk.getStyleClass().add("page-subtitle");
        grid.add(lblPetunjuk, 1, 4);

        Button btnJalankan = new Button("JALANKAN ASOSIASI (PROSES TRANSAKSI)");
        btnJalankan.getStyleClass().add("btn-primary");

        muatPilihanAssociation(
                session, cbTransaksi, pilihanTransaksi, lblRingkasan, lblPetunjuk, btnJalankan);

        cbTransaksi.setOnAction(e -> {
            Transaksi selected = pilihanTransaksi.get(cbTransaksi.getValue());
            if (selected != null) {
                session.setTransaksiTerpilih(selected);
                tampilkanRingkasanAssociation(
                        selected, lblRingkasan, lblPetunjuk, btnJalankan);
            }
        });

        TextArea areaLog = new TextArea();
        areaLog.setEditable(false);
        areaLog.setWrapText(true);
        areaLog.setPrefRowCount(8);
        areaLog.setPromptText("Hasil atau status penolakan TransaksiAssociation akan tampil di sini...");

        btnJalankan.setOnAction(e -> {
            Transaksi dipilih = pilihanTransaksi.get(cbTransaksi.getValue());
            if (dipilih == null) {
                areaLog.appendText("[PERINGATAN] Tidak ada transaksi untuk diproses.\n");
                return;
            }
            try {
                String hasil = session.jalankanAssociation(dipilih);
                lblSaldoSaatIni.setText("Rp " + String.format("%,.0f", user.getDompet().getSaldo()));
                areaLog.appendText(hasil + "\n----------------------------------------\n");
                muatPilihanAssociation(
                        session, cbTransaksi, pilihanTransaksi,
                        lblRingkasan, lblPetunjuk, btnJalankan);
                refreshShell.run();
            } catch (KeuanganException ex) {
                areaLog.appendText("[DITOLAK] " + ex.getMessage() + "\n");
            }
        });

        cardForm.getChildren().addAll(grid, btnJalankan);

        VBox cardLog = new VBox(8);
        cardLog.getStyleClass().add("card");
        VBox.setVgrow(cardLog, Priority.ALWAYS);
        Label lblLogTitle = new Label("Log Hasil Asosiasi");
        lblLogTitle.getStyleClass().add("card-title");
        VBox.setVgrow(areaLog, Priority.ALWAYS);
        cardLog.getChildren().addAll(lblLogTitle, areaLog);

        root.getChildren().addAll(lblTitle, lblSub, cardForm, cardLog);
        return root;
    }

    private static void muatPilihanAssociation(
            AppSession session,
            ComboBox<String> cbTransaksi,
            Map<String, Transaksi> pilihanTransaksi,
            Label lblRingkasan,
            Label lblPetunjuk,
            Button btnJalankan) {
        cbTransaksi.getItems().clear();
        pilihanTransaksi.clear();

        ArrayList<Transaksi> txMilik = session.getTransaksiUserAktif();
        for (Transaksi t : txMilik) {
            String item = "ID " + t.getId() + " - " + t.getKeterangan()
                    + " (Rp " + String.format("%,.0f", t.getNominal()) + ")"
                    + (t.isSudahDiproses() ? " [Sudah Diproses]" : " [Belum]");
            cbTransaksi.getItems().add(item);
            pilihanTransaksi.put(item, t);
        }

        Transaksi context = session.getTransaksiTerpilih();
        Integer contextId = session.getTransaksiTerpilihId();
        if (contextId != null) {
            context = null;
            for (Transaksi t : txMilik) {
                if (t.getId() == contextId) {
                    context = t;
                    break;
                }
            }
        }
        boolean contextSudahDiproses = context != null
                && context.milikMahasiswa(session.getMahasiswaAktif().getNpm())
                && context.isSudahDiproses();
        Transaksi target = null;
        if (context != null
                && context.milikMahasiswa(session.getMahasiswaAktif().getNpm())
                && !context.isSudahDiproses()) {
            target = context;
        } else {
            for (Transaksi t : txMilik) {
                if (!t.isSudahDiproses()) {
                    target = t;
                    break;
                }
            }
        }

        if (target == null && context != null
                && context.milikMahasiswa(session.getMahasiswaAktif().getNpm())) {
            target = context;
        }

        if (target != null) {
            String itemTarget = formatPilihanAssociation(target);
            cbTransaksi.getSelectionModel().select(itemTarget);
            cbTransaksi.setValue(itemTarget);
            session.setTransaksiTerpilih(target);
            tampilkanRingkasanAssociation(
                    target, lblRingkasan, lblPetunjuk, btnJalankan);
            if (contextSudahDiproses && target != context) {
                lblPetunjuk.setText(
                        "Transaksi sebelumnya sudah diproses association. "
                                + "Pilihan aman dipindahkan ke transaksi belum diproses.");
            }
        } else {
            cbTransaksi.getSelectionModel().clearSelection();
            lblRingkasan.setText("Tidak ada transaksi milik mahasiswa aktif.");
            lblPetunjuk.setText("Tambahkan transaksi terlebih dahulu melalui menu Tambah Transaksi.");
            btnJalankan.setDisable(true);
        }
    }

    private static void tampilkanRingkasanAssociation(
            Transaksi tx,
            Label lblRingkasan,
            Label lblPetunjuk,
            Button btnJalankan) {
        String tipe = tx instanceof Pemasukan ? "Pemasukan" : "Pengeluaran";
        String detail = tx instanceof Pemasukan
                ? ((Pemasukan) tx).getSumber()
                : ((Pengeluaran) tx).getKategori();
        lblRingkasan.setText(String.format(
                "TX-%d | %s | %s | Rp %,.0f | %s | %s",
                tx.getId(), tipe, tx.getTanggal(), tx.getNominal(),
                detail, tx.getKeterangan()));

        if (tx.isSudahDiproses()) {
            lblPetunjuk.setText(
                    "Transaksi ini sudah diproses association. "
                            + "Pilih transaksi lain yang belum diproses untuk mengubah saldo.");
            btnJalankan.setDisable(true);
        } else {
            lblPetunjuk.setText(
                    "Transaksi belum diproses. Tekan \"JALANKAN ASOSIASI\" "
                            + "untuk mengubah saldo dompet satu kali.");
            btnJalankan.setDisable(false);
        }
    }

    private static String formatPilihanAssociation(Transaksi tx) {
        return "ID " + tx.getId() + " - " + tx.getKeterangan()
                + " (Rp " + String.format("%,.0f", tx.getNominal()) + ")"
                + (tx.isSudahDiproses() ? " [Sudah Diproses]" : " [Belum]");
    }

    // =========================================================================
    // HALAMAN 9: PROFIL MAHASISWA AKTIF
    // =========================================================================
    public static Node buatHalamanProfil(AppSession session, Consumer<AppSession.Page> navigator) {
        VBox root = new VBox(16);
        root.getStyleClass().add("page-container");

        Mahasiswa user = session.getMahasiswaAktif();

        Label lblTitle = new Label("Profil Mahasiswa Aktif");
        lblTitle.getStyleClass().add("page-title");

        VBox cardInfo = new VBox(12);
        cardInfo.getStyleClass().add("card");
        cardInfo.setMaxWidth(600);

        GridPane gridInfo = new GridPane();
        gridInfo.setHgap(16);
        gridInfo.setVgap(10);
        gridInfo.add(new Label("NPM"), 0, 0);
        gridInfo.add(new Label(user.getNpm()), 1, 0);
        gridInfo.add(new Label("Nama Lengkap"), 0, 1);
        gridInfo.add(new Label(user.getNama()), 1, 1);
        gridInfo.add(new Label("Jurusan"), 0, 2);
        gridInfo.add(new Label(user.getJurusan()), 1, 2);
        gridInfo.add(new Label("Dompet Pribadi"), 0, 3);
        gridInfo.add(new Label("Dompet Utama (Saldo: Rp " + String.format("%,.0f", user.getDompet().getSaldo()) + ")"), 1, 3);

        cardInfo.getChildren().addAll(new Label("Informasi Akun"), new Separator(), gridInfo);

        VBox cardPass = new VBox(12);
        cardPass.getStyleClass().add("card");
        cardPass.setMaxWidth(600);

        Label lblGanti = new Label("Ganti Password");
        lblGanti.getStyleClass().add("card-title");

        GridPane gridPass = new GridPane();
        gridPass.setHgap(14);
        gridPass.setVgap(10);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setMinWidth(165);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);
        gridPass.getColumnConstraints().addAll(c1, c2);

        PasswordField txtLama = new PasswordField();
        PasswordField txtBaru = new PasswordField();
        PasswordField txtKonf = new PasswordField();

        gridPass.add(new Label("Password Lama"), 0, 0);
        gridPass.add(txtLama, 1, 0);
        gridPass.add(new Label("Password Baru"), 0, 1);
        gridPass.add(txtBaru, 1, 1);
        gridPass.add(new Label("Konfirmasi Password Baru"), 0, 2);
        gridPass.add(txtKonf, 1, 2);

        Label lblFeedback = new Label("");
        lblFeedback.setWrapText(true);

        HBox rowBtn = new HBox(12);
        Button btnSimpanPass = new Button("SIMPAN PERUBAHAN");
        btnSimpanPass.getStyleClass().add("btn-primary");
        Button btnLogout = new Button("LOGOUT");
        btnLogout.getStyleClass().add("btn-danger");

        btnSimpanPass.setOnAction(e -> {
            try {
                session.gantiPassword(txtLama.getText(), txtBaru.getText(), txtKonf.getText());
                lblFeedback.getStyleClass().setAll("badge-success");
                lblFeedback.setText("Password berhasil diperbarui dan disimpan ke .ser!");
                txtLama.clear();
                txtBaru.clear();
                txtKonf.clear();
            } catch (KeuanganException ex) {
                lblFeedback.getStyleClass().setAll("badge-danger");
                lblFeedback.setText(ex.getMessage());
            }
        });

        btnLogout.setOnAction(e -> {
            session.logout();
            navigator.accept(AppSession.Page.LOGIN);
        });

        rowBtn.getChildren().addAll(btnSimpanPass, btnLogout);
        cardPass.getChildren().addAll(lblGanti, new Separator(), gridPass, lblFeedback, rowBtn);

        root.getChildren().addAll(lblTitle, cardInfo, cardPass);
        return root;
    }

    // =========================================================================
    // HALAMAN 10: DIREKTORI & PENCARIAN MAHASISWA
    // =========================================================================
    @SuppressWarnings("unchecked")
    public static Node buatHalamanDirektori(AppSession session) {
        VBox root = new VBox(14);
        root.getStyleClass().add("page-container");

        Label lblTitle = new Label("Direktori Mahasiswa (HashMap)");
        lblTitle.getStyleClass().add("page-title");
        Label lblSub = new Label("Daftar akun mahasiswa terdaftar. Privasi nominal & transaksi akun lain tetap terlindungi.");
        lblSub.getStyleClass().add("page-subtitle");

        TextField txtCari = new TextField();
        txtCari.setPromptText("Cari berdasarkan NPM atau Nama Mahasiswa...");

        ObservableList<Mahasiswa> dataMhs = FXCollections.observableArrayList(
                Pencatatan_keuangan_mahasiswa.MODEL.getDataMahasiswa().values());
        TableView<Mahasiswa> table = new TableView<>(dataMhs);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Mahasiswa, String> colNpm = new TableColumn<>("NPM");
        colNpm.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNpm()));

        TableColumn<Mahasiswa, String> colNama = new TableColumn<>("Nama Lengkap");
        colNama.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNama()));

        TableColumn<Mahasiswa, String> colJur = new TableColumn<>("Jurusan");
        colJur.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getJurusan()));

        TableColumn<Mahasiswa, String> colDompet = new TableColumn<>("Status Dompet");
        colDompet.setCellValueFactory(c -> {
            Mahasiswa m = c.getValue();
            boolean isSelf = m.getNpm().equals(session.getMahasiswaAktif().getNpm());
            String status = isSelf
                    ? "Akun Anda (Rp " + String.format("%,.0f", m.getDompet().getSaldo()) + ")"
                    : "Dompet Pribadi (Privat)";
            return new SimpleStringProperty(status);
        });

        table.getColumns().addAll(colNpm, colNama, colJur, colDompet);

        Label lblTotal = new Label("Total Mahasiswa Terdaftar: " + dataMhs.size());
        lblTotal.getStyleClass().add("badge-info");

        txtCari.setOnKeyReleased(e -> {
            String key = txtCari.getText() == null ? "" : txtCari.getText().trim().toLowerCase();
            ObservableList<Mahasiswa> filtered = FXCollections.observableArrayList();
            for (Mahasiswa m :
                    Pencatatan_keuangan_mahasiswa.MODEL.getDataMahasiswa().values()) {
                if (key.isEmpty()
                        || m.getNpm().toLowerCase().contains(key)
                        || m.getNama().toLowerCase().contains(key)
                        || m.getJurusan().toLowerCase().contains(key)) {
                    filtered.add(m);
                }
            }
            dataMhs.setAll(filtered);
            lblTotal.setText("Menampilkan " + filtered.size() + " dari "
                    + Pencatatan_keuangan_mahasiswa.MODEL.getDataMahasiswa().size()
                    + " Mahasiswa Terdaftar");
        });

        root.getChildren().addAll(lblTitle, lblSub, txtCari, table, lblTotal);
        return root;
    }

    // =========================================================================
    // HALAMAN 11: CETAK & PRATINJAU LAPORAN
    // =========================================================================
    public static Node buatHalamanLaporan(AppSession session) {
        VBox root = new VBox(14);
        root.getStyleClass().add("page-container");

        Mahasiswa user = session.getMahasiswaAktif();

        Label lblTitle = new Label("Cetak & Pratinjau Laporan");
        lblTitle.getStyleClass().add("page-title");

        HBox filterBox = new HBox(10);
        filterBox.setAlignment(Pos.CENTER_LEFT);
        filterBox.getStyleClass().add("card");

        TextField txtDari = new TextField("2026-01-01");
        txtDari.setPrefWidth(120);
        TextField txtSampai = new TextField("2026-12-31");
        txtSampai.setPrefWidth(120);

        ComboBox<String> cbFormat = new ComboBox<>();
        cbFormat.getItems().addAll("Ringkasan Lengkap", "Struk Pemasukan (CetakLaporan)");
        cbFormat.setValue("Ringkasan Lengkap");

        Button btnPreview = new Button("Perbarui Pratinjau");
        btnPreview.getStyleClass().add("btn-outline");

        filterBox.getChildren().addAll(
                new Label("Dari:"), txtDari,
                new Label("Sampai:"), txtSampai,
                new Label("Format:"), cbFormat,
                btnPreview
        );

        TextArea areaPreview = new TextArea();
        areaPreview.setEditable(false);
        areaPreview.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 12.5px;");
        VBox.setVgrow(areaPreview, Priority.ALWAYS);

        Runnable generatePreview = () -> {
            String dari = txtDari.getText().trim();
            String sampai = txtSampai.getText().trim();
            String format = cbFormat.getValue();

            StringBuilder sb = new StringBuilder();
            sb.append("====================================================================\n");
            sb.append("              LAPORAN KEUANGAN MAHASISWA - ").append(user.getNama().toUpperCase()).append("\n");
            sb.append("  NPM     : ").append(user.getNpm()).append(" | Jurusan: ").append(user.getJurusan()).append("\n");
            sb.append("  Periode : ").append(dari).append(" s/d ").append(sampai).append("\n");
            sb.append("  Format  : ").append(format).append("\n");
            sb.append("====================================================================\n\n");

            double totalIn = 0;
            double totalOut = 0;
            int count = 0;

            for (Transaksi t : session.getTransaksiUserAktif()) {
                if (t.getTanggal().compareTo(dari) >= 0 && t.getTanggal().compareTo(sampai) <= 0) {
                    if ("Struk Pemasukan (CetakLaporan)".equals(format)) {
                        if (t instanceof CetakLaporan) {
                            ((CetakLaporan) t).cetakStrukDigital();
                            sb.append(String.format("[STRUK DIGITAL] ID #%d | %s | Rp %,.0f | %s (Sumber: %s)\n",
                                    t.getId(), t.getTanggal(), t.getNominal(), t.getKeterangan(),
                                    ((Pemasukan) t).getSumber()));
                            totalIn += t.getNominal();
                            count++;
                        }
                    } else {
                        String tipe = (t instanceof Pemasukan) ? "PEMASUKAN  " : "PENGELUARAN";
                        sb.append(String.format("TX-%-3d | %-10s | %-11s | Rp %-12s | %s\n",
                                t.getId(), t.getTanggal(), tipe,
                                String.format("%,.0f", t.getNominal()), t.getKeterangan()));
                        if (t instanceof Pemasukan) {
                            totalIn += t.getNominal();
                        } else {
                            totalOut += t.getNominal();
                        }
                        count++;
                    }
                }
            }

            if (count == 0) {
                sb.append("Tidak ada transaksi pada rentang tanggal tersebut.\n");
            }

            sb.append("\n--------------------------------------------------------------------\n");
            sb.append(String.format("Total Pemasukan   : Rp %,.0f\n", totalIn));
            sb.append(String.format("Total Pengeluaran : Rp %,.0f\n", totalOut));
            sb.append(String.format("Saldo Dompet      : Rp %,.0f\n", user.getDompet().getSaldo()));
            sb.append("====================================================================\n");

            areaPreview.setText(sb.toString());
        };

        generatePreview.run();
        btnPreview.setOnAction(e -> generatePreview.run());
        cbFormat.setOnAction(e -> generatePreview.run());

        Label lblFeedback = new Label("");
        Button btnEkspor = new Button("CETAK / EKSPOR LAPORAN (.txt)");
        btnEkspor.getStyleClass().add("btn-primary");
        btnEkspor.setOnAction(e -> {
            try {
                String namaFile = "laporan_" + user.getNpm() + ".txt";
                session.eksporLaporanKeFile(namaFile, areaPreview.getText());
                lblFeedback.getStyleClass().setAll("badge-success");
                lblFeedback.setText("Laporan berhasil diekspor ke file: " + namaFile);
            } catch (KeuanganException ex) {
                lblFeedback.getStyleClass().setAll("badge-danger");
                lblFeedback.setText(ex.getMessage());
            }
        });

        HBox bottomActions = new HBox(12, btnEkspor, lblFeedback);
        bottomActions.setAlignment(Pos.CENTER_LEFT);

        root.getChildren().addAll(lblTitle, filterBox, areaPreview, bottomActions);
        return root;
    }

    // =========================================================================
    // HALAMAN 12: MANAJEMEN FILE (.ser) & LOG AKTIVITAS (.txt)
    // =========================================================================
    public static Node buatHalamanManajemenFile(AppSession session, Runnable refreshShell) {
        VBox root = new VBox(16);
        root.getStyleClass().add("page-container");

        Label lblTitle = new Label("Manajemen File (.ser) & Log Aktivitas (.txt)");
        lblTitle.getStyleClass().add("page-title");

        VBox cardSer = new VBox(12);
        cardSer.getStyleClass().add("card");
        Label lblSerTitle = new Label("Status Penyimpanan Serialisasi (.ser)");
        lblSerTitle.getStyleClass().add("card-title");

        Label lblStatusTx = new Label();
        Label lblStatusMhs = new Label();
        Label lblStatusDompet = new Label();
        Label lblHasilAksi = new Label("");

        Runnable refreshFileStatus = () -> {
            lblStatusTx.setText(formatStatusFile("data_transaksi.ser"));
            lblStatusMhs.setText(formatStatusFile("data_mahasiswa.ser"));
            lblStatusDompet.setText(formatStatusFile("data_dompet.ser"));
        };
        refreshFileStatus.run();

        HBox rowBtn = new HBox(12);
        Button btnSimpan = new Button("Simpan Semua (.ser)");
        btnSimpan.getStyleClass().add("btn-primary");
        Button btnMuat = new Button("Muat Ulang (.ser)");
        btnMuat.getStyleClass().add("btn-secondary");

        TextArea areaLog = new TextArea(session.bacaIsiLogText());
        areaLog.setEditable(false);
        areaLog.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 12px;");
        VBox.setVgrow(areaLog, Priority.ALWAYS);

        btnSimpan.setOnAction(e -> {
            try {
                session.simpanSemuaManual();
                refreshFileStatus.run();
                areaLog.setText(session.bacaIsiLogText());
                lblHasilAksi.getStyleClass().setAll("badge-success");
                lblHasilAksi.setText("Semua file .ser berhasil disimpan.");
                refreshShell.run();
            } catch (KeuanganException ex) {
                lblHasilAksi.getStyleClass().setAll("badge-danger");
                lblHasilAksi.setText(ex.getMessage());
            }
        });

        btnMuat.setOnAction(e -> {
            try {
                String msg = session.muatUlangManual();
                refreshFileStatus.run();
                areaLog.setText(session.bacaIsiLogText());
                lblHasilAksi.getStyleClass().setAll("badge-info");
                lblHasilAksi.setText(msg);
                refreshShell.run();
            } catch (KeuanganException ex) {
                lblHasilAksi.getStyleClass().setAll("badge-danger");
                lblHasilAksi.setText(ex.getMessage());
            }
        });

        rowBtn.getChildren().addAll(btnSimpan, btnMuat, lblHasilAksi);
        cardSer.getChildren().addAll(lblSerTitle, lblStatusTx, lblStatusMhs, lblStatusDompet, rowBtn);

        VBox cardLog = new VBox(10);
        cardLog.getStyleClass().add("card");
        VBox.setVgrow(cardLog, Priority.ALWAYS);

        HBox logHeader = new HBox(10);
        logHeader.setAlignment(Pos.CENTER_LEFT);
        Label lblLogTitle = new Label("Riwayat Log Aktivitas (log_aktivitas.txt)");
        lblLogTitle.getStyleClass().add("card-title");
        Button btnRefreshLog = new Button("Refresh Log");
        btnRefreshLog.getStyleClass().add("btn-outline");
        btnRefreshLog.setOnAction(e -> areaLog.setText(session.bacaIsiLogText()));
        logHeader.getChildren().addAll(lblLogTitle, btnRefreshLog);

        cardLog.getChildren().addAll(logHeader, areaLog);
        root.getChildren().addAll(lblTitle, cardSer, cardLog);
        return root;
    }

    private static String formatStatusFile(String namaFile) {
        File f = new File(namaFile);
        if (f.exists()) {
            return "[TERSEDIA] " + namaFile + " (" + f.length() + " bytes)";
        }
        return "[BELUM ADA] " + namaFile + " (akan dibuat saat simpan)";
    }
}

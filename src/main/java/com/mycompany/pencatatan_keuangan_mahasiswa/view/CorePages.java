package com.mycompany.pencatatan_keuangan_mahasiswa.view;

import com.mycompany.pencatatan_keuangan_mahasiswa.controller.AppSession;
import com.mycompany.pencatatan_keuangan_mahasiswa.controller.Pencatatan_keuangan_mahasiswa;
import com.mycompany.pencatatan_keuangan_mahasiswa.model.KeuanganException;
import com.mycompany.pencatatan_keuangan_mahasiswa.model.Mahasiswa;
import com.mycompany.pencatatan_keuangan_mahasiswa.model.Pemasukan;
import com.mycompany.pencatatan_keuangan_mahasiswa.model.Pengeluaran;
import com.mycompany.pencatatan_keuangan_mahasiswa.model.Transaksi;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.function.Consumer;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Separator;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Halaman 3 (Dashboard Ringkasan), Halaman 4 (Tambah Transaksi),
 * Halaman 5 (Daftar & Riwayat Transaksi), dan Halaman 6 (Detail Transaksi).
 *
 * @author novik
 */
public class CorePages {

    // =========================================================================
    // HALAMAN 3: DASHBOARD RINGKASAN
    // =========================================================================
    public static Node buatHalamanDashboard(AppSession session, Consumer<AppSession.Page> navigator) {
        VBox root = new VBox(16);
        root.getStyleClass().add("page-container");

        Mahasiswa user = session.getMahasiswaAktif();
        double saldo = session.getSaldoDompetUser();
        double pemasukan = session.getTotalPemasukanUser();
        double pengeluaran = session.getTotalPengeluaranUser();
        double pemasukanTercatat = session.getTotalPemasukanTercatatUser();
        double pengeluaranTercatat = session.getTotalPengeluaranTercatatUser();
        double saldoAwal = session.getSaldoAwalDompetUser();
        boolean saldoAwalDidefinisikan = session.isSaldoAwalDompetDidefinisikan();
        ArrayList<Transaksi> daftar = session.getTransaksiUserAktif();

        Label lblGreeting = new Label("Selamat Datang, " + user.getNama() + " | NPM " + user.getNpm());
        lblGreeting.getStyleClass().add("page-title");
        Label lblSub = new Label("Ringkasan keuangan pribadi Anda (" + user.getJurusan() + ")");
        lblSub.getStyleClass().add("page-subtitle");

        // 3 Kartu Ringkasan
        HBox rowKartu = new HBox(14);
        VBox cardSaldo = buatKartu("Saldo Dompet (Saldo Awal + Mutasi Diproses)",
                String.format("Rp %,.0f", saldo), "stat-value-primary");
        VBox cardMasuk = buatKartu("Pemasukan Diproses",
                String.format("Rp %,.0f", pemasukan), "stat-value-income");
        VBox cardKeluar = buatKartu("Pengeluaran Diproses",
                String.format("Rp %,.0f", pengeluaran), "stat-value-expense");
        HBox.setHgrow(cardSaldo, Priority.ALWAYS);
        HBox.setHgrow(cardMasuk, Priority.ALWAYS);
        HBox.setHgrow(cardKeluar, Priority.ALWAYS);
        rowKartu.getChildren().addAll(cardSaldo, cardMasuk, cardKeluar);

        // Banner Kondisi Keuangan
        HBox bannerKondisi = new HBox(12);
        bannerKondisi.setAlignment(Pos.CENTER_LEFT);
        bannerKondisi.getStyleClass().add("card");

        double selisih = pemasukan - pengeluaran;
        Label lblKondisiTitle = new Label("Kondisi Keuangan:");
        lblKondisiTitle.getStyleClass().add("card-title");

        Label lblBadgeKondisi = new Label();
        if (selisih > 0) {
            lblBadgeKondisi.setText("SEHAT (Surplus Rp " + String.format("%,.0f", selisih) + ")");
            lblBadgeKondisi.getStyleClass().add("badge-success");
        } else if (selisih == 0) {
            lblBadgeKondisi.setText("IMPAS (Pemasukan = Pengeluaran)");
            lblBadgeKondisi.getStyleClass().add("badge-warning");
        } else {
            lblBadgeKondisi.setText("DEFISIT (Minus Rp " + String.format("%,.0f", Math.abs(selisih)) + ")");
            lblBadgeKondisi.getStyleClass().add("badge-danger");
        }

        Label lblJumlahTx = new Label("Total Transaksi Anda: " + daftar.size());
        lblJumlahTx.getStyleClass().add("page-subtitle");
        bannerKondisi.getChildren().addAll(lblKondisiTitle, lblBadgeKondisi, lblJumlahTx);

        Label lblPenjelasanSaldo = new Label(saldoAwalDidefinisikan
                ? "Saldo awal Rp " + String.format("%,.0f", saldoAwal)
                        + " + mutasi diproses Rp " + String.format("%,.0f", pemasukan - pengeluaran)
                : "Saldo awal data legacy tidak diketahui; saldo saat ini berasal dari data lama.");
        lblPenjelasanSaldo.getStyleClass().add("page-subtitle");
        Label lblRekapTercatat = new Label("Tercatat (belum tentu diproses): Pemasukan Rp "
                + String.format("%,.0f", pemasukanTercatat) + " | Pengeluaran Rp "
                + String.format("%,.0f", pengeluaranTercatat));
        lblRekapTercatat.getStyleClass().add("page-subtitle");

        // Dua kolom bawah: Aktivitas Terakhir & Aksi Cepat
        HBox rowBawah = new HBox(14);
        VBox.setVgrow(rowBawah, Priority.ALWAYS);

        // Kiri: Aktivitas Terakhir
        VBox cardAktivitas = new VBox(10);
        cardAktivitas.getStyleClass().add("card");
        HBox.setHgrow(cardAktivitas, Priority.ALWAYS);

        Label lblAktivitas = new Label("Aktivitas Transaksi Terakhir");
        lblAktivitas.getStyleClass().add("card-title");

        ListView<String> listTerakhir = new ListView<>();
        int startIdx = Math.max(0, daftar.size() - 6);
        for (int i = daftar.size() - 1; i >= startIdx; i--) {
            Transaksi t = daftar.get(i);
            String tipe = (t instanceof Pemasukan) ? "[+]" : "[-]";
            String status = t.isSudahDiproses() ? "Sudah di Dompet" : "Belum Diproses";
            listTerakhir.getItems().add(String.format("%s #%d | %s | %s | Rp %,.0f (%s)",
                    tipe, t.getId(), t.getTanggal(), t.getKeterangan(), t.getNominal(), status));
        }
        if (listTerakhir.getItems().isEmpty()) {
            listTerakhir.getItems().add("Belum ada transaksi untuk akun ini.");
        }
        VBox.setVgrow(listTerakhir, Priority.ALWAYS);
        cardAktivitas.getChildren().addAll(lblAktivitas, listTerakhir);

        // Kanan: Aksi Cepat
        VBox cardAksi = new VBox(10);
        cardAksi.getStyleClass().add("card");
        cardAksi.setMinWidth(270);
        cardAksi.setPrefWidth(290);

        Label lblAksi = new Label("Aksi Cepat");
        lblAksi.getStyleClass().add("card-title");

        Button btnTambah = new Button("+ Tambah Transaksi Baru");
        btnTambah.setMaxWidth(Double.MAX_VALUE);
        btnTambah.getStyleClass().add("btn-primary");
        btnTambah.setOnAction(e -> navigator.accept(AppSession.Page.TAMBAH_TRANSAKSI));

        Button btnRiwayat = new Button("Lihat Daftar Transaksi");
        btnRiwayat.setMaxWidth(Double.MAX_VALUE);
        btnRiwayat.getStyleClass().add("btn-outline");
        btnRiwayat.setOnAction(e -> navigator.accept(AppSession.Page.DAFTAR_TRANSAKSI));

        Button btnAssoc = new Button("Simulasi Association & Dompet");
        btnAssoc.setMaxWidth(Double.MAX_VALUE);
        btnAssoc.getStyleClass().add("btn-secondary");
        btnAssoc.setOnAction(e -> navigator.accept(AppSession.Page.SIMULASI_ASSOCIATION));

        Button btnStatistik = new Button("Statistik & Analisis");
        btnStatistik.setMaxWidth(Double.MAX_VALUE);
        btnStatistik.getStyleClass().add("btn-accent");
        btnStatistik.setOnAction(e -> navigator.accept(AppSession.Page.STATISTIK));

        Button btnLaporan = new Button("Cetak & Pratinjau Laporan");
        btnLaporan.setMaxWidth(Double.MAX_VALUE);
        btnLaporan.getStyleClass().add("btn-outline");
        btnLaporan.setOnAction(e -> navigator.accept(AppSession.Page.CETAK_LAPORAN));

        cardAksi.getChildren().addAll(lblAksi, btnTambah, btnRiwayat, btnAssoc, btnStatistik, btnLaporan);

        rowBawah.getChildren().addAll(cardAktivitas, cardAksi);
        root.getChildren().addAll(lblGreeting, lblSub, rowKartu, lblPenjelasanSaldo,
                lblRekapTercatat, bannerKondisi, rowBawah);
        return root;
    }

    // =========================================================================
    // HALAMAN 4: TAMBAH TRANSAKSI
    // =========================================================================
    public static Node buatHalamanTambahTransaksi(AppSession session, Consumer<AppSession.Page> navigator) {
        VBox root = new VBox(16);
        root.getStyleClass().add("page-container");

        Label lblTitle = new Label("Tambah Transaksi Baru");
        lblTitle.getStyleClass().add("page-title");
        Label lblSub = new Label("Transaksi otomatis terikat ke NPM " + session.getMahasiswaAktif().getNpm()
                + ", disimpan ke .ser, dan dicatat ke log_aktivitas.txt.");
        lblSub.getStyleClass().add("page-subtitle");

        VBox card = new VBox(16);
        card.getStyleClass().add("card");
        card.setMaxWidth(640);

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(14);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setMinWidth(140);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(c1, c2);

        ToggleGroup groupTipe = new ToggleGroup();
        RadioButton rbPemasukan = new RadioButton("Pemasukan");
        rbPemasukan.setToggleGroup(groupTipe);
        RadioButton rbPengeluaran = new RadioButton("Pengeluaran");
        rbPengeluaran.setToggleGroup(groupTipe);
        rbPengeluaran.setSelected(true);
        HBox boxTipe = new HBox(18, rbPemasukan, rbPengeluaran);

        TextField txtNominal = new TextField();
        txtNominal.setPromptText("Contoh: 75000");

        ComboBox<String> cbKategori = new ComboBox<>();
        cbKategori.getItems().addAll("Makanan", "Transportasi", "Kuliah", "Hiburan", "Lainnya");
        cbKategori.setValue("Makanan");
        cbKategori.setMaxWidth(Double.MAX_VALUE);

        Label lblKategori = new Label("Kategori");

        rbPemasukan.setOnAction(e -> {
            lblKategori.setText("Sumber Pemasukan");
            cbKategori.getItems().setAll("Uang Saku", "Beasiswa", "Gaji", "Lainnya");
            cbKategori.setValue("Uang Saku");
        });
        rbPengeluaran.setOnAction(e -> {
            lblKategori.setText("Kategori Pengeluaran");
            cbKategori.getItems().setAll("Makanan", "Transportasi", "Kuliah", "Hiburan", "Lainnya");
            cbKategori.setValue("Makanan");
        });

        TextField txtTanggal = new TextField(LocalDate.now().toString());
        txtTanggal.setPromptText("YYYY-MM-DD");

        TextArea txtKeterangan = new TextArea();
        txtKeterangan.setPromptText("Contoh: Makan siang di kantin kampus");
        txtKeterangan.setPrefRowCount(3);
        txtKeterangan.setWrapText(true);

        grid.add(new Label("Tipe Transaksi"), 0, 0);
        grid.add(boxTipe, 1, 0);
        grid.add(new Label("Nominal (Rp)"), 0, 1);
        grid.add(txtNominal, 1, 1);
        grid.add(lblKategori, 0, 2);
        grid.add(cbKategori, 1, 2);
        grid.add(new Label("Tanggal"), 0, 3);
        grid.add(txtTanggal, 1, 3);
        grid.add(new Label("Keterangan / Catatan"), 0, 4);
        grid.add(txtKeterangan, 1, 4);

        Label lblFeedback = new Label("");
        lblFeedback.setWrapText(true);

        HBox boxBtn = new HBox(12);
        Button btnSimpan = new Button("SIMPAN TRANSAKSI");
        btnSimpan.getStyleClass().add("btn-primary");
        Button btnLanjutAssociation = new Button("Lanjut ke Simulasi Association & Dompet");
        btnLanjutAssociation.getStyleClass().add("btn-secondary");
        btnLanjutAssociation.setDisable(true);
        Button btnBatal = new Button("Batal / Ke Riwayat");
        btnBatal.getStyleClass().add("btn-outline");
        btnBatal.setOnAction(e -> navigator.accept(AppSession.Page.DAFTAR_TRANSAKSI));
        boxBtn.getChildren().addAll(btnSimpan, btnLanjutAssociation, btnBatal);

        final Transaksi[] transaksiTerakhir = new Transaksi[1];
        btnLanjutAssociation.setOnAction(e -> {
            if (transaksiTerakhir[0] != null) {
                session.setTransaksiTerpilih(transaksiTerakhir[0]);
                navigator.accept(AppSession.Page.SIMULASI_ASSOCIATION);
            }
        });

        btnSimpan.setOnAction(e -> {
            try {
                String tipe = rbPemasukan.isSelected() ? "Pemasukan" : "Pengeluaran";
                String nomStr = txtNominal.getText().trim();
                Pencatatan_keuangan_mahasiswa.validasiString("Nominal", nomStr);
                double nominal = Double.parseDouble(nomStr);

                Transaksi baru = session.tambahTransaksi(
                        tipe,
                        txtTanggal.getText(),
                        nominal,
                        txtKeterangan.getText(),
                        cbKategori.getValue()
                );
                transaksiTerakhir[0] = baru;
                session.setTransaksiTerpilih(baru);
                btnLanjutAssociation.setDisable(false);

                lblFeedback.getStyleClass().setAll("badge-success");
                lblFeedback.setText("Sukses! Transaksi ID #" + baru.getId() + " (" + tipe + ") tersimpan ke .ser.");
                txtNominal.clear();
                txtKeterangan.clear();
            } catch (NumberFormatException ex) {
                lblFeedback.getStyleClass().setAll("badge-danger");
                lblFeedback.setText("Nominal harus berupa angka yang valid!");
            } catch (KeuanganException ex) {
                lblFeedback.getStyleClass().setAll("badge-danger");
                lblFeedback.setText(ex.getMessage());
            }
        });

        Label lblHintAssociation = new Label(
                "Setelah transaksi tersimpan, pilih \"Lanjut ke Simulasi Association & Dompet\" "
                        + "untuk memproses pengaruh transaksi terhadap saldo satu kali.");
        lblHintAssociation.getStyleClass().add("page-subtitle");
        lblHintAssociation.setWrapText(true);
        card.getChildren().addAll(grid, lblFeedback, lblHintAssociation, boxBtn);
        root.getChildren().addAll(lblTitle, lblSub, card);
        return root;
    }

    // =========================================================================
    // HALAMAN 5: DAFTAR & RIWAYAT TRANSAKSI
    // =========================================================================
    @SuppressWarnings("unchecked")
    public static Node buatHalamanDaftarTransaksi(AppSession session, Consumer<AppSession.Page> navigator) {
        VBox root = new VBox(14);
        root.getStyleClass().add("page-container");

        Label lblTitle = new Label("Daftar & Riwayat Transaksi");
        lblTitle.getStyleClass().add("page-title");
        Label lblSub = new Label("Menampilkan transaksi milik " + session.getMahasiswaAktif().getNama()
                + " (NPM: " + session.getMahasiswaAktif().getNpm() + ")");
        lblSub.getStyleClass().add("page-subtitle");

        // Bar Filter & Pencarian
        HBox filterBar = new HBox(10);
        filterBar.setAlignment(Pos.CENTER_LEFT);
        filterBar.getStyleClass().add("card");

        TextField txtCari = new TextField();
        txtCari.setPromptText("Cari ID, tanggal, kategori, atau keterangan (KeyEvent real-time)...");
        HBox.setHgrow(txtCari, Priority.ALWAYS);

        ComboBox<String> cbFilterTipe = new ComboBox<>();
        cbFilterTipe.getItems().addAll("Semua Tipe", "Pemasukan", "Pengeluaran");
        cbFilterTipe.setValue("Semua Tipe");

        Button btnReset = new Button("Reset Filter");
        btnReset.getStyleClass().add("btn-outline");

        Button btnTambah = new Button("+ Tambah");
        btnTambah.getStyleClass().add("btn-primary");
        btnTambah.setOnAction(e -> navigator.accept(AppSession.Page.TAMBAH_TRANSAKSI));

        filterBar.getChildren().addAll(txtCari, cbFilterTipe, btnReset, btnTambah);

        ObservableList<Transaksi> dataTabel = FXCollections.observableArrayList(session.getTransaksiUserAktif());
        TableView<Transaksi> table = new TableView<>(dataTabel);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Transaksi, String> colId = new TableColumn<>("ID");
        colId.setMaxWidth(65);
        colId.setCellValueFactory(c -> new SimpleStringProperty("TX-" + c.getValue().getId()));

        TableColumn<Transaksi, String> colTgl = new TableColumn<>("Tanggal");
        colTgl.setMinWidth(95);
        colTgl.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTanggal()));

        TableColumn<Transaksi, String> colTipe = new TableColumn<>("Tipe");
        colTipe.setMinWidth(95);
        colTipe.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() instanceof Pemasukan ? "Pemasukan" : "Pengeluaran"));

        TableColumn<Transaksi, String> colNom = new TableColumn<>("Nominal");
        colNom.setMinWidth(115);
        colNom.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("Rp %,.0f", c.getValue().getNominal())));

        TableColumn<Transaksi, String> colKat = new TableColumn<>("Kategori / Sumber");
        colKat.setMinWidth(120);
        colKat.setCellValueFactory(c -> {
            Transaksi t = c.getValue();
            String val = (t instanceof Pemasukan) ? ((Pemasukan) t).getSumber()
                    : (t instanceof Pengeluaran ? ((Pengeluaran) t).getKategori() : "-");
            return new SimpleStringProperty(val);
        });

        TableColumn<Transaksi, String> colStatus = new TableColumn<>("Status Dompet");
        colStatus.setMinWidth(110);
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().isSudahDiproses() ? "Sudah Diproses" : "Belum Diproses"));

        TableColumn<Transaksi, Void> colAksi = new TableColumn<>("Aksi");
        colAksi.setMinWidth(270);
        colAksi.setCellFactory(col -> new TableCell<>() {
            private final Button btnDetail = new Button("Detail");
            private final Button btnAssociation =
                    new Button("Lanjut ke Simulasi Association & Dompet");
            private final HBox boxAksi = new HBox(6, btnDetail, btnAssociation);
            {
                btnDetail.getStyleClass().add("btn-outline");
                btnDetail.setOnAction(e -> {
                    Transaksi tx = getTableView().getItems().get(getIndex());
                    session.setTransaksiTerpilih(tx);
                    navigator.accept(AppSession.Page.DETAIL_TRANSAKSI);
                });
                btnAssociation.getStyleClass().add("btn-secondary");
                btnAssociation.setOnAction(e -> {
                    Transaksi tx = getTableRow().getItem();
                    if (tx == null && getIndex() >= 0
                            && getIndex() < getTableView().getItems().size()) {
                        tx = getTableView().getItems().get(getIndex());
                    }
                    session.setTransaksiTerpilih(tx);
                    navigator.accept(AppSession.Page.SIMULASI_ASSOCIATION);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : boxAksi);
            }
        });

        table.getColumns().addAll(colId, colTgl, colTipe, colNom, colKat, colStatus, colAksi);

        // Double-click baris tabel -> buka Halaman 6 Detail Transaksi
        table.setOnMouseClicked((MouseEvent ev) -> {
            if (ev.getClickCount() == 2) {
                Transaksi selected = table.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    session.setTransaksiTerpilih(selected);
                    navigator.accept(AppSession.Page.DETAIL_TRANSAKSI);
                }
            }
        });

        Runnable terapkanFilter = () -> {
            String key = txtCari.getText() == null ? "" : txtCari.getText().trim().toLowerCase();
            String tipeFilter = cbFilterTipe.getValue();
            ObservableList<Transaksi> filtered = FXCollections.observableArrayList();
            for (Transaksi t : session.getTransaksiUserAktif()) {
                String tipe = (t instanceof Pemasukan) ? "Pemasukan" : "Pengeluaran";
                if (!"Semua Tipe".equals(tipeFilter) && !tipe.equals(tipeFilter)) {
                    continue;
                }
                String kat = (t instanceof Pemasukan) ? ((Pemasukan) t).getSumber()
                        : (t instanceof Pengeluaran ? ((Pengeluaran) t).getKategori() : "");
                if (key.isEmpty()
                        || String.valueOf(t.getId()).contains(key)
                        || t.getTanggal().toLowerCase().contains(key)
                        || t.getKeterangan().toLowerCase().contains(key)
                        || kat.toLowerCase().contains(key)) {
                    filtered.add(t);
                }
            }
            dataTabel.setAll(filtered);
        };

        txtCari.setOnKeyReleased(e -> terapkanFilter.run());
        cbFilterTipe.setOnAction(e -> terapkanFilter.run());
        btnReset.setOnAction(e -> {
            txtCari.clear();
            cbFilterTipe.setValue("Semua Tipe");
            terapkanFilter.run();
        });

        root.getChildren().addAll(lblTitle, lblSub, filterBar, table);
        return root;
    }

    // =========================================================================
    // HALAMAN 6: DETAIL TRANSAKSI
    // =========================================================================
    public static Node buatHalamanDetailTransaksi(AppSession session, Consumer<AppSession.Page> navigator) {
        VBox root = new VBox(16);
        root.getStyleClass().add("page-container");

        Transaksi tx = session.getTransaksiTerpilih();
        Mahasiswa user = session.getMahasiswaAktif();

        if (tx == null) {
            Label lblKosong = new Label("Belum ada transaksi yang dipilih.");
            lblKosong.getStyleClass().add("page-title");
            Button btnKembali = new Button("Kembali ke Daftar Transaksi");
            btnKembali.getStyleClass().add("btn-primary");
            btnKembali.setOnAction(e -> navigator.accept(AppSession.Page.DAFTAR_TRANSAKSI));
            root.getChildren().addAll(lblKosong, btnKembali);
            return root;
        }

        String tipe = (tx instanceof Pemasukan) ? "Pemasukan" : "Pengeluaran";
        String kat = (tx instanceof Pemasukan) ? ((Pemasukan) tx).getSumber()
                : (tx instanceof Pengeluaran ? ((Pengeluaran) tx).getKategori() : "-");

        Label lblTitle = new Label("Detail Transaksi #TX-" + tx.getId());
        lblTitle.getStyleClass().add("page-title");

        VBox card = new VBox(14);
        card.getStyleClass().add("card");
        card.setMaxWidth(620);

        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(12);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setMinWidth(150);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(c1, c2);

        Label lblStatusBadge = new Label(tx.isSudahDiproses()
                ? "Sudah Diproses ke Dompet"
                : "Belum Diproses ke Dompet");
        lblStatusBadge.getStyleClass().add(tx.isSudahDiproses() ? "badge-success" : "badge-warning");

        grid.add(boldLabel("ID Transaksi"), 0, 0);
        grid.add(new Label("TX-" + tx.getId()), 1, 0);
        grid.add(boldLabel("NPM Pemilik"), 0, 1);
        grid.add(new Label(tx.getPemilikNpm() != null ? tx.getPemilikNpm() : user.getNpm()), 1, 1);
        grid.add(boldLabel("Nama Pemilik"), 0, 2);
        grid.add(new Label(user.getNama()), 1, 2);
        grid.add(boldLabel("Tipe"), 0, 3);
        grid.add(new Label(tipe), 1, 3);
        grid.add(boldLabel("Nominal"), 0, 4);
        grid.add(new Label(String.format("Rp %,.0f", tx.getNominal())), 1, 4);
        grid.add(boldLabel("Kategori / Sumber"), 0, 5);
        grid.add(new Label(kat), 1, 5);
        grid.add(boldLabel("Tanggal"), 0, 6);
        grid.add(new Label(tx.getTanggal()), 1, 6);
        grid.add(boldLabel("Status Asosiasi"), 0, 7);
        grid.add(lblStatusBadge, 1, 7);
        grid.add(boldLabel("Deskripsi"), 0, 8);
        Label lblDesc = new Label(tx.getKeterangan());
        lblDesc.setWrapText(true);
        grid.add(lblDesc, 1, 8);

        HBox boxBtn = new HBox(12);
        Button btnKembali = new Button("Kembali ke Daftar");
        btnKembali.getStyleClass().add("btn-outline");
        btnKembali.setOnAction(e -> navigator.accept(AppSession.Page.DAFTAR_TRANSAKSI));

        Button btnAssoc = new Button("Proses di Simulasi Association");
        btnAssoc.getStyleClass().add("btn-primary");
        btnAssoc.setOnAction(e -> navigator.accept(AppSession.Page.SIMULASI_ASSOCIATION));

        boxBtn.getChildren().addAll(btnKembali, btnAssoc);
        card.getChildren().addAll(grid, new Separator(), boxBtn);
        root.getChildren().addAll(lblTitle, card);
        return root;
    }

    private static VBox buatKartu(String judul, String nilai, String styleClassNilai) {
        VBox box = new VBox(6);
        box.getStyleClass().add("card");
        Label lJudul = new Label(judul);
        lJudul.getStyleClass().add("stat-label");
        Label lNilai = new Label(nilai);
        lNilai.getStyleClass().add(styleClassNilai);
        box.getChildren().addAll(lJudul, lNilai);
        return box;
    }

    private static Label boldLabel(String teks) {
        Label l = new Label(teks);
        l.setStyle("-fx-font-weight: bold; -fx-text-fill: #64748B;");
        return l;
    }
}

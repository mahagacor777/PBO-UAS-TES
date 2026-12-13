package com.mycompany.pencatatan_keuangan_mahasiswa.ui;

import com.mycompany.pencatatan_keuangan_mahasiswa.controller.AppSession;
import com.mycompany.pencatatan_keuangan_mahasiswa.logic.KeuanganException;
import com.mycompany.pencatatan_keuangan_mahasiswa.logic.Pemasukan;
import com.mycompany.pencatatan_keuangan_mahasiswa.logic.Pencatatan_keuangan_mahasiswa;
import com.mycompany.pencatatan_keuangan_mahasiswa.logic.Pengeluaran;
import com.mycompany.pencatatan_keuangan_mahasiswa.logic.Transaksi;
import java.time.LocalDate;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;

public class FormTambahTransaksiController {

    private static final Pattern NOMINAL_PATTERN =
            Pattern.compile("\\d+(\\.\\d{1,2})?");

    @FXML private ToggleGroup tgTipe;
    @FXML private RadioButton rbPemasukan;
    @FXML private RadioButton rbPengeluaran;
    @FXML private TextField txtNominal;
    @FXML private DatePicker dpTanggal;
    @FXML private ComboBox<String> cbKategori;
    @FXML private TextArea txtKeterangan;
    @FXML private CheckBox chkKonfirmasi;
    @FXML private Label lblStatus;
    @FXML private TextArea txtPreview;
    @FXML private Button btnSimpan;
    @FXML private Button btnLanjutAssociation;
    @FXML private Button btnBatal;

    private AppSession session;
    private Consumer<AppSession.Page> navigator;
    private Runnable refreshShell = () -> {
    };

    @FXML
    public void initialize() {
        dpTanggal.setValue(LocalDate.now());
        rbPengeluaran.setSelected(true);
        perbaruiKategori(false);

        txtNominal.setOnKeyPressed(this::handleNominalKeyPressed);
        txtPreview.setOnMouseClicked(this::handlePreviewMouseClicked);
        setStatus("Siap mengisi formulir.", "badge-info");
    }

    public void setSession(AppSession session) {
        this.session = session;
    }

    public void setNavigator(Consumer<AppSession.Page> navigator) {
        this.navigator = navigator;
    }

    public void setRefreshShell(Runnable refreshShell) {
        if (refreshShell != null) {
            this.refreshShell = refreshShell;
        }
    }

    @FXML
    private void handleTipeChanged(ActionEvent event) {
        event.consume();
        if (event.getSource() == rbPemasukan) {
            perbaruiKategori(true);
        } else if (event.getSource() == rbPengeluaran) {
            perbaruiKategori(false);
        }
    }

    @FXML
    private void handleSimpan(ActionEvent event) {
        event.consume();
        if (event.getSource() == btnSimpan) {
            prosesSimpan();
        }
    }

    @FXML
    private void handleBatal(ActionEvent event) {
        event.consume();
        if (navigator != null) {
            navigator.accept(AppSession.Page.DAFTAR_TRANSAKSI);
        }
    }

    @FXML
    private void handleLanjutAssociation(ActionEvent event) {
        event.consume();
        if (navigator != null) {
            navigator.accept(AppSession.Page.SIMULASI_ASSOCIATION);
        }
    }

    private void handleNominalKeyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            event.consume();
            prosesSimpan();
        }
    }

    private void handlePreviewMouseClicked(MouseEvent event) {
        if (event.getClickCount() == 2) {
            event.consume();
            TextInputDialog dialog = new TextInputDialog("");
            dialog.setTitle("Catatan Tambahan");
            dialog.setHeaderText("Tambahkan catatan pada pratinjau");
            dialog.setContentText("Catatan:");

            Optional<String> hasil = dialog.showAndWait();
            hasil.ifPresent(catatan -> {
                if (!catatan.trim().isEmpty()) {
                    txtPreview.appendText("\nCatatan tambahan: " + catatan.trim());
                }
            });
        }
    }

    private void prosesSimpan() {
        try {
            validasiForm();
            String tipe = tipeTerpilih();
            double nominal = parseNominal();
            String tanggal = dpTanggal.getValue().toString();
            String keterangan = txtKeterangan.getText().trim();
            String detail = cbKategori.getValue().trim();

            if (duplikatDitemukan(tipe, tanggal, nominal, keterangan, detail)) {
                throw new KeuanganException(
                        "Data transaksi duplikat ditemukan. Periksa tanggal, nominal, keterangan, dan kategori.");
            }

            if (!konfirmasiSimpan(tipe, nominal, tanggal, keterangan, detail)) {
                setStatus("Penyimpanan dibatalkan oleh pengguna.", "badge-warning");
                return;
            }

            Transaksi baru = session.tambahTransaksi(
                    tipe, tanggal, nominal, keterangan, detail);
            session.setTransaksiTerpilih(baru);
            String ringkasan = String.format(
                    "ID #%d | %s | %s | Rp %,.0f | %s",
                    baru.getId(), tipe, tanggal, nominal, detail);
            txtPreview.setText(ringkasan + "\n" + keterangan);
            setStatus("Transaksi berhasil disimpan ke .ser.", "badge-success");
            btnLanjutAssociation.setDisable(false);
            showAlert(AlertType.INFORMATION, "Berhasil",
                    "Transaksi berhasil disimpan.", ringkasan);
            resetForm();
            refreshShell.run();
        } catch (NumberFormatException ex) {
            setStatus("Nominal harus berupa angka yang valid.", "badge-danger");
            showAlert(AlertType.WARNING, "Nominal Tidak Valid",
                    "Periksa kolom nominal.", ex.getMessage());
        } catch (KeuanganException ex) {
            setStatus(ex.getMessage(), "badge-danger");
            showAlert(AlertType.WARNING, "Validasi Gagal",
                    "Data belum disimpan.", ex.getMessage());
        } catch (NullPointerException ex) {
            setStatus("Komponen formulir atau data pilihan belum tersedia.", "badge-danger");
            showAlert(AlertType.ERROR, "Kesalahan Form",
                    "Terjadi kesalahan pada komponen GUI.", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            setStatus("Nilai input tidak valid.", "badge-danger");
            showAlert(AlertType.ERROR, "Kesalahan Input",
                    "Nilai input tidak dapat diproses.", ex.getMessage());
        }
    }

    private void validasiForm() throws KeuanganException {
        if (session == null) {
            throw new KeuanganException("Sesi aplikasi belum terhubung ke formulir.");
        }
        Pencatatan_keuangan_mahasiswa.validasiString(
                "Nominal", txtNominal.getText());
        Pencatatan_keuangan_mahasiswa.validasiString(
                "Keterangan", txtKeterangan.getText());

        if (dpTanggal.getValue() == null) {
            throw new KeuanganException("Tanggal transaksi wajib dipilih.");
        }
        if (dpTanggal.getValue().isAfter(LocalDate.now())) {
            throw new KeuanganException("Tanggal transaksi tidak boleh melewati hari ini.");
        }
        if (cbKategori.getValue() == null
                || cbKategori.getValue().trim().isEmpty()) {
            throw new KeuanganException("Kategori atau sumber wajib dipilih.");
        }
        if (!rbPemasukan.isSelected() && !rbPengeluaran.isSelected()) {
            throw new KeuanganException("Tipe transaksi wajib dipilih.");
        }
        if (!chkKonfirmasi.isSelected()) {
            throw new KeuanganException(
                    "Centang konfirmasi bahwa data sudah diperiksa.");
        }
    }

    private double parseNominal() throws KeuanganException {
        String teks = txtNominal.getText().trim().replace(',', '.');
        if (!NOMINAL_PATTERN.matcher(teks).matches()) {
            throw new KeuanganException(
                    "Nominal harus berupa angka dengan maksimal dua angka desimal.");
        }
        double nominal = Double.parseDouble(teks);
        Pencatatan_keuangan_mahasiswa.validasiNominal(nominal);
        return nominal;
    }

    private String tipeTerpilih() throws KeuanganException {
        if (rbPemasukan.isSelected()) {
            return "Pemasukan";
        }
        if (rbPengeluaran.isSelected()) {
            return "Pengeluaran";
        }
        throw new KeuanganException("Tipe transaksi wajib dipilih.");
    }

    private boolean duplikatDitemukan(
            String tipe,
            String tanggal,
            double nominal,
            String keterangan,
            String detail) {
        for (Transaksi transaksi : session.getTransaksiUserAktif()) {
            boolean tipeSama = ("Pemasukan".equals(tipe)
                    && transaksi instanceof Pemasukan)
                    || ("Pengeluaran".equals(tipe)
                    && transaksi instanceof Pengeluaran);
            if (!tipeSama) {
                continue;
            }

            String detailLama = transaksi instanceof Pemasukan
                    ? ((Pemasukan) transaksi).getSumber()
                    : ((Pengeluaran) transaksi).getKategori();
            boolean sama = transaksi.getTanggal().equals(tanggal)
                    && Math.abs(transaksi.getNominal() - nominal) < 0.005
                    && transaksi.getKeterangan().equalsIgnoreCase(keterangan)
                    && detailLama.equalsIgnoreCase(detail);
            if (sama) {
                return true;
            }
        }
        return false;
    }

    private boolean konfirmasiSimpan(
            String tipe,
            double nominal,
            String tanggal,
            String keterangan,
            String detail) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle("Konfirmasi Penyimpanan");
        alert.setHeaderText("Simpan transaksi ini?");
        alert.setContentText(String.format(
                "%s | %s | Rp %,.0f | %s | %s",
                tipe, tanggal, nominal, detail, keterangan));

        Optional<ButtonType> hasil = alert.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

    private void perbaruiKategori(boolean pemasukan) {
        if (pemasukan) {
            cbKategori.getItems().setAll("Uang Saku", "Beasiswa", "Gaji", "Lainnya");
            cbKategori.setValue("Uang Saku");
        } else {
            cbKategori.getItems().setAll(
                    "Makanan", "Transportasi", "Kuliah", "Hiburan", "Lainnya");
            cbKategori.setValue("Makanan");
        }
    }

    private void resetForm() {
        txtNominal.clear();
        txtKeterangan.clear();
        dpTanggal.setValue(LocalDate.now());
        chkKonfirmasi.setSelected(false);
        rbPengeluaran.setSelected(true);
        perbaruiKategori(false);
    }

    private void setStatus(String pesan, String styleClass) {
        lblStatus.getStyleClass().setAll(styleClass);
        lblStatus.setText(pesan);
    }

    private void showAlert(
            AlertType type,
            String title,
            String header,
            String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}

package com.mycompany.pencatatan_keuangan_mahasiswa.view;

import java.io.IOException;
import java.net.URL;
import java.util.EnumMap;
import java.util.Map;
import com.mycompany.pencatatan_keuangan_mahasiswa.controller.AppSession;
import com.mycompany.pencatatan_keuangan_mahasiswa.controller.FormTambahTransaksiController;
import com.mycompany.pencatatan_keuangan_mahasiswa.model.Mahasiswa;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;

/**
 * Aplikasi Utama JavaFX (12 Halaman Terinterkoneksi) untuk Pencatatan Keuangan Mahasiswa.
 * Mengelola Stage, Scene, stylesheet CSS terpusat (style.css), Shell navigasi,
 * serta proteksi Route Guard untuk halaman terautentikasi (Halaman 3-12).
 *
 * @author novik
 */
public class KeuanganJavaFXApp extends Application {

    private final AppSession session = new AppSession();
    private Stage primaryStage;

    // Scene 1 (Auth: Login & Registrasi) dan Scene 2 (App Shell untuk Halaman 3-12)
    private Scene sceneAuth;
    private Scene sceneShell;

    private BorderPane shellRoot;
    private Label lblHeaderUser;
    private Label lblStatusBar;

    private final Map<AppSession.Page, Button> navButtons = new EnumMap<>(AppSession.Page.class);

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        session.initBackend();

        // Konfigurasi Stage: judul, ukuran minimum, ukuran awal, dan posisi tengah layar
        double lebar = 1160;
        double tinggi = 740;
        primaryStage.setTitle("Aplikasi Pencatatan Keuangan Mahasiswa - JavaFX");
        primaryStage.setMinWidth(1040);
        primaryStage.setMinHeight(680);
        primaryStage.setWidth(lebar);
        primaryStage.setHeight(tinggi);

        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
        primaryStage.setX(bounds.getMinX() + (bounds.getWidth() - lebar) / 2);
        primaryStage.setY(bounds.getMinY() + (bounds.getHeight() - tinggi) / 2);

        // Siapkan kedua Scene dan muat style.css dari src/main/resources
        this.sceneAuth = new Scene(new VBox());
        this.sceneShell = new Scene(buatAppShell());
        pasangStylesheet(sceneAuth);
        pasangStylesheet(sceneShell);

        // Mulai dari Halaman 1: Login Mahasiswa
        navigateTo(AppSession.Page.LOGIN);
        primaryStage.show();
    }

    private void pasangStylesheet(Scene scene) {
        URL cssUrl = KeuanganJavaFXApp.class.getResource(
                "/com/mycompany/pencatatan_keuangan_mahasiswa/style.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
    }

    /**
     * Membangun App Shell terpusat (Top Header, Left Sidebar, Center Content, Bottom Status Bar)
     * untuk halaman terautentikasi 3 sampai 12.
     */
    private BorderPane buatAppShell() {
        shellRoot = new BorderPane();

        // --- TOP HEADER ---
        HBox header = new HBox(14);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("top-header");

        VBox titleBox = new VBox(2);
        Label lblApp = new Label("Pencatatan Keuangan Mahasiswa");
        lblApp.getStyleClass().add("header-title");
        lblHeaderUser = new Label("Belum Login");
        lblHeaderUser.getStyleClass().add("header-user");
        titleBox.getChildren().addAll(lblApp, lblHeaderUser);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnQuickProfil = new Button("Profil");
        btnQuickProfil.getStyleClass().add("btn-outline");
        btnQuickProfil.setOnAction(e -> navigateTo(AppSession.Page.PROFIL));

        Button btnLogout = new Button("Logout");
        btnLogout.getStyleClass().add("btn-danger");
        btnLogout.setOnAction(e -> {
            session.logout();
            navigateTo(AppSession.Page.LOGIN);
        });

        header.getChildren().addAll(titleBox, spacer, btnQuickProfil, btnLogout);
        shellRoot.setTop(header);

        // --- LEFT SIDEBAR ---
        VBox sidebar = new VBox(4);
        sidebar.setPrefWidth(235);
        sidebar.setMinWidth(220);
        sidebar.getStyleClass().add("sidebar");

        sidebar.getChildren().addAll(
                sectionLabel("UTAMA"),
                navBtn("Dashboard Ringkasan", AppSession.Page.DASHBOARD),
                sectionLabel("TRANSAKSI"),
                navBtn("Tambah Transaksi", AppSession.Page.TAMBAH_TRANSAKSI),
                navBtn("Daftar & Riwayat", AppSession.Page.DAFTAR_TRANSAKSI),
                navBtn("Simulasi Association", AppSession.Page.SIMULASI_ASSOCIATION),
                sectionLabel("STATISTIK & LAPORAN"),
                navBtn("Statistik & Analisis", AppSession.Page.STATISTIK),
                navBtn("Cetak & Pratinjau Laporan", AppSession.Page.CETAK_LAPORAN),
                sectionLabel("PROFIL & SISTEM"),
                navBtn("Profil Mahasiswa Aktif", AppSession.Page.PROFIL),
                navBtn("Direktori Mahasiswa", AppSession.Page.DIREKTORI_MAHASISWA),
                navBtn("Manajemen File & Log", AppSession.Page.MANAJEMEN_FILE)
        );

        ScrollPane sideScroll = new ScrollPane(sidebar);
        sideScroll.setFitToWidth(true);
        sideScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sideScroll.setStyle("-fx-background-color: #FFFFFF; -fx-background: #FFFFFF;");
        shellRoot.setLeft(sideScroll);

        // --- BOTTOM STATUS BAR ---
        HBox statusBar = new HBox();
        statusBar.getStyleClass().add("status-bar");
        lblStatusBar = new Label("Siap.");
        lblStatusBar.getStyleClass().add("status-bar-text");
        statusBar.getChildren().add(lblStatusBar);
        shellRoot.setBottom(statusBar);

        return shellRoot;
    }

    private Label sectionLabel(String teks) {
        Label lbl = new Label(teks);
        lbl.getStyleClass().add("sidebar-section-label");
        return lbl;
    }

    private Button navBtn(String teks, AppSession.Page target) {
        Button btn = new Button(teks);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.getStyleClass().add("nav-button");
        btn.setOnAction(e -> navigateTo(target));
        navButtons.put(target, btn);
        return btn;
    }

    /**
     * Router terpusat dengan proteksi sesi:
     * Halaman 3-12 hanya dapat diakses jika session.isLoggedIn() == true.
     */
    public void navigateTo(AppSession.Page page) {
        // Proteksi Route Guard untuk Halaman 3-12
        if (page != AppSession.Page.LOGIN && page != AppSession.Page.REGISTRASI && !session.isLoggedIn()) {
            session.setStatusPesan("Akses ditolak: Silakan login terlebih dahulu.");
            page = AppSession.Page.LOGIN;
        }

        session.setHalamanAktif(page);

        if (page == AppSession.Page.LOGIN) {
            sceneAuth.setRoot((javafx.scene.Parent) AuthPages.buatHalamanLogin(session, this::navigateTo));
            primaryStage.setScene(sceneAuth);
            return;
        }

        if (page == AppSession.Page.REGISTRASI) {
            sceneAuth.setRoot((javafx.scene.Parent) AuthPages.buatHalamanRegistrasi(session, this::navigateTo));
            primaryStage.setScene(sceneAuth);
            return;
        }

        // Bangun konten halaman 3-12 yang terautentikasi
        Node konten;
        switch (page) {
            case DASHBOARD:
                konten = CorePages.buatHalamanDashboard(session, this::navigateTo);
                break;
            case TAMBAH_TRANSAKSI:
                konten = muatFormTambahTransaksiFXML();
                break;
            case DAFTAR_TRANSAKSI:
                konten = CorePages.buatHalamanDaftarTransaksi(session, this::navigateTo);
                break;
            case DETAIL_TRANSAKSI:
                konten = CorePages.buatHalamanDetailTransaksi(session, this::navigateTo);
                break;
            case STATISTIK:
                konten = FeaturePages.buatHalamanStatistik(session);
                break;
            case SIMULASI_ASSOCIATION:
                konten = FeaturePages.buatHalamanAssociation(session, this::refreshShellHeader);
                break;
            case PROFIL:
                konten = FeaturePages.buatHalamanProfil(session, this::navigateTo);
                break;
            case DIREKTORI_MAHASISWA:
                konten = FeaturePages.buatHalamanDirektori(session);
                break;
            case CETAK_LAPORAN:
                konten = FeaturePages.buatHalamanLaporan(session);
                break;
            case MANAJEMEN_FILE:
                konten = FeaturePages.buatHalamanManajemenFile(session, this::refreshShellHeader);
                break;
            default:
                konten = CorePages.buatHalamanDashboard(session, this::navigateTo);
                break;
        }

        ScrollPane contentScroll = new ScrollPane(konten);
        contentScroll.setFitToWidth(true);
        contentScroll.setFitToHeight(true);
        contentScroll.setStyle("-fx-background-color: #F8FAFC; -fx-background: #F8FAFC;");
        shellRoot.setCenter(contentScroll);
        primaryStage.setScene(sceneShell);

        // Highlight menu aktif di sidebar
        AppSession.Page highlightTarget = (page == AppSession.Page.DETAIL_TRANSAKSI)
                ? AppSession.Page.DAFTAR_TRANSAKSI
                : page;
        for (Map.Entry<AppSession.Page, Button> entry : navButtons.entrySet()) {
            entry.getValue().getStyleClass().setAll(
                    entry.getKey() == highlightTarget ? "nav-button-active" : "nav-button"
            );
        }

        refreshShellHeader();
    }

    private Node muatFormTambahTransaksiFXML() {
        try {
            URL fxmlUrl = getClass().getResource(
                    "/com/mycompany/pencatatan_keuangan_mahasiswa/FormTambahTransaksi.fxml");
            if (fxmlUrl == null) {
                throw new IOException("File FormTambahTransaksi.fxml tidak ditemukan.");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            FormTambahTransaksiController controller = loader.getController();
            if (controller == null) {
                throw new NullPointerException(
                        "Controller FormTambahTransaksi.fxml tidak tersedia.");
            }

            controller.setSession(session);
            controller.setNavigator(this::navigateTo);
            controller.setRefreshShell(this::refreshShellHeader);
            return root;
        } catch (IOException ex) {
            tampilkanKesalahanFXML(ex);
        } catch (NullPointerException ex) {
            tampilkanKesalahanFXML(ex);
        } catch (IllegalStateException ex) {
            tampilkanKesalahanFXML(ex);
        }
        return buatFallbackFXML();
    }

    private void tampilkanKesalahanFXML(Exception ex) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Gagal Memuat Formulir FXML");
        alert.setHeaderText("Formulir tidak dapat ditampilkan.");
        alert.setContentText(ex.getMessage());
        alert.showAndWait();
    }

    private Node buatFallbackFXML() {
        VBox fallback = new VBox(10);
        fallback.getStyleClass().add("page-container");
        Label error = new Label(
                "Formulir FXML gagal dimuat. Kembali ke dashboard atau coba lagi.");
        error.getStyleClass().add("badge-danger");
        fallback.getChildren().add(error);
        return fallback;
    }

    private void refreshShellHeader() {
        if (session.isLoggedIn()) {
            Mahasiswa u = session.getMahasiswaAktif();
            lblHeaderUser.setText(u.getNama() + " | NPM: " + u.getNpm() + " | Saldo Dompet: Rp "
                    + String.format("%,.0f", u.getDompet().getSaldo()));
        } else {
            lblHeaderUser.setText("Belum Login");
        }
        lblStatusBar.setText("Status: " + session.getStatusPesan());
    }

    public static void main(String[] args) {
        launch(args);
    }
}

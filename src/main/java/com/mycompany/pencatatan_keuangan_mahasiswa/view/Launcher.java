package com.mycompany.pencatatan_keuangan_mahasiswa.view;

import javafx.application.Application;

/**
 * Class Launcher terpisah untuk menjalankan aplikasi JavaFX.
 * Memudahkan eksekusi dari IDE NetBeans, Maven, maupun command line
 * tanpa kendala modul JavaFX pada main class.
 *
 * @author novik
 */
public class Launcher {

    public static void main(String[] args) {
        Application.launch(KeuanganJavaFXApp.class, args);
    }
}

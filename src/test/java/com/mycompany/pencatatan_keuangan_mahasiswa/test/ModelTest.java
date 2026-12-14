package com.mycompany.pencatatan_keuangan_mahasiswa.test;

import com.mycompany.pencatatan_keuangan_mahasiswa.model.KeuanganException;
import com.mycompany.pencatatan_keuangan_mahasiswa.model.KeuanganModel;
import com.mycompany.pencatatan_keuangan_mahasiswa.model.Mahasiswa;
import com.mycompany.pencatatan_keuangan_mahasiswa.model.Pemasukan;
import com.mycompany.pencatatan_keuangan_mahasiswa.model.Pengeluaran;
import com.mycompany.pencatatan_keuangan_mahasiswa.model.Transaksi;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Pengujian terisolasi lapisan Model tanpa membuka GUI.
 */
public class ModelTest {

    private static final String NPM = "TEST-001";

    public static void main(String[] args) throws Exception {
        positiveTest();
        negativeTest();
        encapsulationTest();
        fileIoIntegrationTest();
        System.out.println("ModelTest: semua pengujian berhasil.");
    }

    private static void positiveTest() throws Exception {
        KeuanganModel model = new KeuanganModel();
        model.tambahMahasiswa(new Mahasiswa(NPM, "Mahasiswa Test", "Informatika"));

        model.tambahTransaksi(new Pemasukan(
                1, "2026-12-14", 100000, "Uang Saku", "Uang Saku", NPM));

        assert model.getDaftarTransaksi().size() == 1;
        assert model.generateNextIdForMahasiswa(NPM) == 2;
        assert model.getTransaksiMilik(NPM).get(0).getId() == 1;
    }

    private static void negativeTest() throws Exception {
        KeuanganModel model = new KeuanganModel();
        model.tambahMahasiswa(new Mahasiswa(NPM, "Mahasiswa Test", "Informatika"));

        assertThrows(KeuanganException.class, () ->
                model.tambahTransaksi(new Pemasukan(
                        1, "2026-12-14", -50, "Nominal Salah",
                        "Uang Saku", NPM)));

        model.tambahTransaksi(new Pengeluaran(
                1, "2026-12-14", 5000, "Makan", "Makanan", NPM));
        assertThrows(KeuanganException.class, () ->
                model.tambahTransaksi(new Pemasukan(
                        1, "2026-12-14", 10000, "Duplikat ID",
                        "Uang Saku", NPM)));
    }

    private static void encapsulationTest() throws Exception {
        KeuanganModel model = new KeuanganModel();
        model.tambahMahasiswa(new Mahasiswa(NPM, "Mahasiswa Test", "Informatika"));
        model.tambahTransaksi(new Pemasukan(
                1, "2026-12-14", 100000, "Uang Saku",
                "Uang Saku", NPM));

        assertThrows(UnsupportedOperationException.class, () ->
                model.getDaftarTransaksi().add(new Pemasukan(
                        2, "2026-12-14", 1000, "Tambah",
                        "Uang Saku", NPM)));
        assertThrows(UnsupportedOperationException.class, () ->
                model.getDataMahasiswa().put(
                        "TEST-002", new Mahasiswa(
                                "TEST-002", "Mahasiswa Dua", "Informatika")));
    }

    private static void fileIoIntegrationTest() throws Exception {
        Path dir = Files.createTempDirectory("keuangan-model-test");
        Path transaksi = dir.resolve("transaksi.dat");
        Path mahasiswa = dir.resolve("mahasiswa.dat");
        Path dompet = dir.resolve("dompet.dat");

        KeuanganModel source = new KeuanganModel();
        source.tambahMahasiswa(new Mahasiswa(
                NPM, "Mahasiswa Test", "Informatika"));
        source.tambahTransaksi(new Pemasukan(
                1, "2026-12-14", 125000, "Uang Saku",
                "Uang Saku", NPM));
        source.simpanKeFile(transaksi, mahasiswa, dompet);

        KeuanganModel loaded = new KeuanganModel();
        loaded.muatDariFile(transaksi, mahasiswa, dompet);

        assert loaded.getDataMahasiswa().containsKey(NPM);
        assert loaded.getDaftarTransaksi().size() == 1;
        assert loaded.getDaftarTransaksi().get(0).getId() == 1;
        assert loaded.getDaftarTransaksi().get(0).getNominal() == 125000;
    }

    private static <E extends Throwable> void assertThrows(
            Class<E> expected,
            ThrowingRunnable action) {
        try {
            action.run();
        } catch (Throwable caught) {
            assert expected.isInstance(caught)
                    : "Diharapkan " + expected.getSimpleName()
                    + ", tetapi diterima " + caught.getClass().getSimpleName();
            return;
        }
        assert false : "Diharapkan exception " + expected.getSimpleName();
    }

    @FunctionalInterface
    private interface ThrowingRunnable {
        void run() throws Throwable;
    }
}

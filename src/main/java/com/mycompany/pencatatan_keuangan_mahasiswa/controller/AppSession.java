package com.mycompany.pencatatan_keuangan_mahasiswa.controller;

import com.mycompany.pencatatan_keuangan_mahasiswa.logic.Dompet;
import com.mycompany.pencatatan_keuangan_mahasiswa.logic.FileManager;
import com.mycompany.pencatatan_keuangan_mahasiswa.logic.KeuanganException;
import com.mycompany.pencatatan_keuangan_mahasiswa.logic.Mahasiswa;
import com.mycompany.pencatatan_keuangan_mahasiswa.logic.Pemasukan;
import com.mycompany.pencatatan_keuangan_mahasiswa.logic.Pencatatan_keuangan_mahasiswa;
import com.mycompany.pencatatan_keuangan_mahasiswa.logic.Pengeluaran;
import com.mycompany.pencatatan_keuangan_mahasiswa.logic.Transaksi;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

/**
 * State & Session Controller terpusat untuk aplikasi JavaFX 12 halaman.
 * Memegang sesi mahasiswaAktif (currentUser), transaksiTerpilih untuk halaman Detail,
 * serta menjembatani seluruh operasi ke dataMahasiswa, daftarTransaksi, dompet,
 * TransaksiAssociation, dan FileManager.
 *
 * @author novik
 */
public class AppSession {

    public enum Page {
        LOGIN,
        REGISTRASI,
        DASHBOARD,
        TAMBAH_TRANSAKSI,
        DAFTAR_TRANSAKSI,
        DETAIL_TRANSAKSI,
        STATISTIK,
        SIMULASI_ASSOCIATION,
        PROFIL,
        DIREKTORI_MAHASISWA,
        CETAK_LAPORAN,
        MANAJEMEN_FILE
    }

    private Mahasiswa mahasiswaAktif;
    private Transaksi transaksiTerpilih;
    private Integer transaksiTerpilihId;
    private Page halamanAktif = Page.LOGIN;
    private String statusPesan = "Belum Login";

    public void initBackend() {
        Pencatatan_keuangan_mahasiswa.inisialisasiDataAwal();
        FileManager.tulisLog("Aplikasi GUI JavaFX (12 Halaman) dimulai.");
    }

    // =========================================================================
    // SESSION & AUTHENTICATION
    // =========================================================================

    public boolean isLoggedIn() {
        return mahasiswaAktif != null;
    }

    public Mahasiswa getMahasiswaAktif() {
        return mahasiswaAktif;
    }

    public Transaksi getTransaksiTerpilih() {
        return transaksiTerpilih;
    }

    public Integer getTransaksiTerpilihId() {
        return transaksiTerpilihId;
    }

    public void setTransaksiTerpilih(Transaksi transaksiTerpilih) {
        if (transaksiTerpilih != null
                && (!isLoggedIn()
                || !transaksiTerpilih.milikMahasiswa(mahasiswaAktif.getNpm()))) {
            this.transaksiTerpilih = null;
            this.transaksiTerpilihId = null;
            this.statusPesan = "Transaksi pilihan tidak milik mahasiswa aktif.";
            return;
        }
        this.transaksiTerpilih = transaksiTerpilih;
        this.transaksiTerpilihId = transaksiTerpilih != null
                ? transaksiTerpilih.getId()
                : null;
    }

    public Page getHalamanAktif() {
        return halamanAktif;
    }

    public void setHalamanAktif(Page halamanAktif) {
        this.halamanAktif = halamanAktif;
    }

    public String getStatusPesan() {
        return statusPesan;
    }

    public void setStatusPesan(String statusPesan) {
        this.statusPesan = statusPesan;
    }

    public void login(String npm, String password) throws KeuanganException {
        Pencatatan_keuangan_mahasiswa.validasiString("NPM", npm);
        Pencatatan_keuangan_mahasiswa.validasiString("Password", password);

        String npmClean = npm.trim();
        HashMap<String, Mahasiswa> map = Pencatatan_keuangan_mahasiswa.dataMahasiswa;
        if (!map.containsKey(npmClean)) {
            throw new KeuanganException("NPM [" + npmClean + "] belum terdaftar!");
        }

        Mahasiswa mhs = map.get(npmClean);
        if (!mhs.cocokPassword(password)) {
            throw new KeuanganException("Password salah! (Default akun lama: 1234)");
        }

        this.mahasiswaAktif = mhs;
        this.transaksiTerpilih = null;
        this.transaksiTerpilihId = null;
        this.statusPesan = "Login aktif: " + mhs.getNama() + " (" + mhs.getNpm() + ")";
        Pencatatan_keuangan_mahasiswa.dompet.setSaldo(mhs.getDompet().getSaldo());
        FileManager.tulisLog("LOGIN GUI: " + mhs.getNama() + " (NPM=" + mhs.getNpm() + ")");
    }

    public void register(String npm, String nama, String jurusan, String password, String konfirmasi)
            throws KeuanganException {
        Pencatatan_keuangan_mahasiswa.validasiString("NPM", npm);
        Pencatatan_keuangan_mahasiswa.validasiString("Nama Lengkap", nama);
        Pencatatan_keuangan_mahasiswa.validasiString("Jurusan", jurusan);
        Pencatatan_keuangan_mahasiswa.validasiString("Password", password);
        Pencatatan_keuangan_mahasiswa.validasiString("Konfirmasi Password", konfirmasi);

        String npmClean = npm.trim();
        if (Pencatatan_keuangan_mahasiswa.dataMahasiswa.containsKey(npmClean)) {
            throw new KeuanganException("NPM [" + npmClean + "] sudah terdaftar! Gunakan NPM lain.");
        }
        if (password.trim().length() < 4) {
            throw new KeuanganException("Password minimal harus 4 karakter!");
        }
        if (!password.trim().equals(konfirmasi.trim())) {
            throw new KeuanganException("Password dan Konfirmasi Password tidak sama!");
        }

        Mahasiswa baru = new Mahasiswa(npmClean, nama.trim(), jurusan.trim(), password.trim());
        Pencatatan_keuangan_mahasiswa.dataMahasiswa.put(npmClean, baru);

        // Auto-save ke file .ser & tulis log
        FileManager.simpanMahasiswa(Pencatatan_keuangan_mahasiswa.dataMahasiswa);
        FileManager.tulisLog("REGISTRASI GUI: Akun baru " + baru.getNama() + " (NPM=" + npmClean + ")");
        this.statusPesan = "Registrasi berhasil untuk " + baru.getNama() + ". Silakan login.";
    }

    public void logout() {
        if (mahasiswaAktif != null) {
            FileManager.tulisLog("LOGOUT GUI: " + mahasiswaAktif.getNama() + " (" + mahasiswaAktif.getNpm() + ")");
        }
        this.mahasiswaAktif = null;
        this.transaksiTerpilih = null;
        this.transaksiTerpilihId = null;
        this.halamanAktif = Page.LOGIN;
        this.statusPesan = "Sesi diakhiri (Belum Login).";
    }

    public void gantiPassword(String passwordLama, String passwordBaru, String konfirmasi)
            throws KeuanganException {
        if (!isLoggedIn()) {
            throw new KeuanganException("Tidak ada sesi login aktif.");
        }
        Pencatatan_keuangan_mahasiswa.validasiString("Password Lama", passwordLama);
        Pencatatan_keuangan_mahasiswa.validasiString("Password Baru", passwordBaru);
        Pencatatan_keuangan_mahasiswa.validasiString("Konfirmasi Password Baru", konfirmasi);

        if (!mahasiswaAktif.cocokPassword(passwordLama)) {
            throw new KeuanganException("Password lama tidak sesuai!");
        }
        if (passwordBaru.trim().length() < 4) {
            throw new KeuanganException("Password baru minimal 4 karakter!");
        }
        if (!passwordBaru.trim().equals(konfirmasi.trim())) {
            throw new KeuanganException("Konfirmasi password baru tidak cocok!");
        }

        mahasiswaAktif.setPassword(passwordBaru);
        FileManager.simpanMahasiswa(Pencatatan_keuangan_mahasiswa.dataMahasiswa);
        FileManager.tulisLog("PROFIL GUI: Ganti password oleh NPM=" + mahasiswaAktif.getNpm());
        this.statusPesan = "Password akun berhasil diperbarui & disimpan.";
    }

    // =========================================================================
    // DATA & TRANSAKSI KHUSUS USER LOGIN
    // =========================================================================

    public ArrayList<Transaksi> getTransaksiUserAktif() {
        if (!isLoggedIn()) {
            return new ArrayList<>();
        }
        return Pencatatan_keuangan_mahasiswa.getTransaksiMilik(mahasiswaAktif.getNpm());
    }

    public double getTotalPemasukanUser() {
        double total = 0;
        for (Transaksi t : getTransaksiUserAktif()) {
            if (t instanceof Pemasukan && t.isSudahDiproses()) {
                total += t.getNominal();
            }
        }
        return total;
    }

    public double getTotalPengeluaranUser() {
        double total = 0;
        for (Transaksi t : getTransaksiUserAktif()) {
            if (t instanceof Pengeluaran && t.isSudahDiproses()) {
                total += t.getNominal();
            }
        }
        return total;
    }

    public double getSaldoDompetUser() {
        return isLoggedIn() ? mahasiswaAktif.getDompet().getSaldo() : 0.0;
    }

    public double getSaldoAwalDompetUser() {
        return isLoggedIn() ? mahasiswaAktif.getDompet().getSaldoAwal() : 0.0;
    }

    public boolean isSaldoAwalDompetDidefinisikan() {
        return isLoggedIn() && mahasiswaAktif.getDompet().isSaldoAwalDidefinisikan();
    }

    public double getTotalPemasukanTercatatUser() {
        double total = 0;
        for (Transaksi t : getTransaksiUserAktif()) {
            if (t instanceof Pemasukan) {
                total += t.getNominal();
            }
        }
        return total;
    }

    public double getTotalPengeluaranTercatatUser() {
        double total = 0;
        for (Transaksi t : getTransaksiUserAktif()) {
            if (t instanceof Pengeluaran) {
                total += t.getNominal();
            }
        }
        return total;
    }

    public Transaksi tambahTransaksi(String tipe, String tanggal, double nominal, String keterangan, String detail)
            throws KeuanganException {
        if (!isLoggedIn()) {
            throw new KeuanganException("Silakan login terlebih dahulu sebelum menambah transaksi.");
        }
        Pencatatan_keuangan_mahasiswa.validasiString("Tanggal", tanggal);
        Pencatatan_keuangan_mahasiswa.validasiNominal(nominal);
        Pencatatan_keuangan_mahasiswa.validasiString("Keterangan", keterangan);
        Pencatatan_keuangan_mahasiswa.validasiString("Kategori / Sumber", detail);

        int idBaru = Pencatatan_keuangan_mahasiswa.generateNextIdForMahasiswa(
                mahasiswaAktif.getNpm());
        Transaksi tx;
        if ("Pemasukan".equalsIgnoreCase(tipe)) {
            tx = new Pemasukan(idBaru, tanggal.trim(), nominal, keterangan.trim(), detail.trim(), mahasiswaAktif.getNpm());
        } else {
            tx = new Pengeluaran(idBaru, tanggal.trim(), nominal, keterangan.trim(), detail.trim(), mahasiswaAktif.getNpm());
        }

        tx.prosesSpesifik();
        Pencatatan_keuangan_mahasiswa.daftarTransaksi.add(tx);
        FileManager.simpanTransaksi(Pencatatan_keuangan_mahasiswa.daftarTransaksi);
        FileManager.tulisLog("GUI TAMBAH " + tipe.toUpperCase() + ": ID=" + idBaru + ", NPM="
                + mahasiswaAktif.getNpm() + ", Rp" + String.format("%,.0f", nominal));

        this.statusPesan = "Transaksi ID " + idBaru + " berhasil disimpan ke .ser.";
        return tx;
    }

    public String jalankanAssociation(Transaksi tx) throws KeuanganException {
        if (!isLoggedIn()) {
            throw new KeuanganException("Silakan login terlebih dahulu.");
        }
        double saldoSebelum = mahasiswaAktif.getDompet().getSaldo();
        TransaksiAssociation.prosesAssociation(mahasiswaAktif, tx);
        double saldoSesudah = mahasiswaAktif.getDompet().getSaldo();

        FileManager.simpanSemuaData(
                Pencatatan_keuangan_mahasiswa.daftarTransaksi,
                Pencatatan_keuangan_mahasiswa.dataMahasiswa,
                mahasiswaAktif.getDompet()
        );
        FileManager.tulisLog("GUI ASSOCIATION: " + mahasiswaAktif.getNama() + " (NPM="
                + mahasiswaAktif.getNpm() + ") -> Transaksi ID=" + tx.getId());

        this.statusPesan = "Association sukses! Saldo dompet sekarang Rp " + String.format("%,.0f", saldoSesudah);
        return String.format(
                "[ASSOCIATION BERHASIL]\nMahasiswa : %s (NPM: %s)\nTransaksi : ID %d - %s (Rp %,.0f)\nSaldo Dompet: Rp %,.0f -> Rp %,.0f",
                mahasiswaAktif.getNama(), mahasiswaAktif.getNpm(), tx.getId(), tx.getKeterangan(),
                tx.getNominal(), saldoSebelum, saldoSesudah
        );
    }

    // =========================================================================
    // MANAJEMEN FILE, LAPORAN & DIREKTORI
    // =========================================================================

    public void simpanSemuaManual() {
        Dompet d = isLoggedIn() ? mahasiswaAktif.getDompet() : Pencatatan_keuangan_mahasiswa.dompet;
        FileManager.simpanSemuaData(
                Pencatatan_keuangan_mahasiswa.daftarTransaksi,
                Pencatatan_keuangan_mahasiswa.dataMahasiswa,
                d
        );
        this.statusPesan = "Semua data (.ser) berhasil disimpan secara manual.";
    }

    public String muatUlangManual() {
        ArrayList<Transaksi> txList = FileManager.muatTransaksi();
        HashMap<String, Mahasiswa> mhsMap = FileManager.muatMahasiswa();
        Dompet d = FileManager.muatDompet();

        if (txList != null) {
            Pencatatan_keuangan_mahasiswa.daftarTransaksi = txList;
        }
        if (mhsMap != null) {
            Pencatatan_keuangan_mahasiswa.dataMahasiswa = mhsMap;
        }
        if (d != null) {
            Pencatatan_keuangan_mahasiswa.dompet = d;
        }
        Pencatatan_keuangan_mahasiswa.migrasiDataLama();

        if (isLoggedIn()) {
            Mahasiswa updated = Pencatatan_keuangan_mahasiswa.dataMahasiswa.get(mahasiswaAktif.getNpm());
            if (updated != null) {
                mahasiswaAktif = updated;
            }
        }
        FileManager.tulisLog("GUI: Muat ulang data dari file .ser.");
        this.statusPesan = "Data berhasil dimuat ulang dari file .ser.";
        return "Muat ulang selesai: " + Pencatatan_keuangan_mahasiswa.daftarTransaksi.size()
                + " transaksi, " + Pencatatan_keuangan_mahasiswa.dataMahasiswa.size() + " mahasiswa.";
    }

    public String bacaIsiLogText() {
        File file = new File("log_aktivitas.txt");
        if (!file.exists()) {
            return "[INFO] File log_aktivitas.txt belum ada.";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner sc = new Scanner(file)) {
            int i = 1;
            while (sc.hasNextLine()) {
                sb.append(i++).append(". ").append(sc.nextLine()).append("\n");
            }
        } catch (IOException e) {
            return "[ERROR] Gagal membaca log: " + e.getMessage();
        }
        return sb.length() == 0 ? "[INFO] Log masih kosong." : sb.toString();
    }

    public String eksporLaporanKeFile(String namaFile, String isiLaporan) throws KeuanganException {
        try (FileWriter fw = new FileWriter(namaFile, false)) {
            fw.write(isiLaporan);
            FileManager.tulisLog("EKSPOR LAPORAN: " + namaFile + " oleh NPM="
                    + (isLoggedIn() ? mahasiswaAktif.getNpm() : "-"));
            this.statusPesan = "Laporan berhasil diekspor ke " + namaFile;
            return namaFile;
        } catch (IOException e) {
            throw new KeuanganException("Gagal mengekspor laporan: " + e.getMessage());
        }
    }
}

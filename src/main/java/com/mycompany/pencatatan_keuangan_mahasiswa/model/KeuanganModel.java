package com.mycompany.pencatatan_keuangan_mahasiswa.model;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Facade model tunggal untuk data mahasiswa, transaksi, dompet, validasi,
 * integritas ID, serta persistensi.
 */
public class KeuanganModel {

    public static final String DEFAULT_NPM = "2517051026";
    public static final String DEFAULT_PASSWORD = "1234";
    public static final double MINIMAL_NOMINAL = 0.0;

    private static final KeuanganModel INSTANCE = new KeuanganModel();

    private final ArrayList<Transaksi> daftarTransaksi;
    private final HashMap<String, Mahasiswa> dataMahasiswa;
    private Dompet dompet;

    /**
     * Membuat model kosong untuk pengujian atau penggunaan terisolasi.
     */
    public KeuanganModel() {
        this(new ArrayList<>(), new HashMap<>(), new Dompet());
    }

    /**
     * Membuat model dengan data awal yang diberikan.
     *
     * @param daftarTransaksi daftar transaksi awal
     * @param dataMahasiswa map mahasiswa awal
     * @param dompet dompet sistem
     */
    public KeuanganModel(
            ArrayList<Transaksi> daftarTransaksi,
            HashMap<String, Mahasiswa> dataMahasiswa,
            Dompet dompet) {
        this.daftarTransaksi = daftarTransaksi != null
                ? daftarTransaksi
                : new ArrayList<>();
        this.dataMahasiswa = dataMahasiswa != null
                ? dataMahasiswa
                : new HashMap<>();
        this.dompet = dompet != null ? dompet : new Dompet();
    }

    /**
     * Mengembalikan instance model aplikasi tunggal.
     *
     * @return instance model global
     */
    public static KeuanganModel getInstance() {
        return INSTANCE;
    }

    /**
     * Mengembalikan daftar transaksi secara read-only.
     *
     * @return daftar transaksi tidak dapat dimodifikasi oleh caller
     */
    public List<Transaksi> getDaftarTransaksi() {
        return Collections.unmodifiableList(daftarTransaksi);
    }

    /**
     * Mengembalikan map mahasiswa secara read-only.
     *
     * @return map mahasiswa tidak dapat dimodifikasi oleh caller
     */
    public Map<String, Mahasiswa> getDataMahasiswa() {
        return Collections.unmodifiableMap(dataMahasiswa);
    }

    /**
     * Mengembalikan dompet sistem.
     *
     * @return dompet sistem
     */
    public Dompet getDompet() {
        return dompet;
    }

    /**
     * Mengganti seluruh state model dari hasil deserialisasi.
     *
     * @param transaksi daftar transaksi
     * @param mahasiswa map mahasiswa
     * @param dompetBaru dompet sistem
     */
    public void replaceState(
            ArrayList<Transaksi> transaksi,
            HashMap<String, Mahasiswa> mahasiswa,
            Dompet dompetBaru) {
        daftarTransaksi.clear();
        dataMahasiswa.clear();
        if (transaksi != null) {
            daftarTransaksi.addAll(transaksi);
        }
        if (mahasiswa != null) {
            dataMahasiswa.putAll(mahasiswa);
        }
        dompet = dompetBaru != null ? dompetBaru : new Dompet();
    }

    /**
     * Mengganti daftar transaksi.
     *
     * @param transaksi daftar transaksi baru
     */
    public void replaceTransaksi(ArrayList<Transaksi> transaksi) {
        daftarTransaksi.clear();
        if (transaksi != null) {
            daftarTransaksi.addAll(transaksi);
        }
    }

    /**
     * Mengganti map mahasiswa.
     *
     * @param mahasiswa map mahasiswa baru
     */
    public void replaceMahasiswa(HashMap<String, Mahasiswa> mahasiswa) {
        dataMahasiswa.clear();
        if (mahasiswa != null) {
            dataMahasiswa.putAll(mahasiswa);
        }
    }

    /**
     * Mengganti dompet sistem.
     *
     * @param dompetBaru dompet baru
     */
    public void replaceDompet(Dompet dompetBaru) {
        dompet = dompetBaru != null ? dompetBaru : new Dompet();
    }

    /**
     * Mengambil mahasiswa berdasarkan NPM.
     *
     * @param npm NPM mahasiswa
     * @return mahasiswa atau null
     */
    public Mahasiswa getMahasiswa(String npm) {
        return dataMahasiswa.get(npm);
    }

    /**
     * Menambahkan mahasiswa baru dengan validasi NPM unik.
     *
     * @param mahasiswa mahasiswa yang akan ditambahkan
     * @throws KeuanganException jika NPM kosong atau sudah digunakan
     */
    public void tambahMahasiswa(Mahasiswa mahasiswa) throws KeuanganException {
        if (mahasiswa == null) {
            throw new KeuanganException("Data mahasiswa tidak boleh kosong.");
        }
        validasiString("NPM", mahasiswa.getNpm());
        if (dataMahasiswa.containsKey(mahasiswa.getNpm())) {
            throw new KeuanganException(
                    "NPM [" + mahasiswa.getNpm() + "] sudah terdaftar.");
        }
        dataMahasiswa.put(mahasiswa.getNpm(), mahasiswa);
    }

    /**
     * Menambahkan transaksi dengan validasi domain dan integritas ID.
     *
     * @param transaksi transaksi yang akan ditambahkan
     * @throws KeuanganException jika transaksi tidak valid atau ID duplikat
     */
    public void tambahTransaksi(Transaksi transaksi) throws KeuanganException {
        if (transaksi == null) {
            throw new KeuanganException("Transaksi tidak boleh kosong.");
        }
        validasiString("NPM pemilik", transaksi.getPemilikNpm());
        validasiString("Keterangan", transaksi.getKeterangan());
        validasiNominal(transaksi.getNominal());
        if (transaksi instanceof ValidasiTransaksi
                && !((ValidasiTransaksi) transaksi).validasiNominalData()) {
            throw new KeuanganException(
                    "Validasi domain transaksi gagal.");
        }
        if (!dataMahasiswa.containsKey(transaksi.getPemilikNpm())) {
            throw new KeuanganException(
                    "Mahasiswa pemilik transaksi belum terdaftar.");
        }
        if (transaksi.getId() <= 0) {
            throw new KeuanganException("ID transaksi harus lebih dari 0.");
        }
        for (Transaksi tersimpan : daftarTransaksi) {
            if (tersimpan.milikMahasiswa(transaksi.getPemilikNpm())
                    && tersimpan.getId() == transaksi.getId()) {
                throw new KeuanganException(
                        "ID transaksi " + transaksi.getId()
                                + " sudah digunakan oleh mahasiswa "
                                + transaksi.getPemilikNpm() + ".");
            }
            if (adalahDuplikat(tersimpan, transaksi)) {
                throw new KeuanganException(
                                "Data transaksi duplikat ditemukan. "
                                        + "Periksa tanggal, nominal, keterangan, dan kategori.");
            }
        }
        daftarTransaksi.add(transaksi);
    }

    /**
     * Menghasilkan ID berikutnya untuk satu mahasiswa.
     *
     * @param npm NPM pemilik
     * @return maksimum ID milik NPM ditambah satu
     * @throws KeuanganException jika NPM kosong
     */
    public int generateNextIdForMahasiswa(String npm) throws KeuanganException {
        validasiString("NPM pemilik transaksi", npm);
        int maxId = 0;
        for (Transaksi transaksi : daftarTransaksi) {
            if (transaksi.milikMahasiswa(npm)) {
                maxId = Math.max(maxId, transaksi.getId());
            }
        }
        return maxId + 1;
    }

    /**
     * Mengembalikan transaksi milik NPM sebagai daftar read-only.
     *
     * @param npm NPM pemilik
     * @return daftar transaksi milik NPM
     */
    public List<Transaksi> getTransaksiMilik(String npm) {
        ArrayList<Transaksi> hasil = new ArrayList<>();
        if (npm == null) {
            return Collections.unmodifiableList(hasil);
        }
        for (Transaksi transaksi : daftarTransaksi) {
            if (transaksi.milikMahasiswa(npm)) {
                hasil.add(transaksi);
            }
        }
        return Collections.unmodifiableList(hasil);
    }

    /**
     * Menormalisasi ID transaksi menjadi urutan 1..n per mahasiswa.
     *
     * @return jumlah ID yang diubah
     */
    public int normalisasiIdTransaksiPerMahasiswa() {
        HashMap<String, Integer> nextIdPerNpm = new HashMap<>();
        int jumlahDiubah = 0;
        for (Transaksi transaksi : daftarTransaksi) {
            String npm = transaksi.getPemilikNpm();
            if (npm == null || npm.trim().isEmpty()) {
                continue;
            }
            int idBaru = nextIdPerNpm.getOrDefault(npm, 0) + 1;
            if (transaksi.getId() != idBaru) {
                transaksi.setId(idBaru);
                jumlahDiubah++;
            }
            nextIdPerNpm.put(npm, idBaru);
        }
        return jumlahDiubah;
    }

    private boolean adalahDuplikat(
            Transaksi tersimpan,
            Transaksi baru) {
        boolean tipeSama = (tersimpan instanceof Pemasukan
                && baru instanceof Pemasukan)
                || (tersimpan instanceof Pengeluaran
                && baru instanceof Pengeluaran);
        if (!tipeSama) {
            return false;
        }
        String detailTersimpan = tersimpan instanceof Pemasukan
                ? ((Pemasukan) tersimpan).getSumber()
                : ((Pengeluaran) tersimpan).getKategori();
        String detailBaru = baru instanceof Pemasukan
                ? ((Pemasukan) baru).getSumber()
                : ((Pengeluaran) baru).getKategori();
        return tersimpan.getTanggal().equals(baru.getTanggal())
                && Math.abs(tersimpan.getNominal() - baru.getNominal()) < 0.005
                && tersimpan.getKeterangan().equalsIgnoreCase(
                        baru.getKeterangan())
                && detailTersimpan.equalsIgnoreCase(detailBaru);
    }

    /**
     * Memvalidasi teks wajib.
     *
     * @param namaField nama field
     * @param nilai nilai input
     * @throws KeuanganException jika nilai kosong
     */
    public void validasiString(String namaField, String nilai)
            throws KeuanganException {
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new KeuanganException(
                    "Field [" + namaField + "] tidak boleh kosong!");
        }
    }

    /**
     * Memvalidasi nominal positif.
     *
     * @param nominal nominal transaksi
     * @throws KeuanganException jika nominal tidak positif
     */
    public void validasiNominal(double nominal) throws KeuanganException {
        if (nominal <= MINIMAL_NOMINAL) {
            throw new KeuanganException(
                    "Nominal harus lebih dari 0! Nominal yang dimasukkan: Rp"
                            + nominal);
        }
    }

    /**
     * Memuat data dari tiga file persistensi.
     *
     * @param pathTransaksi path file transaksi
     * @param pathMahasiswa path file mahasiswa
     * @param pathDompet path file dompet
     * @throws IOException jika file tidak dapat dibaca
     * @throws ClassNotFoundException jika class serialized tidak ditemukan
     */
    public void muatDariFile(
            Path pathTransaksi,
            Path pathMahasiswa,
            Path pathDompet)
            throws IOException, ClassNotFoundException {
        ArrayList<Transaksi> transaksi = FileManager.muatTransaksiOrThrow(pathTransaksi);
        HashMap<String, Mahasiswa> mahasiswa =
                FileManager.muatMahasiswaOrThrow(pathMahasiswa);
        Dompet dompetBaru = FileManager.muatDompetOrThrow(pathDompet);
        replaceState(transaksi, mahasiswa, dompetBaru);
    }

    /**
     * Menyimpan state model ke tiga file persistensi.
     *
     * @param pathTransaksi path file transaksi
     * @param pathMahasiswa path file mahasiswa
     * @param pathDompet path file dompet
     * @throws IOException jika file tidak dapat ditulis
     */
    public void simpanKeFile(
            Path pathTransaksi,
            Path pathMahasiswa,
            Path pathDompet) throws IOException {
        FileManager.simpanTransaksiOrThrow(pathTransaksi, daftarTransaksi);
        FileManager.simpanMahasiswaOrThrow(pathMahasiswa, dataMahasiswa);
        FileManager.simpanDompetOrThrow(pathDompet, dompet);
    }
}

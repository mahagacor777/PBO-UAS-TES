package com.mycompany.pencatatan_keuangan_mahasiswa.controller;

import com.mycompany.pencatatan_keuangan_mahasiswa.model.CetakLaporan;
import com.mycompany.pencatatan_keuangan_mahasiswa.model.Dompet;
import com.mycompany.pencatatan_keuangan_mahasiswa.model.FileManager;
import com.mycompany.pencatatan_keuangan_mahasiswa.model.KeuanganException;
import com.mycompany.pencatatan_keuangan_mahasiswa.model.KeuanganModel;
import com.mycompany.pencatatan_keuangan_mahasiswa.model.Mahasiswa;
import com.mycompany.pencatatan_keuangan_mahasiswa.model.Pemasukan;
import com.mycompany.pencatatan_keuangan_mahasiswa.model.Pengeluaran;
import com.mycompany.pencatatan_keuangan_mahasiswa.model.TransaksiAssociation;
import com.mycompany.pencatatan_keuangan_mahasiswa.model.Transaksi;
import com.mycompany.pencatatan_keuangan_mahasiswa.model.ValidasiTransaksi;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * CLASS UTAMA - APLIKASI PENCATATAN KEUANGAN MAHASISWA
 *
 * Implementasi Konsep:
 * 1. Exception Handling:
 *    - Custom Exception: KeuanganException
 *    - throw & throws untuk validasi input dan pencarian data
 *    - try-catch-finally untuk menangani error (InputMismatchException, KeuanganException)
 * 2. Collection Framework:
 *    - ArrayList<Transaksi>: penyimpanan dinamis objek transaksi (.add, .get, .size, .isEmpty)
 *    - HashMap<String, Mahasiswa>: penyimpanan data mahasiswa/pengguna berbasis Key-Value (.put, .containsKey, .get)
 * 3. File I/O, Stream, Serialization & Deserialization:
 *    - File I/O Teks: FileWriter (tulis log .txt), File + Scanner (baca log .txt)
 *    - Serialization: ObjectOutputStream + FileOutputStream (.writeObject()) -> simpan ke .ser
 *    - Deserialization: ObjectInputStream + FileInputStream (.readObject()) -> muat dari .ser
 *    - Data bertahan (persist) antar sesi program melalui file .ser
 * 4. Tampilan CLI interaktif dan rapi
 */
public class Pencatatan_keuangan_mahasiswa {

    public static final KeuanganModel MODEL = KeuanganModel.getInstance();

    // Aggregation: collections managed here
    static Scanner input = new Scanner(System.in);

    // Konteks user yang sedang aktif login (mode CLI)
    static Mahasiswa mahasiswaLogin = null;

    /**
     * Menjalankan menu CLI Pencatatan Keuangan Mahasiswa.
     *
     * @param args argumen command-line
     */
    public static void main(String[] args) {

        // DESERIALIZATION: Coba muat data dari file .ser saat startup
        // Jika file tidak ditemukan, gunakan data dummy awal
        inisialisasiDataAwal();

        // Login konteks mahasiswa di CLI sebelum masuk ke menu utama
        loginCli();

        // FILE I/O TEKS: Catat log program dimulai menggunakan FileWriter
        FileManager.tulisLog("Program dimulai oleh " + mahasiswaLogin.getNama() + " (" + mahasiswaLogin.getNpm() + ").");

        int pilihan = 0;

        do {
            tampilkanMenu();

            try {
                System.out.print("Pilih menu (1-9) : ");
                pilihan = input.nextInt();
                input.nextLine(); // Membersihkan sisa newline

                switch (pilihan) {
                    case 1:
                        menuTambahData();
                        break;
                    case 2:
                        tampilkanSemuaData();
                        break;
                    case 3:
                        menuPencarianData();
                        break;
                    case 4:
                        tampilkanStatistik();
                        break;
                    case 5:
                        menuKelolaMahasiswa();
                        break;
                    case 6:
                        // Association simulation between Mahasiswa and Transaksi
                        menuAssociation();
                        break;
                    case 7:
                        // SERIALIZATION: Simpan semua data ke file .ser
                        menuSimpanData();
                        break;
                    case 8:
                        // FILE I/O TEKS: Baca dan tampilkan log dari file .txt
                        menuLihatLog();
                        break;
                    case 9:
                        // SERIALIZATION: Auto-save sebelum program ditutup
                        System.out.println();
                        System.out.println("[INFO] Menyimpan data sebelum keluar...");
                        FileManager.simpanSemuaData(
                                new ArrayList<>(MODEL.getDaftarTransaksi()),
                                new HashMap<>(MODEL.getDataMahasiswa()),
                                MODEL.getDompet());
                        FileManager.tulisLog("Program ditutup. Semua data di-serialize ke file.");

                        System.out.println();
                        System.out.println("========================================");
                        System.out.println("     Terima kasih telah menggunakan     ");
                        System.out.println("      Aplikasi Keuangan Mahasiswa       ");
                        System.out.println("========================================");
                        break;
                    default:
                        // Melemparkan custom exception jika menu tidak valid
                        throw new KeuanganException("Pilihan menu [" + pilihan + "] tidak tersedia! Silakan pilih angka 1 - 9.");
                }

            } catch (InputMismatchException e) {
                System.out.println();
                System.out.println("[ERROR CATCH] Input tidak valid! Menu harus berupa bilangan bulat.");
                input.nextLine(); // Membersihkan buffer scanner dari input yang salah
            } catch (KeuanganException e) {
                System.out.println();
                System.out.println("[ERROR CATCH] " + e.getMessage());
            } catch (Exception e) {
                System.out.println();
                System.out.println("[ERROR CATCH] Terjadi kesalahan tak terduga: " + e.getMessage());
            } finally {
                // Keterangan finally wajib tercetak jelas di terminal
                System.out.println("[FINALLY] Operasi menu selesai diproses.");
            }

        } while (pilihan != 9);

        input.close();
    }

    // =========================================================================
    // INISIALISASI DATA: DESERIALIZATION SAAT STARTUP
    // =========================================================================

    /**
     * Menginisialisasi data aplikasi saat startup.
     *
     * DESERIALIZATION: Mencoba memuat data dari file .ser terlebih dahulu
     * menggunakan ObjectInputStream dan .readObject().
     * Jika file tidak ditemukan (pertama kali dijalankan), menggunakan data dummy.
     */
    public static void inisialisasiDataAwal() {
        System.out.println();
        System.out.println("==================================================");
        System.out.println("   INISIALISASI: Memuat data dari file .ser ...   ");
        System.out.println("==================================================");

        boolean dataTermuat = false;

        // DESERIALIZATION: Muat ArrayList<Transaksi> dari data_transaksi.ser
        ArrayList<Transaksi> transaksiDariFile = FileManager.muatTransaksi();
        if (transaksiDariFile != null) {
            MODEL.replaceTransaksi(transaksiDariFile);
            dataTermuat = true;
        }

        // DESERIALIZATION: Muat HashMap<String, Mahasiswa> dari data_mahasiswa.ser
        HashMap<String, Mahasiswa> mahasiswaDariFile = FileManager.muatMahasiswa();
        if (mahasiswaDariFile != null) {
            MODEL.replaceMahasiswa(mahasiswaDariFile);
            dataTermuat = true;
        }

        // DESERIALIZATION: Muat objek Dompet dari data_dompet.ser
        Dompet dompetDariFile = FileManager.muatDompet();
        if (dompetDariFile != null) {
            MODEL.replaceDompet(dompetDariFile);
        }

        // Jika TIDAK ada data dari file, gunakan data dummy
        if (!dataTermuat) {
            System.out.println();
            System.out.println("[INFO] Tidak ada data tersimpan dari sesi sebelumnya.");
            System.out.println("[INFO] Menggunakan data awal (dummy)...");
            isiDataDummy();
        } else {
            // Fallback aman untuk file .ser lama yang belum memiliki atribut pemilikNpm / dompet per mahasiswa
            migrasiDataLama();
        }

        System.out.println();
        System.out.println("==================================================");
        System.out.println("   DATA BERHASIL DIINISIALISASI                   ");
        System.out.println("   Transaksi : " + MODEL.getDaftarTransaksi().size() + " data");
        System.out.println("   Mahasiswa : " + MODEL.getDataMahasiswa().size() + " data");
        System.out.println("==================================================");
    }

    /**
     * Memastikan data hasil deserialization dari file .ser versi lama tetap aman:
     * - Setiap Mahasiswa dipastikan memiliki objek Dompet (tidak null).
     * - Transaksi lama dengan pemilikNpm null diarahkan ke NPM default pertama.
     */
    public static void migrasiDataLama() {
        String npmDefault = MODEL.getDataMahasiswa().containsKey(KeuanganModel.DEFAULT_NPM)
                ? "2517051026"
                : MODEL.getDataMahasiswa().keySet().stream().findFirst().orElse(null);

        for (Mahasiswa m : MODEL.getDataMahasiswa().values()) {
            Dompet dompetMahasiswa = m.getDompet();
            if (!dompetMahasiswa.isSaldoAwalDidefinisikan()) {
                double netDiproses = 0.0;
                for (Transaksi t : MODEL.getDaftarTransaksi()) {
                    if (t.milikMahasiswa(m.getNpm()) && t.isSudahDiproses()) {
                        if (t instanceof Pemasukan) {
                            netDiproses += t.getNominal();
                        } else if (t instanceof Pengeluaran) {
                            netDiproses -= t.getNominal();
                        }
                    }
                }

                double saldoAwalTerdeteksi = dompetMahasiswa.getSaldo() - netDiproses;
                if (saldoAwalTerdeteksi >= 0.0) {
                    dompetMahasiswa.setSaldoAwal(saldoAwalTerdeteksi);
                }
            }
        }

        if (npmDefault != null) {
            int dimigrasi = 0;
            for (Transaksi t : MODEL.getDaftarTransaksi()) {
                if (t.getPemilikNpm() == null || t.getPemilikNpm().trim().isEmpty()) {
                    t.setPemilikNpm(npmDefault);
                    dimigrasi++;
                }
            }
            if (dimigrasi > 0) {
                System.out.println("[MIGRASI] " + dimigrasi + " transaksi lama tanpa pemilik diarahkan ke NPM " + npmDefault + ".");
            }
        }

        int idDinormalisasi = normalisasiIdTransaksiPerMahasiswa();
        if (idDinormalisasi > 0) {
            System.out.println("[MIGRASI] " + idDinormalisasi
                    + " ID transaksi dinormalisasi menjadi urutan 1..n per mahasiswa.");
            FileManager.simpanTransaksi(
                    new ArrayList<>(MODEL.getDaftarTransaksi()));
        }
    }

    /**
     * Menormalisasi ID transaksi menjadi 1..n berdasarkan urutan daftar
     * untuk setiap NPM pemilik. Transaksi yang belum memiliki pemilik
     * harus dimigrasikan terlebih dahulu sebelum method ini dipanggil.
     */
    public static int normalisasiIdTransaksiPerMahasiswa() {
        HashMap<String, Integer> nextIdPerNpm = new HashMap<>();
        int jumlahDiubah = 0;

        for (Transaksi transaksi : MODEL.getDaftarTransaksi()) {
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

    /**
     * Login sederhana untuk konteks user aktif pada mode CLI.
     */
    public static void loginCli() {
        System.out.println();
        System.out.println("==================================================");
        System.out.println("              LOGIN MAHASISWA (CLI)               ");
        System.out.println("==================================================");
        for (Mahasiswa m : MODEL.getDataMahasiswa().values()) {
            System.out.println(" - " + m.getNpm() + " | " + m.getNama() + " (" + m.getJurusan() + ")");
        }
        while (mahasiswaLogin == null) {
            System.out.print("Masukkan NPM untuk login (Enter = 2517051026): ");
            String npm = input.nextLine().trim();
            if (npm.isEmpty()) {
                npm = MODEL.getDataMahasiswa().containsKey(KeuanganModel.DEFAULT_NPM)
                        ? "2517051026"
                        : MODEL.getDataMahasiswa().keySet().stream().findFirst().orElse("");
            }
            if (MODEL.getDataMahasiswa().containsKey(npm)) {
                mahasiswaLogin = MODEL.getMahasiswa(npm);
                MODEL.replaceDompet(mahasiswaLogin.getDompet());
                System.out.println("[LOGIN SUKSES] Selamat datang, " + mahasiswaLogin.getNama() + "!");
            } else {
                System.out.println("[ERROR] NPM [" + npm + "] tidak terdaftar. Silakan coba lagi.");
            }
        }
    }

    /**
     * Mengambil daftar transaksi khusus milik NPM tertentu.
     */
    public static ArrayList<Transaksi> getTransaksiMilik(String npm) {
        ArrayList<Transaksi> hasil = new ArrayList<>();
        if (npm == null) {
            return hasil;
        }

        for (Transaksi t : MODEL.getDaftarTransaksi()) {
            if (t.milikMahasiswa(npm)) {
                hasil.add(t);
            }
        }
        return hasil;
    }

    /**
     * Menghasilkan ID transaksi berikutnya untuk satu mahasiswa.
     * ID dihitung dari nilai maksimum transaksi milik NPM tersebut,
     * bukan dari jumlah seluruh transaksi lintas mahasiswa.
     */
    public static int generateNextIdForMahasiswa(String npm) throws KeuanganException {
        validasiString("NPM pemilik transaksi", npm);

        int maxId = 0;
        for (Transaksi transaksi : MODEL.getDaftarTransaksi()) {
            if (transaksi.milikMahasiswa(npm)) {
                maxId = Math.max(maxId, transaksi.getId());
            }
        }
        return maxId + 1;
    }

    /**
     * Mengisi data awal dummy (hanya jika tidak ada file tersimpan):
     * - 3 data Mahasiswa pada HashMap
     * - 5 data Transaksi terikat ke NPM pemilik masing-masing
     */
    public static void isiDataDummy() {
        // Data awal HashMap menggunakan method .put()
        try {
            MODEL.tambahMahasiswa(new Mahasiswa(
                    KeuanganModel.DEFAULT_NPM,
                    "Chalilaika Novikri",
                    "Imu Komputer"));
            MODEL.tambahMahasiswa(new Mahasiswa(
                    "23081010002", "Ahmad Fauzi", "Sistem Informasi"));
            MODEL.tambahMahasiswa(new Mahasiswa(
                    "23081010003", "Siti Aisyah", "Teknik Komputer"));
        } catch (KeuanganException ex) {
            throw new IllegalStateException(
                    "Gagal menyiapkan data dummy.", ex);
        }

        // Data awal ArrayList terikat ke NPM masing-masing mahasiswa
        try {
            MODEL.tambahTransaksi(new Pemasukan(1, "2026-11-01", 500000.0,
                    "Uang Saku Bulanan", "Uang Saku", KeuanganModel.DEFAULT_NPM));
            MODEL.tambahTransaksi(new Pengeluaran(2, "2026-11-02", 35000.0,
                    "Makan Siang Kantin", "Makanan", KeuanganModel.DEFAULT_NPM));
            MODEL.tambahTransaksi(new Pengeluaran(3, "2026-11-03", 120000.0,
                    "Beli Modul Kuliah", "Kuliah", KeuanganModel.DEFAULT_NPM));
            MODEL.tambahTransaksi(new Pemasukan(4, "2026-11-05", 750000.0,
                    "Beasiswa Prestasi", "Beasiswa", "23081010002"));
            MODEL.tambahTransaksi(new Pemasukan(5, "2026-11-06", 400000.0,
                    "Kiriman Orang Tua", "Uang Saku", "23081010003"));
        } catch (KeuanganException ex) {
            throw new IllegalStateException(
                    "Gagal menyiapkan transaksi dummy.", ex);
        }
    }

    /**
     * Menampilkan Menu Utama CLI (diperluas dengan fitur File I/O & Serialization)
     */
    public static void tampilkanMenu() {
        System.out.println();
        System.out.println("==================================================");
        System.out.println("       APLIKASI PENCATATAN KEUANGAN MAHASISWA     ");
        System.out.println("==================================================");
        System.out.println("1. Tambah Transaksi Baru (ArrayList .add)");
        System.out.println("2. Tampilkan Seluruh Transaksi (ArrayList .get)");
        System.out.println("3. Pencarian Data Transaksi (throw & throws)");
        System.out.println("4. Statistik Keuangan");
        System.out.println("5. Kelola Data Mahasiswa (HashMap Key-Value)");
        System.out.println("6. Simulasi Association (Transaksi & Mahasiswa)");
        System.out.println("7. Simpan Semua Data ke File (Serialization)");
        System.out.println("8. Lihat Log Aktivitas (File I/O Teks)");
        System.out.println("9. Keluar (Auto-Save & Serialize)");
        System.out.println("==================================================");
    }

    // =========================================================================
    // FITUR 1: TAMBAH DATA (ARRAYLIST & EXCEPTION HANDLING)
    // =========================================================================

    public static void menuTambahData() {
        try {
            prosesTambahData();
        } catch (InputMismatchException e) {
            System.out.println();
            System.out.println("[ERROR CATCH] Input angka tidak valid! Pastikan tipe data sesuai (contoh: nominal angka).");
            input.nextLine(); // Bersihkan buffer
        } catch (KeuanganException e) {
            System.out.println();
            System.out.println("[ERROR CATCH] Gagal menambah transaksi: " + e.getMessage());
        } finally {
            System.out.println("[FINALLY] Blok finally dieksekusi: Proses penambahan transaksi selesai.");
        }
    }

    /**
     * Method untuk memproses penambahan data.
     * Menggunakan throws KeuanganException untuk melemparkan kesalahan validasi.
     *
     * Setelah berhasil menambah data:
     * - Auto-save ke file .ser (Serialization)
     * - Tulis log ke file .txt (File I/O Teks)
     */
    public static void prosesTambahData() throws KeuanganException {
        System.out.println();
        System.out.println("==============================================");
        System.out.println("          TAMBAH DATA TRANSAKSI BARU          ");
        System.out.println("==============================================");
        System.out.println("1. Pengeluaran");
        System.out.println("2. Pemasukan");
        System.out.print("Pilih tipe transaksi (1/2): ");

        int tipe = input.nextInt();
        input.nextLine();

        // Validasi tipe transaksi menggunakan throw
        if (tipe != 1 && tipe != 2) {
            throw new KeuanganException("Tipe transaksi [" + tipe + "] tidak valid! Hanya diperbolehkan 1 atau 2.");
        }

        String npmPemilik = (mahasiswaLogin != null) ? mahasiswaLogin.getNpm() : null;
        int id = generateNextIdForMahasiswa(npmPemilik);

        System.out.print("Tanggal (YYYY-MM-DD): ");
        String tanggal = input.nextLine();
        validasiString("Tanggal", tanggal);

        System.out.print("Nominal (Rp)        : ");
        double nominal = input.nextDouble();
        input.nextLine();
        validasiNominal(nominal);

        System.out.print("Keterangan          : ");
        String keterangan = input.nextLine();
        validasiString("Keterangan", keterangan);

        if (tipe == 1) {
            // PENGELUARAN
            System.out.println();
            System.out.println("Kategori Pengeluaran:");
            System.out.println("1. Makanan");
            System.out.println("2. Transportasi");
            System.out.println("3. Kuliah");
            System.out.println("4. Hiburan");
            System.out.println("5. Lainnya");
            System.out.print("Pilih kategori (1-5): ");

            int pilihanKategori = input.nextInt();
            input.nextLine();

            String kategori;
            switch (pilihanKategori) {
                case 1: kategori = "Makanan"; break;
                case 2: kategori = "Transportasi"; break;
                case 3: kategori = "Kuliah"; break;
                case 4: kategori = "Hiburan"; break;
                case 5: kategori = "Lainnya"; break;
                default:
                    throw new KeuanganException("Kategori pengeluaran nomor [" + pilihanKategori + "] tidak valid!");
            }

            // Menambahkan objek Pengeluaran ke ArrayList milik mahasiswaLogin
            Pengeluaran pengeluaran = new Pengeluaran(id, tanggal, nominal, keterangan, kategori, npmPemilik);
            pengeluaran.prosesSpesifik();
            MODEL.tambahTransaksi(pengeluaran);

            // FILE I/O TEKS: Tulis log aktivitas penambahan data
            FileManager.tulisLog("TAMBAH PENGELUARAN: ID=" + id + ", " + keterangan
                    + ", Rp" + nominal + ", Kategori=" + kategori);

        } else {
            // PEMASUKAN
            System.out.println();
            System.out.println("Sumber Pemasukan:");
            System.out.println("1. Uang Saku");
            System.out.println("2. Beasiswa");
            System.out.println("3. Gaji");
            System.out.println("4. Lainnya");
            System.out.print("Pilih sumber (1-4): ");

            int pilihanSumber = input.nextInt();
            input.nextLine();

            String sumber;
            switch (pilihanSumber) {
                case 1: sumber = "Uang Saku"; break;
                case 2: sumber = "Beasiswa"; break;
                case 3: sumber = "Gaji"; break;
                case 4: sumber = "Lainnya"; break;
                default:
                    throw new KeuanganException("Sumber pemasukan nomor [" + pilihanSumber + "] tidak valid!");
            }

            // Menambahkan objek Pemasukan ke ArrayList milik mahasiswaLogin
            Pemasukan pemasukan = new Pemasukan(id, tanggal, nominal, keterangan, sumber, npmPemilik);
            pemasukan.prosesSpesifik();
            MODEL.tambahTransaksi(pemasukan);

            // FILE I/O TEKS: Tulis log aktivitas penambahan data
            FileManager.tulisLog("TAMBAH PEMASUKAN: ID=" + id + ", " + keterangan
                    + ", Rp" + nominal + ", Sumber=" + sumber);
        }

        // SERIALIZATION: Auto-save setelah data ditambahkan
        FileManager.simpanTransaksi(
                new ArrayList<>(MODEL.getDaftarTransaksi()));

        System.out.println();
        System.out.println(">> SUKSES: Transaksi berhasil ditambahkan ke ArrayList & disimpan ke file!");
    }

    // =========================================================================
    // FITUR 2: TAMPILKAN SELURUH DATA (ARRAYLIST .isEmpty, .size, .get)
    // =========================================================================

    public static void tampilkanSemuaData() {
        try {
            System.out.println();
            System.out.println("=========================================================================================");
            System.out.println("                                SELURUH DATA TRANSAKSI                                   ");
            System.out.println("=========================================================================================");

            List<Transaksi> daftarMilikUser = (mahasiswaLogin != null)
                    ? getTransaksiMilik(mahasiswaLogin.getNpm())
                    : MODEL.getDaftarTransaksi();

            // Menggunakan method .isEmpty() pada ArrayList
            if (daftarMilikUser.isEmpty()) {
                throw new KeuanganException("Daftar transaksi milik Anda masih kosong! Belum ada data untuk ditampilkan.");
            }

            System.out.printf("%-4s %-14s %-15s %-15s %-25s %s%n",
                    "ID", "TANGGAL", "TIPE", "NOMINAL", "KETERANGAN", "DETAIL");
            System.out.println("-----------------------------------------------------------------------------------------");

            // Menggunakan method .size() dan .get() pada ArrayList
            for (int i = 0; i < daftarMilikUser.size(); i++) {
                Transaksi t = daftarMilikUser.get(i);
                t.tampilkanInfo();
            }

            System.out.println("-----------------------------------------------------------------------------------------");
            System.out.println("Total transaksi milik Anda : " + daftarMilikUser.size());

        } catch (KeuanganException e) {
            System.out.println("[ERROR CATCH] " + e.getMessage());
        } finally {
            System.out.println("[FINALLY] Blok finally dieksekusi: Proses penayangan data selesai.");
        }
    }

    // =========================================================================
    // FITUR 3: PENCARIAN DATA (THROW, THROWS, TRY-CATCH-FINALLY)
    // =========================================================================

    public static void menuPencarianData() {
        try {
            prosesPencarianData();
        } catch (InputMismatchException e) {
            System.out.println();
            System.out.println("[ERROR CATCH] Input pilihan pencarian harus berupa angka!");
            input.nextLine();
        } catch (KeuanganException e) {
            System.out.println();
            System.out.println("[ERROR CATCH] Pencarian Gagal: " + e.getMessage());
        } finally {
            System.out.println("[FINALLY] Blok finally dieksekusi: Sesi pencarian data selesai.");
        }
    }

    /**
     * Melakukan pencarian data dengan throws KeuanganException jika tidak ditemukan.
     */
    public static void prosesPencarianData() throws KeuanganException {
        System.out.println();
        System.out.println("==============================================");
        System.out.println("                PENCARIAN DATA                ");
        System.out.println("==============================================");

        List<Transaksi> daftarMilikUser = (mahasiswaLogin != null)
                ? getTransaksiMilik(mahasiswaLogin.getNpm())
                : MODEL.getDaftarTransaksi();

        // Validasi menggunakan .isEmpty()
        if (daftarMilikUser.isEmpty()) {
            throw new KeuanganException("Tidak dapat mencari data karena daftar transaksi milik Anda kosong!");
        }

        System.out.println("1. Cari berdasarkan ID Transaksi");
        System.out.println("2. Cari berdasarkan Kata Kunci Keterangan");
        System.out.print("Pilih opsi pencarian (1/2): ");

        int pilihan = input.nextInt();
        input.nextLine();

        if (pilihan == 1) {
            System.out.print("Masukkan ID yang dicari: ");
            int cariId = input.nextInt();
            input.nextLine();

            boolean ditemukan = false;
            for (int i = 0; i < daftarMilikUser.size(); i++) {
                Transaksi t = daftarMilikUser.get(i);
                if (t.cari(cariId)) {
                    if (!ditemukan) {
                        System.out.println("\n>> Data Ditemukan:");
                    }
                    t.tampilkanInfo();
                    ditemukan = true;
                }
            }

            // Lempar custom exception jika data tidak ditemukan
            if (!ditemukan) {
                throw new KeuanganException("Data transaksi dengan ID [" + cariId + "] tidak ditemukan pada akun Anda!");
            }

            // FILE I/O TEKS: Log pencarian berhasil
            FileManager.tulisLog("PENCARIAN: Berhasil menemukan transaksi dengan ID=" + cariId);

        } else if (pilihan == 2) {
            System.out.print("Masukkan kata kunci keterangan: ");
            String kataKunci = input.nextLine();
            validasiString("Kata Kunci", kataKunci);

            boolean ditemukan = false;
            for (int i = 0; i < daftarMilikUser.size(); i++) {
                Transaksi t = daftarMilikUser.get(i);
                if (t.cari(kataKunci)) {
                    if (!ditemukan) {
                        System.out.println("\n>> Data Ditemukan:");
                    }
                    t.tampilkanInfo();
                    ditemukan = true;
                }
            }

            // Lempar custom exception jika data tidak ditemukan
            if (!ditemukan) {
                throw new KeuanganException("Data transaksi dengan kata kunci '" + kataKunci + "' tidak ditemukan pada akun Anda!");
            }

            // FILE I/O TEKS: Log pencarian berhasil
            FileManager.tulisLog("PENCARIAN: Berhasil menemukan transaksi dengan kata kunci='" + kataKunci + "'");

        } else {
            throw new KeuanganException("Opsi pencarian [" + pilihan + "] tidak valid! Pilih 1 atau 2.");
        }
    }

    // =========================================================================
    // FITUR 4: STATISTIK KEUANGAN (ARRAYLIST ITERASI & HITUNG SALDO)
    // =========================================================================

    public static void tampilkanStatistik() {
        try {
            List<Transaksi> daftarMilikUser = (mahasiswaLogin != null)
                    ? getTransaksiMilik(mahasiswaLogin.getNpm())
                    : MODEL.getDaftarTransaksi();

            if (daftarMilikUser.isEmpty()) {
                throw new KeuanganException("Belum ada data transaksi milik Anda untuk kalkulasi statistik!");
            }

            double totalPemasukanTercatat = 0;
            double totalPengeluaranTercatat = 0;
            double totalPemasukanDiproses = 0;
            double totalPengeluaranDiproses = 0;

            for (int i = 0; i < daftarMilikUser.size(); i++) {
                Transaksi t = daftarMilikUser.get(i);
                if (t instanceof Pemasukan) {
                    totalPemasukanTercatat += t.getNominal();
                    if (t.isSudahDiproses()) {
                        totalPemasukanDiproses += t.getNominal();
                    }
                } else if (t instanceof Pengeluaran) {
                    totalPengeluaranTercatat += t.getNominal();
                    if (t.isSudahDiproses()) {
                        totalPengeluaranDiproses += t.getNominal();
                    }
                }
            }

            double saldoDompet = (mahasiswaLogin != null)
                    ? mahasiswaLogin.getDompet().getSaldo()
                    : (totalPemasukanDiproses - totalPengeluaranDiproses);

            System.out.println();
            System.out.println("==============================================");
            System.out.println("              STATISTIK KEUANGAN              ");
            System.out.println("==============================================");
            System.out.printf("Pemasukan Tercatat : Rp%,.0f%n", totalPemasukanTercatat);
            System.out.printf("Pengeluaran Tercatat: Rp%,.0f%n", totalPengeluaranTercatat);
            System.out.printf("Pemasukan Diproses : Rp%,.0f%n", totalPemasukanDiproses);
            System.out.printf("Pengeluaran Diproses: Rp%,.0f%n", totalPengeluaranDiproses);
            System.out.printf("Saldo Dompet      : Rp%,.0f%n", saldoDompet);
            if (mahasiswaLogin != null) {
                Dompet dompetMahasiswa = mahasiswaLogin.getDompet();
                if (dompetMahasiswa.isSaldoAwalDidefinisikan()) {
                    System.out.printf("Saldo Awal        : Rp%,.0f%n",
                            dompetMahasiswa.getSaldoAwal());
                } else {
                    System.out.println("Saldo Awal        : tidak diketahui (data legacy)");
                }
                System.out.printf("Mutasi Diproses   : Rp%,.0f%n",
                        totalPemasukanDiproses - totalPengeluaranDiproses);
            }
            System.out.println("----------------------------------------------");

            if (saldoDompet > 0) {
                System.out.println("Status : Kondisi Keuangan Sehat (Saldo Positif).");
            } else if (saldoDompet == 0) {
                System.out.println("Status : Saldo Habis (Impas).");
            } else {
                System.out.println("Status : Defisit! Pengeluaran melebihi pemasukan.");
            }
            System.out.println("==============================================");

        } catch (KeuanganException e) {
            System.out.println("[ERROR CATCH] " + e.getMessage());
        } finally {
            System.out.println("[FINALLY] Blok finally dieksekusi: Perhitungan statistik selesai.");
        }
    }

    // =========================================================================
    // FITUR 5: KELOLA DATA MAHASISWA / ANGGOTA (HASHMAP KEY-VALUE)
    // =========================================================================

    public static void menuKelolaMahasiswa() {
        int subPilihan = 0;
        do {
            try {
                System.out.println();
                System.out.println("==============================================");
                System.out.println("        KELOLA DATA MAHASISWA (HASHMAP)       ");
                System.out.println("==============================================");
                System.out.println("1. Tampilkan Semua Mahasiswa (HashMap values)");
                System.out.println("2. Tambah Data Mahasiswa Baru (HashMap .put)");
                System.out.println("3. Cari Mahasiswa Berdasarkan NPM (HashMap .get)");
                System.out.println("4. Kembali ke Menu Utama");
                System.out.println("==============================================");
                System.out.print("Pilih opsi (1-4): ");

                subPilihan = input.nextInt();
                input.nextLine();

                switch (subPilihan) {
                    case 1:
                        tampilkanSemuaMahasiswa();
                        break;
                    case 2:
                        tambahMahasiswaBaru();
                        break;
                    case 3:
                        cariMahasiswaByNPM();
                        break;
                    case 4:
                        System.out.println("Kembali ke menu utama...");
                        break;
                    default:
                        throw new KeuanganException("Pilihan submenu [" + subPilihan + "] tidak valid! Masukkan angka 1-4.");
                }

            } catch (InputMismatchException e) {
                System.out.println();
                System.out.println("[ERROR CATCH] Input harus berupa bilangan bulat!");
                input.nextLine();
            } catch (KeuanganException e) {
                System.out.println();
                System.out.println("[ERROR CATCH] " + e.getMessage());
            } catch (Exception e) {
                System.out.println();
                System.out.println("[ERROR CATCH] Kesalahan: " + e.getMessage());
            } finally {
                System.out.println("[FINALLY] Blok finally dieksekusi: Operasi data mahasiswa selesai.");
            }
        } while (subPilihan != 4);
    }

    /**
     * Menampilkan semua data mahasiswa dari HashMap
     */
    public static void tampilkanSemuaMahasiswa() throws KeuanganException {
        System.out.println();
        System.out.println("=================================================================");
        System.out.println("                    DAFTAR MAHASISWA TERDAFTAR                   ");
        System.out.println("=================================================================");

        // Validasi HashMap kosong
        if (MODEL.getDataMahasiswa().isEmpty()) {
            throw new KeuanganException("Belum ada data mahasiswa yang terdaftar di sistem.");
        }

        System.out.printf("%-15s %-25s %-25s%n", "NPM (KEY)", "NAMA MAHASISWA", "JURUSAN");
        System.out.println("-----------------------------------------------------------------");

        // Menampilkan seluruh data menggunakan perulangan Map.Entry / values()
        for (Map.Entry<String, Mahasiswa> entry :
                MODEL.getDataMahasiswa().entrySet()) {
            Mahasiswa mhs = entry.getValue();
            mhs.tampilkanBaris();
        }

        System.out.println("-----------------------------------------------------------------");
        System.out.println("Total mahasiswa terdaftar: "
                + MODEL.getDataMahasiswa().size() + " orang.");
    }

    /**
     * Menambahkan Mahasiswa baru ke HashMap dengan validasi duplikasi NPM (.containsKey)
     * dan penambahan (.put).
     *
     * Setelah berhasil:
     * - Auto-save ke file .ser (Serialization)
     * - Tulis log ke file .txt (File I/O Teks)
     */
    public static void tambahMahasiswaBaru() throws KeuanganException {
        System.out.println();
        System.out.println("--- Tambah Data Mahasiswa Baru ---");
        System.out.print("Masukkan NPM (Key)     : ");
        String npm = input.nextLine();
        validasiString("NPM", npm);

        // Validasi menggunakan method .containsKey()
        if (MODEL.getDataMahasiswa().containsKey(npm)) {
            throw new KeuanganException("Mahasiswa dengan NPM [" + npm + "] sudah terdaftar! Gunakan NPM yang berbeda.");
        }

        System.out.print("Masukkan Nama Lengkap  : ");
        String nama = input.nextLine();
        validasiString("Nama Mahasiswa", nama);

        System.out.print("Masukkan Jurusan/Prodi : ");
        String jurusan = input.nextLine();
        validasiString("Jurusan", jurusan);

        // Memasukkan ke HashMap menggunakan method .put()
        Mahasiswa mhsBaru = new Mahasiswa(npm, nama, jurusan);
        MODEL.tambahMahasiswa(mhsBaru);

        // SERIALIZATION: Auto-save setelah data ditambahkan
        FileManager.simpanMahasiswa(
                new HashMap<>(MODEL.getDataMahasiswa()));

        // FILE I/O TEKS: Tulis log aktivitas penambahan mahasiswa
        FileManager.tulisLog("TAMBAH MAHASISWA: NPM=" + npm + ", Nama=" + nama + ", Jurusan=" + jurusan);

        System.out.println();
        System.out.println(">> SUKSES: Data mahasiswa berhasil ditambahkan ke HashMap & disimpan ke file!");
    }

    /**
     * Mencari data Mahasiswa di HashMap menggunakan .containsKey() dan .get()
     */
    public static void cariMahasiswaByNPM() throws KeuanganException {
        System.out.println();
        System.out.println("--- Cari Data Mahasiswa Berdasarkan NPM ---");
        System.out.print("Masukkan NPM yang dicari: ");
        String npm = input.nextLine();
        validasiString("NPM", npm);

        // Validasi menggunakan method .containsKey()
        if (!MODEL.getDataMahasiswa().containsKey(npm)) {
            throw new KeuanganException("Mahasiswa dengan NPM [" + npm + "] TIDAK DITEMUKAN dalam sistem!");
        }

        // Mengambil objek mahasiswa menggunakan method .get()
        Mahasiswa mhs = MODEL.getMahasiswa(npm);

        System.out.println();
        System.out.println(">> DATA MAHASISWA DITEMUKAN:");
        System.out.println("NPM     : " + mhs.getNpm());
        System.out.println("Nama    : " + mhs.getNama());
        System.out.println("Jurusan : " + mhs.getJurusan());
    }

    // =========================================================================
    // FITUR 6: SIMULASI ASSOCIATION (MAHASISWA & TRANSAKSI)
    // =========================================================================

    /**
     * Menu untuk simulasi Association antara Mahasiswa dan Transaksi.
     * User memilih mahasiswa (berdasarkan NPM) dan transaksi (berdasarkan ID),
     * lalu keduanya diproses bersama melalui TransaksiAssociation.
     */
    public static void menuAssociation() {
        try {
            System.out.println();
            System.out.println("==============================================");
            System.out.println("     SIMULASI ASSOCIATION (Mahasiswa-Transaksi)");
            System.out.println("==============================================");

            if (mahasiswaLogin == null) {
                throw new KeuanganException("Belum ada mahasiswa yang login!");
            }

            ArrayList<Transaksi> transaksiMilikUser = getTransaksiMilik(mahasiswaLogin.getNpm());
            if (transaksiMilikUser.isEmpty()) {
                throw new KeuanganException("Tidak ada data transaksi milik " + mahasiswaLogin.getNama() + "!");
            }

            System.out.println("Mahasiswa Aktif : " + mahasiswaLogin.getNama() + " (NPM: " + mahasiswaLogin.getNpm() + ")");
            System.out.print("Masukkan ID Transaksi milik Anda: ");
            int idTransaksi = input.nextInt();
            input.nextLine();

            Transaksi transaksiDipilih = null;
            for (int i = 0; i < transaksiMilikUser.size(); i++) {
                if (transaksiMilikUser.get(i).cari(idTransaksi)) {
                    transaksiDipilih = transaksiMilikUser.get(i);
                    break;
                }
            }

            if (transaksiDipilih == null) {
                throw new KeuanganException("Transaksi dengan ID [" + idTransaksi + "] tidak ditemukan!");
            }

            // Panggil association processing (memvalidasi kepemilikan & duplikasi)
            TransaksiAssociation.prosesAssociation(mahasiswaLogin, transaksiDipilih);

            // SERIALIZATION: Auto-save dompet, transaksi, & mahasiswa setelah saldo/status berubah
            FileManager.simpanSemuaData(
                    new ArrayList<>(MODEL.getDaftarTransaksi()),
                    new HashMap<>(MODEL.getDataMahasiswa()),
                    mahasiswaLogin.getDompet());

            // FILE I/O TEKS: Log simulasi association
            FileManager.tulisLog("ASSOCIATION: Mahasiswa " + mahasiswaLogin.getNama()
                    + " (NPM=" + mahasiswaLogin.getNpm() + ") dengan Transaksi ID=" + idTransaksi);

        } catch (InputMismatchException e) {
            System.out.println();
            System.out.println("[ERROR CATCH] Input tidak valid!");
            input.nextLine();
        } catch (KeuanganException e) {
            System.out.println();
            System.out.println("[ERROR CATCH] " + e.getMessage());
        } finally {
            System.out.println("[FINALLY] Blok finally dieksekusi: Simulasi association selesai.");
        }
    }

    // =========================================================================
    // FITUR 7: SIMPAN SEMUA DATA KE FILE (SERIALIZATION)
    // =========================================================================

    /**
     * Menu untuk menyimpan semua data secara manual ke file .ser
     * menggunakan ObjectOutputStream dan .writeObject().
     *
     * Demonstrasi:
     * - Serialization ArrayList<Transaksi> -> data_transaksi.ser
     * - Serialization HashMap<String, Mahasiswa> -> data_mahasiswa.ser
     * - Serialization Dompet -> data_dompet.ser
     */
    public static void menuSimpanData() {
        try {
            System.out.println();
            System.out.println("==============================================");
            System.out.println("    SIMPAN DATA KE FILE (SERIALIZATION)       ");
            System.out.println("==============================================");

            // Panggil method simpan semua data (Serialization)
            FileManager.simpanSemuaData(
                    new ArrayList<>(MODEL.getDaftarTransaksi()),
                    new HashMap<>(MODEL.getDataMahasiswa()),
                    MODEL.getDompet());

            System.out.println();
            System.out.println(">> SUKSES: Semua data berhasil di-serialize ke file .ser!");
            System.out.println("   Data akan otomatis dimuat kembali (deserialization)");
            System.out.println("   saat program dijalankan ulang.");

        } catch (Exception e) {
            System.out.println("[ERROR CATCH] Gagal menyimpan data: " + e.getMessage());
        } finally {
            System.out.println("[FINALLY] Blok finally dieksekusi: Proses penyimpanan data selesai.");
        }
    }

    // =========================================================================
    // FITUR 8: LIHAT LOG AKTIVITAS (FILE I/O TEKS - File + Scanner)
    // =========================================================================

    /**
     * Menu untuk membaca dan menampilkan seluruh log aktivitas
     * dari file log_aktivitas.txt menggunakan File dan Scanner.
     *
     * Demonstrasi:
     * - new File(String pathname) untuk merepresentasikan file
     * - new Scanner(File source) untuk membaca file
     * - .hasNextLine() dan .nextLine() untuk iterasi baris
     */
    public static void menuLihatLog() {
        try {
            // Panggil method baca log (File I/O Teks: File + Scanner)
            FileManager.bacaLog();

        } catch (Exception e) {
            System.out.println("[ERROR CATCH] Gagal membaca log: " + e.getMessage());
        } finally {
            System.out.println("[FINALLY] Blok finally dieksekusi: Proses pembacaan log selesai.");
        }
    }

    // =========================================================================
    // VALIDASI HELPER METHODS
    // =========================================================================

    /**
     * Memvalidasi bahwa nominal tidak boleh kurang dari atau sama dengan 0.
     * Menggunakan throws KeuanganException dan throw new KeuanganException.
     */
    public static void validasiNominal(double nominal) throws KeuanganException {
        MODEL.validasiNominal(nominal);
    }

    /**
     * Memvalidasi bahwa input teks tidak boleh kosong atau null.
     */
    public static void validasiString(String namaField, String nilai) throws KeuanganException {
        MODEL.validasiString(namaField, nilai);
    }
}

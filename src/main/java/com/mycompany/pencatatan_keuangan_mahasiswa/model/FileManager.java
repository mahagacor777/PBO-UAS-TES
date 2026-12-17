package com.mycompany.pencatatan_keuangan_mahasiswa.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectStreamClass;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;
import java.util.regex.Pattern;

/**
 * Utility class untuk mengelola semua operasi File I/O, Serialization,
 * dan Deserialization pada aplikasi Pencatatan Keuangan Mahasiswa.
 *
 * Implementasi:
 * 1. File I/O Teks:
 *    - FileWriter  : menulis log aktivitas ke file .txt (mode append, try-catch, .close())
 *    - File + Scanner: membaca dan menampilkan isi log .txt
 * 2. Object Serialization:
 *    - FileOutputStream + ObjectOutputStream (.writeObject()) : menyimpan objek ke file .ser
 * 3. Object Deserialization:
 *    - FileInputStream + ObjectInputStream (.readObject())    : memuat objek dari file .ser
 *
 * @author novik
 */
public class FileManager {

    // ==============================
    // KONSTANTA NAMA FILE
    // ==============================

    // File Serialization (.ser) untuk menyimpan objek secara persisten
    private static final String FILE_TRANSAKSI = "data_transaksi.ser";
    private static final String FILE_MAHASISWA = "data_mahasiswa.ser";
    private static final String FILE_DOMPET    = "data_dompet.ser";

    // File I/O Teks (.txt) untuk log aktivitas
    private static final String FILE_LOG = "log_aktivitas.txt";

    private static final String OLD_PACKAGE =
            "com.mycompany.pencatatan_keuangan_mahasiswa.";
    private static final String MODEL_PACKAGE =
            "com.mycompany.pencatatan_keuangan_mahasiswa.model.";

    private static final class CompatibleObjectInputStream extends ObjectInputStream {

        private CompatibleObjectInputStream(InputStream input) throws IOException {
            super(input);
        }

        @Override
        protected Class<?> resolveClass(ObjectStreamClass descriptor)
                throws IOException, ClassNotFoundException {
            String name = descriptor.getName();
            if (name.startsWith(OLD_PACKAGE)) {
                String simpleName = name.substring(OLD_PACKAGE.length());
                if (simpleName.startsWith("logic.")) {
                    simpleName = simpleName.substring("logic.".length());
                } else if (simpleName.startsWith("controller.")) {
                    simpleName = simpleName.substring("controller.".length());
                }
                switch (simpleName) {
                    case "Mahasiswa":
                    case "Dompet":
                    case "Transaksi":
                    case "Pemasukan":
                    case "Pengeluaran":
                        return Class.forName(MODEL_PACKAGE + simpleName);
                    case "ValidasiTransaksi":
                    case "CetakLaporan":
                        return Class.forName(MODEL_PACKAGE + simpleName);
                    default:
                        break;
                }

            }
            return super.resolveClass(descriptor);
        }
    }

    /**
     * Menyimpan transaksi ke path tertentu dengan try-with-resources.
     *
     * @param path path file tujuan
     * @param daftar daftar transaksi
     * @throws IOException jika file tidak dapat ditulis
     */
    public static void simpanTransaksiOrThrow(
            Path path,
            ArrayList<Transaksi> daftar) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(path.toFile()))) {
            oos.writeObject(daftar);
        }
    }

    /**
     * Memuat transaksi dari path tertentu dengan try-with-resources.
     *
     * @param path path file sumber
     * @return daftar transaksi
     * @throws IOException jika file tidak dapat dibaca
     * @throws ClassNotFoundException jika class serialized tidak ditemukan
     */
    @SuppressWarnings("unchecked")
    public static ArrayList<Transaksi> muatTransaksiOrThrow(Path path)
            throws IOException, ClassNotFoundException {
        try (CompatibleObjectInputStream ois =
                     new CompatibleObjectInputStream(
                             new FileInputStream(path.toFile()))) {
            return (ArrayList<Transaksi>) ois.readObject();
        }
    }

    /**
     * Menyimpan mahasiswa ke path tertentu.
     *
     * @param path path file tujuan
     * @param data map mahasiswa
     * @throws IOException jika file tidak dapat ditulis
     */
    public static void simpanMahasiswaOrThrow(
            Path path,
            HashMap<String, Mahasiswa> data) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(path.toFile()))) {
            oos.writeObject(data);
        }
    }

    /**
     * Memuat mahasiswa dari path tertentu.
     *
     * @param path path file sumber
     * @return map mahasiswa
     * @throws IOException jika file tidak dapat dibaca
     * @throws ClassNotFoundException jika class serialized tidak ditemukan
     */
    @SuppressWarnings("unchecked")
    public static HashMap<String, Mahasiswa> muatMahasiswaOrThrow(Path path)
            throws IOException, ClassNotFoundException {
        try (CompatibleObjectInputStream ois =
                     new CompatibleObjectInputStream(
                             new FileInputStream(path.toFile()))) {
            return (HashMap<String, Mahasiswa>) ois.readObject();
        }
    }

    /**
     * Menyimpan dompet ke path tertentu.
     *
     * @param path path file tujuan
     * @param dompet dompet
     * @throws IOException jika file tidak dapat ditulis
     */
    public static void simpanDompetOrThrow(
            Path path,
            Dompet dompet) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(path.toFile()))) {
            oos.writeObject(dompet);
        }
    }

    /**
     * Memuat dompet dari path tertentu.
     *
     * @param path path file sumber
     * @return dompet
     * @throws IOException jika file tidak dapat dibaca
     * @throws ClassNotFoundException jika class serialized tidak ditemukan
     */
    public static Dompet muatDompetOrThrow(Path path)
            throws IOException, ClassNotFoundException {
        try (CompatibleObjectInputStream ois =
                     new CompatibleObjectInputStream(
                             new FileInputStream(path.toFile()))) {
            return (Dompet) ois.readObject();
        }
    }

    // =====================================================================
    // FILE I/O TEKS: TULIS LOG MENGGUNAKAN FileWriter (try-catch, .close())
    // =====================================================================

    /**
     * Menulis satu baris log aktivitas ke file log_aktivitas.txt
     * menggunakan FileWriter dengan mode append (true).
     *
     * Demonstrasi:
     * - FileWriter(String fileName, boolean append)
     * - try-catch untuk menangani IOException
     * - .close() secara eksplisit di blok finally
     */
    public static void tulisLog(String aktivitas) {
        FileWriter writer = null;
        try {
            // Membuat FileWriter dengan mode APPEND (parameter true)
            // agar log sebelumnya tidak terhapus
            writer = new FileWriter(FILE_LOG, true);

            // Format timestamp untuk setiap entri log
            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

            // Menulis baris log ke file
            writer.write("[" + timestamp + "] " + aktivitas + "\n");

            System.out.println("[LOG] Aktivitas tercatat ke " + FILE_LOG);

        } catch (IOException e) {
            System.out.println("[ERROR] Gagal menulis log: " + e.getMessage());
        } finally {
            // Menutup FileWriter secara EKSPLISIT dengan .close()
            try {
                if (writer != null) {
                    writer.close();
                }

            } catch (IOException e) {
                System.out.println("[ERROR] Gagal menutup FileWriter: " + e.getMessage());
            }
        }
    }

        /**
         * Menulis log dengan try-with-resources dan propagasi IOException.
         *
         * @param aktivitas aktivitas yang dicatat
         * @throws IOException jika log tidak dapat ditulis
         */
        public static void tulisLogOrThrow(String aktivitas) throws IOException {
            try (FileWriter writer = new FileWriter(FILE_LOG, true)) {
                String timestamp = LocalDateTime.now()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                writer.write("[" + timestamp + "] " + aktivitas + "\n");
            }
        }

    // =====================================================================
    // FILE I/O TEKS: BACA LOG MENGGUNAKAN File DAN Scanner
    // =====================================================================

    /**
     * Membaca dan menampilkan seluruh isi file log_aktivitas.txt
     * menggunakan java.io.File dan java.util.Scanner.
     *
     * Demonstrasi:
     * - new File(String pathname) untuk merepresentasikan file
     * - new Scanner(File source) untuk membaca file baris per baris
     * - .hasNextLine() dan .nextLine() untuk iterasi
     * - .close() pada Scanner
     */
    public static void bacaLog() {
        File file = new File(FILE_LOG);
        Scanner scanner = null;
        try {
            // Cek apakah file log sudah ada
            if (!file.exists()) {
                System.out.println("[INFO] File log belum ada. Belum ada aktivitas yang tercatat.");
                return;
            }

            // Membuat Scanner dari objek File untuk membaca isi file
            scanner = new Scanner(file);

            System.out.println();
            System.out.println("==================================================================");
            System.out.println("                    LOG AKTIVITAS APLIKASI                        ");
            System.out.println("        (Dibaca dari " + FILE_LOG + " menggunakan Scanner)        ");
            System.out.println("==================================================================");

            int nomorBaris = 1;
            // Membaca file baris per baris menggunakan .hasNextLine() dan .nextLine()
            while (scanner.hasNextLine()) {
                String baris = scanner.nextLine();
                System.out.println(nomorBaris + ". " + baris);
                nomorBaris++;
            }

            if (nomorBaris == 1) {
                System.out.println("[INFO] File log kosong, belum ada entri.");
            }

            System.out.println("==================================================================");
            System.out.println("Total entri log: " + (nomorBaris - 1));

        } catch (FileNotFoundException e) {
            System.out.println("[ERROR] File log tidak ditemukan: " + e.getMessage());
        } finally {
            // Menutup Scanner secara eksplisit
            if (scanner != null) {
                scanner.close();
            }
        }
    }

    /**
     * Membaca hanya entri log milik NPM tertentu.
     *
     * File log lama memang masih berupa satu file gabungan. Karena itu,
     * pembacaan dari halaman GUI wajib menggunakan method ini agar aktivitas
     * akun lain tidak pernah dikirim ke layar pengguna yang sedang login.
     * Baris tanpa NPM sengaja diabaikan karena tidak dapat dibuktikan sebagai
     * bagian dari sesi akun aktif.
     *
     * @param npm NPM akun yang sedang login
     * @return entri log yang cocok, sudah diberi nomor urut tampilan
     */
    public static String bacaLogUntukNpm(String npm) {
        if (npm == null || npm.trim().isEmpty()) {
            return "[INFO] Tidak ada sesi login aktif.";
        }

        File file = new File(FILE_LOG);
        if (!file.exists()) {
            return "[INFO] File log_aktivitas.txt belum ada.";
        }

        String npmBersih = npm.trim();
        Pattern polaNpm = Pattern.compile("(^|\\D)" + Pattern.quote(npmBersih) + "(\\D|$)");
        StringBuilder sb = new StringBuilder();
        int nomorBaris = 1;

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String baris = scanner.nextLine();
                // Mendukung format lama: NPM=123 dan (123), tanpa cocok
                // sebagian dengan NPM akun lain.
                if (polaNpm.matcher(baris).find()) {
                    sb.append(nomorBaris++).append(". ").append(baris).append("\n");
                }
            }
        } catch (IOException e) {
            return "[ERROR] Gagal membaca log akun: " + e.getMessage();
        }

        return sb.length() == 0
                ? "[INFO] Belum ada aktivitas untuk akun NPM " + npmBersih + "."
                : sb.toString();
    }

    // =====================================================================
    // SERIALIZATION: SIMPAN OBJEK KE FILE .ser
    // Menggunakan FileOutputStream dan ObjectOutputStream (.writeObject())
    // =====================================================================

    /**
     * Menyimpan ArrayList<Transaksi> ke file data_transaksi.ser.
     *
     * Demonstrasi:
     * - new FileOutputStream(String name) untuk membuat output stream ke file
     * - new ObjectOutputStream(OutputStream out) untuk membungkus stream
     * - .writeObject(Object obj) untuk menulis seluruh ArrayList sebagai satu objek
     * - try-catch-finally dengan .close()
     */
    public static void simpanTransaksi(ArrayList<Transaksi> daftar) {
        ObjectOutputStream oos = null;
        try {
            // Membuat chain: FileOutputStream -> ObjectOutputStream
            FileOutputStream fos = new FileOutputStream(FILE_TRANSAKSI);
            oos = new ObjectOutputStream(fos);

            // Menulis seluruh ArrayList sebagai satu objek menggunakan .writeObject()
            oos.writeObject(daftar);

            System.out.println("[SERIALIZATION] " + daftar.size()
                    + " data transaksi berhasil disimpan ke " + FILE_TRANSAKSI);

        } catch (IOException e) {
            System.out.println("[ERROR] Gagal menyimpan data transaksi: " + e.getMessage());
        } finally {
            try {
                if (oos != null) {
                    oos.close();
                }
            } catch (IOException e) {
                System.out.println("[ERROR] Gagal menutup ObjectOutputStream: " + e.getMessage());
            }
        }
    }

    /**
     * Menyimpan HashMap<String, Mahasiswa> ke file data_mahasiswa.ser.
     *
     * Demonstrasi:
     * - FileOutputStream + ObjectOutputStream
     * - .writeObject() untuk menyimpan HashMap beserta semua objek Mahasiswa di dalamnya
     */
    public static void simpanMahasiswa(HashMap<String, Mahasiswa> data) {
        ObjectOutputStream oos = null;
        try {
            FileOutputStream fos = new FileOutputStream(FILE_MAHASISWA);
            oos = new ObjectOutputStream(fos);

            // Menyimpan HashMap dengan .writeObject()
            oos.writeObject(data);

            System.out.println("[SERIALIZATION] " + data.size()
                    + " data mahasiswa berhasil disimpan ke " + FILE_MAHASISWA);

        } catch (IOException e) {
            System.out.println("[ERROR] Gagal menyimpan data mahasiswa: " + e.getMessage());
        } finally {
            try {
                if (oos != null) {
                    oos.close();
                }
            } catch (IOException e) {
                System.out.println("[ERROR] Gagal menutup ObjectOutputStream: " + e.getMessage());
            }
        }
    }

    /**
     * Menyimpan objek Dompet ke file data_dompet.ser.
     *
     * Demonstrasi:
     * - FileOutputStream + ObjectOutputStream + .writeObject()
     * - Objek Dompet harus implements Serializable
     */
    public static void simpanDompet(Dompet dompet) {
        ObjectOutputStream oos = null;
        try {
            FileOutputStream fos = new FileOutputStream(FILE_DOMPET);
            oos = new ObjectOutputStream(fos);

            oos.writeObject(dompet);

            System.out.println("[SERIALIZATION] Data dompet berhasil disimpan ke "
                    + FILE_DOMPET + " (Saldo: Rp" + dompet.getSaldo() + ")");

        } catch (IOException e) {
            System.out.println("[ERROR] Gagal menyimpan data dompet: " + e.getMessage());
        } finally {
            try {
                if (oos != null) {
                    oos.close();
                }
            } catch (IOException e) {
                System.out.println("[ERROR] Gagal menutup ObjectOutputStream: " + e.getMessage());
            }
        }
    }

    /**
     * Menyimpan SEMUA data sekaligus (transaksi, mahasiswa, dompet)
     * ke masing-masing file .ser menggunakan Serialization.
     */
    public static void simpanSemuaData(ArrayList<Transaksi> transaksi,
                                        HashMap<String, Mahasiswa> mahasiswa,
                                        Dompet dompet) {
        System.out.println();
        System.out.println("----------------------------------------------");
        System.out.println("  PROSES SERIALIZATION: Menyimpan semua data  ");
        System.out.println("----------------------------------------------");
        simpanTransaksi(transaksi);
        simpanMahasiswa(mahasiswa);
        simpanDompet(dompet);
        tulisLog("SERIALIZATION: Semua data berhasil disimpan ke file .ser");
        System.out.println("----------------------------------------------");
        System.out.println("  Semua data berhasil di-serialize ke file!   ");
        System.out.println("----------------------------------------------");
    }

    // =====================================================================
    // DESERIALIZATION: MUAT OBJEK DARI FILE .ser
    // Menggunakan FileInputStream dan ObjectInputStream (.readObject())
    // =====================================================================

    /**
     * Memuat ArrayList<Transaksi> dari file data_transaksi.ser.
     *
     * Demonstrasi:
     * - new File(String) untuk cek keberadaan file
     * - new FileInputStream(File) untuk membuat input stream dari file
     * - new ObjectInputStream(InputStream) untuk membungkus stream
     * - .readObject() untuk membaca objek dari file (casting ke tipe asli)
     * - try-catch menangani IOException dan ClassNotFoundException
     *
     * @return ArrayList<Transaksi> yang dimuat, atau null jika file tidak ada
     */
    @SuppressWarnings("unchecked")
    public static ArrayList<Transaksi> muatTransaksi() {
        ObjectInputStream ois = null;
        try {
            File file = new File(FILE_TRANSAKSI);
            if (!file.exists()) {
                System.out.println("[INFO] File " + FILE_TRANSAKSI
                        + " tidak ditemukan. Menggunakan data default.");
                return null;
            }

            // Membuat chain: FileInputStream -> ObjectInputStream
            FileInputStream fis = new FileInputStream(file);
            ois = new CompatibleObjectInputStream(fis);

            // Membaca objek dari file menggunakan .readObject() dan casting
            ArrayList<Transaksi> daftar = (ArrayList<Transaksi>) ois.readObject();

            System.out.println("[DESERIALIZATION] " + daftar.size()
                    + " data transaksi berhasil dimuat dari " + FILE_TRANSAKSI);
            return daftar;

        } catch (FileNotFoundException e) {
            System.out.println("[INFO] File transaksi belum ada, menggunakan data default.");
        } catch (IOException e) {
            System.out.println("[ERROR] Gagal membaca file transaksi: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.out.println("[ERROR] Class tidak ditemukan saat deserialization: " + e.getMessage());
        } finally {
            try {
                if (ois != null) {
                    ois.close();
                }
            } catch (IOException e) {
                System.out.println("[ERROR] Gagal menutup ObjectInputStream: " + e.getMessage());
            }
        }
        return null;
    }

    /**
     * Memuat HashMap<String, Mahasiswa> dari file data_mahasiswa.ser.
     *
     * Demonstrasi:
     * - FileInputStream + ObjectInputStream + .readObject()
     * - Casting hasil .readObject() ke HashMap<String, Mahasiswa>
     *
     * @return HashMap yang dimuat, atau null jika file tidak ada
     */
    @SuppressWarnings("unchecked")
    public static HashMap<String, Mahasiswa> muatMahasiswa() {
        ObjectInputStream ois = null;
        try {
            File file = new File(FILE_MAHASISWA);
            if (!file.exists()) {
                System.out.println("[INFO] File " + FILE_MAHASISWA
                        + " tidak ditemukan. Menggunakan data default.");
                return null;
            }

            FileInputStream fis = new FileInputStream(file);
            ois = new CompatibleObjectInputStream(fis);

            // Membaca HashMap dari file menggunakan .readObject()
            HashMap<String, Mahasiswa> data = (HashMap<String, Mahasiswa>) ois.readObject();

            System.out.println("[DESERIALIZATION] " + data.size()
                    + " data mahasiswa berhasil dimuat dari " + FILE_MAHASISWA);
            return data;

        } catch (FileNotFoundException e) {
            System.out.println("[INFO] File mahasiswa belum ada, menggunakan data default.");
        } catch (IOException e) {
            System.out.println("[ERROR] Gagal membaca file mahasiswa: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.out.println("[ERROR] Class tidak ditemukan saat deserialization: " + e.getMessage());
        } finally {
            try {
                if (ois != null) {
                    ois.close();
                }
            } catch (IOException e) {
                System.out.println("[ERROR] Gagal menutup ObjectInputStream: " + e.getMessage());
            }
        }
        return null;
    }

    /**
     * Memuat objek Dompet dari file data_dompet.ser.
     *
     * Demonstrasi:
     * - FileInputStream + ObjectInputStream + .readObject()
     * - Casting hasil ke objek Dompet
     *
     * @return Dompet yang dimuat, atau null jika file tidak ada
     */
    public static Dompet muatDompet() {
        ObjectInputStream ois = null;
        try {
            File file = new File(FILE_DOMPET);
            if (!file.exists()) {
                System.out.println("[INFO] File " + FILE_DOMPET
                        + " tidak ditemukan. Menggunakan dompet baru.");
                return null;
            }

            FileInputStream fis = new FileInputStream(file);
            ois = new CompatibleObjectInputStream(fis);

            // Membaca objek Dompet menggunakan .readObject()
            Dompet dompet = (Dompet) ois.readObject();

            System.out.println("[DESERIALIZATION] Data dompet berhasil dimuat dari "
                    + FILE_DOMPET + " (Saldo: Rp" + dompet.getSaldo() + ")");
            return dompet;

        } catch (FileNotFoundException e) {
            System.out.println("[INFO] File dompet belum ada, menggunakan dompet baru.");
        } catch (IOException e) {
            System.out.println("[ERROR] Gagal membaca file dompet: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.out.println("[ERROR] Class tidak ditemukan saat deserialization: " + e.getMessage());
        } finally {
            try {
                if (ois != null) {
                    ois.close();
                }
            } catch (IOException e) {
                System.out.println("[ERROR] Gagal menutup ObjectInputStream: " + e.getMessage());
            }
        }
        return null;
    }

    /**
     * Mengecek apakah ada file data tersimpan dari sesi sebelumnya.
     *
     * @return true jika file transaksi DAN mahasiswa ada
     */
    public static boolean adaDataTersimpan() {
        File fTransaksi = new File(FILE_TRANSAKSI);
        File fMahasiswa = new File(FILE_MAHASISWA);
        return fTransaksi.exists() && fMahasiswa.exists();
    }
}

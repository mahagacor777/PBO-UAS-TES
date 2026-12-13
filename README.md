# Pencatatan Keuangan Mahasiswa

Aplikasi desktop dan CLI untuk mencatat pemasukan serta pengeluaran mahasiswa secara terpisah per NPM. Proyek ini dibuat sebagai contoh penerapan konsep OOP, collection, exception handling, serialisasi, serta JavaFX dalam konteks akademik.

Aplikasi memiliki dua mode:

- **Mode GUI JavaFX**: antarmuka 12 halaman dengan autentikasi, dashboard, tambah transaksi, riwayat, detail, statistik, simulasi association, profil, direktori mahasiswa, laporan, dan manajemen file.
- **Mode CLI**: menu terminal interaktif dengan fitur tambah, pencarian, statistik, pengelolaan mahasiswa, association, serialisasi, dan pembacaan log.

## Fitur Utama

- Login dan registrasi mahasiswa berbasis NPM serta password.
- Pencatatan pemasukan dan pengeluaran yang terisolasi per mahasiswa.
- ID transaksi urut per mahasiswa (`TX-1`, `TX-2`, dan seterusnya).
- Simulasi `TransaksiAssociation` yang memperbarui saldo dompet satu kali per transaksi.
- Pencegahan association ganda dan pengecekan saldo cukup untuk pengeluaran.
- Dashboard dan statistik pemasukan, pengeluaran, saldo awal, serta mutasi transaksi yang sudah diproses.
- Riwayat transaksi, pencarian, detail transaksi, dan navigasi langsung ke Simulasi Association.
- Formulir FXML dengan `@FXML`, `initialize()`, validasi input, event handling, Alert, dan Dialog.
- Ekspor laporan ke file teks.
- Persistensi data melalui file `.ser` dan pencatatan aktivitas melalui `log_aktivitas.txt`.
- Kompatibilitas deserialisasi untuk data lama dengan nama package sebelumnya.

## Arsitektur dan Struktur Proyek

Proyek menggunakan struktur Maven standar:

```text
Pencatatan_keuangan_mahasiswa/
├── pom.xml
├── src/
│   └── main/
│       ├── java/
│       │   └── com/mycompany/pencatatan_keuangan_mahasiswa/
│       │       ├── ui/
│       │       ├── controller/
│       │       └── logic/
│       └── resources/
│           └── com/mycompany/pencatatan_keuangan_mahasiswa/
├── data_transaksi.ser
├── data_mahasiswa.ser
├── data_dompet.ser
└── log_aktivitas.txt
```
## Workflow Project
[![Architecture diagram](https://gitdiagram.com/diagram-badge.svg)](https://gitdiagram.com/mahagacor777/pbo-uas-tes?utm_source=readme&utm_medium=badge)
[![Architecture diagram of mahagacor777/pbo-uas-tes](https://gitdiagram.com/mahagacor777/pbo-uas-tes/diagram.png)](https://gitdiagram.com/mahagacor777/pbo-uas-tes?utm_source=readme&utm_medium=picture)

### Package `ui`

- `Launcher.java`: entry point GUI yang menjalankan `Application.launch(...)`.
- `KeuanganJavaFXApp.java`: Application JavaFX utama, routing halaman, shell, dan stylesheet.
- `AuthPages.java`: halaman login dan registrasi.
- `CorePages.java`: dashboard, tambah transaksi, daftar, dan detail transaksi.
- `FeaturePages.java`: statistik, association, profil, direktori, laporan, dan manajemen file.
- `FormTambahTransaksiController.java`: Controller untuk formulir FXML.

### Package `controller`

- `AppSession.java`: state sesi mahasiswa, transaksi terpilih, dan operasi GUI.
- `TransaksiAssociation.java`: proses association antara mahasiswa dan transaksi.
- `ValidasiTransaksi.java`: kontrak validasi nominal transaksi.
- `CetakLaporan.java`: kontrak pencetakan struk digital.

### Package `logic`

- `Mahasiswa.java`: data mahasiswa dan composition terhadap `Dompet`.
- `Dompet.java`: saldo, saldo awal, deposit, dan withdraw.
- `Transaksi.java`: superclass abstrak untuk transaksi.
- `Pemasukan.java`: transaksi pemasukan.
- `Pengeluaran.java`: transaksi pengeluaran.
- `KeuanganException.java`: exception khusus domain.
- `Pencatatan_keuangan_mahasiswa.java`: entry point mode CLI dan data/logic backend.
- `FileManager.java`: serialisasi, deserialisasi, serta pembacaan/penulisan log.

### Konsep OOP yang diterapkan

- **Inheritance**: `Pemasukan` dan `Pengeluaran` mewarisi `Transaksi`.
- **Polymorphism**: `prosesSpesifik()` dan `tampilkanInfo()` dipanggil melalui tipe `Transaksi`.
- **Composition**: setiap `Mahasiswa` memiliki objek `Dompet`.
- **Aggregation**: `Pencatatan_keuangan_mahasiswa` mengelola `ArrayList<Transaksi>` dan `HashMap<String, Mahasiswa>`.
- **Association**: `TransaksiAssociation` menghubungkan `Mahasiswa` dengan `Transaksi`.
- **Exception Handling**: `KeuanganException`, `try-catch`, dan validasi input.
- **Collection**: `ArrayList` untuk transaksi dan `HashMap` untuk mahasiswa.
- **Serialization**: `Serializable`, `ObjectOutputStream`, dan `ObjectInputStream`.

## Prasyarat Sistem

| Komponen | Konfigurasi Proyek |
|---|---|
| JDK | **JDK 26** (`maven.compiler.release` bernilai `26`) |
| Apache Maven | Maven yang dapat dijalankan melalui perintah `mvn`; POM tidak mengunci versi Maven |
| JavaFX | **21.0.2** melalui dependency `javafx-controls` dan `javafx-fxml` |
| JavaFX Maven Plugin | `org.openjfx:javafx-maven-plugin:0.0.8` |

JavaFX tidak perlu diunduh secara terpisah untuk menjalankan Maven karena dependency JavaFX dikelola oleh Maven.

Periksa versi yang tersedia:

```bash
java -version
mvn -version
```

## Instalasi dan Menjalankan

### 1. Clone repository

```bash
git clone https://github.com/mahagacor777/PBO-UAS-TES.git
cd PBO-UAS-TES
```

### 2. Build proyek

```bash
mvn clean compile
```

Perintah tersebut menghapus hasil build lama, menyalin resource, dan mengompilasi seluruh source Java.

### 3. Jalankan Mode GUI JavaFX

Gunakan perintah berikut dari root proyek:

```bash
mvn clean javafx:run
```

Konfigurasi `javafx-maven-plugin` pada `pom.xml` mengarahkan aplikasi ke:

```text
com.mycompany.pencatatan_keuangan_mahasiswa.ui.Launcher
```

Gunakan `Launcher` sebagai main class saat menjalankan melalui IDE. `Launcher` menghindari kendala modul JavaFX saat `KeuanganJavaFXApp` dijalankan langsung.

#### Menjalankan melalui IDE

- **NetBeans / IntelliJ / VS Code**:
  1. Buka folder proyek sebagai Maven project.
  2. Pilih `Launcher.java`.
  3. Jalankan `main(String[] args)`.
- Jika IDE meminta main class, gunakan:

```text
com.mycompany.pencatatan_keuangan_mahasiswa.ui.Launcher
```

### 4. Jalankan Mode CLI

Pertama, build proyek:

```bash
mvn clean compile
```

Kemudian jalankan kelas CLI:

```bash
java -cp target/classes com.mycompany.pencatatan_keuangan_mahasiswa.logic.Pencatatan_keuangan_mahasiswa
```

Pada Windows PowerShell, perintah yang sama dapat digunakan karena Java menerima `target/classes` sebagai path classpath.

Mode CLI meminta NPM saat startup dan menampilkan menu angka `1` sampai `9`.

## Akun Uji Coba dan Data Awal

Saat **tidak ada file `.ser` yang dapat dimuat**, `Pencatatan_keuangan_mahasiswa.isiDataDummy()` membuat tiga akun berikut:

| NPM | Nama | Jurusan | Password GUI |
|---|---|---|---|
| `2517051026` | Chalilaika Novikri | Imu Komputer | `1234` |
| `23081010002` | Ahmad Fauzi | Sistem Informasi | `1234` |
| `23081010003` | Siti Aisyah | Teknik Komputer | `1234` |

Catatan:

- Password default `1234` digunakan oleh constructor `Mahasiswa` untuk akun dummy.
- Login GUI memerlukan NPM dan password.
- Login CLI hanya meminta NPM; password tidak diminta pada mode CLI.
- Menekan Enter pada prompt NPM CLI menggunakan akun `2517051026` jika akun tersebut tersedia.
- Akun baru dapat didaftarkan dari halaman registrasi GUI atau menu kelola mahasiswa CLI.

## Penyimpanan Data dan Reset

File persistensi berada pada direktori kerja aplikasi, yaitu root proyek saat dijalankan dari terminal.

| File | Fungsi |
|---|---|
| `data_transaksi.ser` | Menyimpan `ArrayList<Transaksi>` |
| `data_mahasiswa.ser` | Menyimpan `HashMap<String, Mahasiswa>` beserta data mahasiswa/dompet |
| `data_dompet.ser` | Menyimpan objek dompet untuk kompatibilitas data lama/system wallet |
| `log_aktivitas.txt` | Menyimpan log aktivitas aplikasi dalam format teks |

Saat startup:

1. `FileManager` mencoba memuat ketiga file `.ser`.
2. Data lama dipetakan ke package `logic`/`controller` bila diperlukan.
3. Data lama dimigrasikan, termasuk pemilik transaksi dan saldo awal.
4. ID transaksi dinormalisasi menjadi urutan `1..n` per mahasiswa.
5. Jika tidak ada data `.ser`, aplikasi membuat data dummy.

### Reset ke data awal

Backup data terlebih dahulu jika diperlukan. Setelah itu hapus file persistensi:

#### Linux/macOS

```bash
rm -f data_transaksi.ser data_mahasiswa.ser data_dompet.ser log_aktivitas.txt
```

#### Windows PowerShell

```powershell
Remove-Item data_transaksi.ser, data_mahasiswa.ser, data_dompet.ser, log_aktivitas.txt -ErrorAction SilentlyContinue
```

Kemudian jalankan GUI atau CLI lagi. Karena tidak ada file `.ser`, aplikasi akan membuat data dummy.

> Karena file `.ser` dan `log_aktivitas.txt` dapat dilacak oleh Git, jangan melakukan reset apabila perubahan data tersebut tidak ingin dibuang. Gunakan backup atau `git restore` hanya jika memang ingin mengembalikan file yang dilacak ke versi Git.

## Troubleshooting

### `mvn` tidak dikenali

- Pastikan Apache Maven terpasang.
- Pastikan folder `bin` Maven ada pada `PATH`.
- Buka terminal baru setelah mengubah environment variable.

### Error `release version 26 not supported`

`pom.xml` menggunakan:

```xml
<maven.compiler.release>26</maven.compiler.release>
```

Pastikan JDK 26 digunakan. Periksa:

```bash
java -version
```

Jika IDE masih memakai JDK lama, ubah Project SDK/Java Platform IDE ke JDK 26.

### JavaFX error atau aplikasi tidak terbuka

- Jalankan melalui:

```bash
mvn clean javafx:run
```

- Saat menjalankan dari IDE, pilih main class `ui.Launcher`, bukan `KeuanganJavaFXApp` secara langsung.
- `Launcher` menjalankan `Application.launch(KeuanganJavaFXApp.class, args)` agar JavaFX dapat dimulai dengan benar.

### FXML tidak ditemukan

Pastikan file berikut tersedia:

```text
src/main/resources/com/mycompany/pencatatan_keuangan_mahasiswa/FormTambahTransaksi.fxml
```

Jalankan `mvn clean compile` agar resource disalin ke `target/classes`. Jika menjalankan melalui IDE, pastikan folder `src/main/resources` ditandai sebagai resources Maven.

### Data `.ser` lama gagal dimuat

- Jangan menghapus file `.ser` sebelum membuat backup.
- `FileManager` memiliki pemetaan kompatibilitas untuk nama class package lama.
- Jika data tetap tidak dapat dibaca, lakukan reset data ke kondisi dummy sesuai bagian reset.

### Proses association ditolak

Association menolak transaksi yang:

- Sudah pernah diproses.
- Bukan milik mahasiswa aktif.
- Memiliki nominal tidak valid.
- Pengeluarannya melebihi saldo dompet.

Pesan penolakan ditampilkan pada GUI maupun terminal dan tidak mengubah saldo jika proses gagal.

## Struktur Entry Point

| Mode | Kelas | Perintah |
|---|---|---|
| GUI JavaFX | `com.mycompany.pencatatan_keuangan_mahasiswa.ui.Launcher` | `mvn clean javafx:run` |
| CLI | `com.mycompany.pencatatan_keuangan_mahasiswa.logic.Pencatatan_keuangan_mahasiswa` | `java -cp target/classes ...Pencatatan_keuangan_mahasiswa` |

## Lisensi

Repositori ini tidak menyertakan file lisensi tambahan pada kondisi proyek saat ini.

# Pencatatan Keuangan Mahasiswa

Aplikasi JavaFX dan CLI untuk mencatat pemasukan serta pengeluaran mahasiswa secara terisolasi per NPM. Proyek ini menerapkan arsitektur MVC, Separation of Concerns (SoC), refactoring, validasi domain, persistence file, dan pengujian model.

## Mode Aplikasi

- **GUI JavaFX**: aplikasi 12 halaman dengan login, registrasi, dashboard, tambah transaksi, riwayat, detail, statistik, association, profil, direktori, laporan, dan manajemen file.
- **CLI**: menu terminal interaktif untuk transaksi, pencarian, statistik, mahasiswa, association, serialisasi, dan log.

## Fitur Utama

- Login/registrasi NPM dan password.
- Pemasukan dan pengeluaran terisolasi per mahasiswa.
- ID transaksi urut per mahasiswa (`TX-1`, `TX-2`, ...).
- `TransaksiAssociation` memperbarui saldo dompet satu kali per transaksi.
- Pencegahan association ganda dan pengecekan saldo cukup.
- Dashboard/statistik dengan saldo awal dan mutasi diproses.
- Navigasi langsung dari tambah transaksi atau riwayat ke Simulasi Association.
- Formulir FXML dengan `@FXML`, `initialize()`, event, validasi, Alert, dan Dialog.
- Persistensi `.ser`, log `.txt`, serta kompatibilitas data lama.

## Arsitektur MVC

```text
src/main/java/com/mycompany/pencatatan_keuangan_mahasiswa/
├── model/       # Domain, validasi, collection, persistence
├── view/        # JavaFX Application dan halaman UI
└── controller/  # Session, FXML Controller, CLI controller

src/main/resources/com/mycompany/pencatatan_keuangan_mahasiswa/
├── FormTambahTransaksi.fxml
└── style.css

src/test/java/com/mycompany/pencatatan_keuangan_mahasiswa/test/
└── ModelTest.java
```
## Workflow Project
[![Architecture diagram](https://gitdiagram.com/diagram-badge.svg)](https://gitdiagram.com/mahagacor777/pbo-uas-tes?utm_source=readme&utm_medium=badge)
[![Architecture diagram of mahagacor777/pbo-uas-tes](https://gitdiagram.com/mahagacor777/pbo-uas-tes/diagram.png)](https://gitdiagram.com/mahagacor777/pbo-uas-tes?utm_source=readme&utm_medium=picture)

### Paket `model`

Semua class model **bebas dari import `javafx.*`**.

- `Mahasiswa`, `Dompet`, `Transaksi`, `Pemasukan`, `Pengeluaran`.
- `KeuanganModel`: Single Source of Truth untuk state, validasi, integritas ID, duplikasi, dan persistensi.
- `FileManager`: serialisasi/deserialisasi dengan try-with-resources serta exception propagation.
- `TransaksiAssociation`, `ValidasiTransaksi`, `CetakLaporan`, `KeuanganException`.

`KeuanganModel` melindungi collection dengan `Collections.unmodifiableList(...)` dan `Collections.unmodifiableMap(...)`.

### Paket `view`

- `Launcher.java`: entry point GUI.
- `KeuanganJavaFXApp.java`: Application JavaFX, routing, scene, dan stylesheet.
- `AuthPages`, `CorePages`, `FeaturePages`: halaman UI programmatic.
- `FormTambahTransaksi.fxml`: dumb view; tidak berisi logika bisnis.

### Paket `controller`

- `AppSession`: session aplikasi dan dependency ke model.
- `FormTambahTransaksiController`: `@FXML`, `initialize()`, event, validasi UI, Alert/Dialog.
- `Pencatatan_keuangan_mahasiswa`: entry point CLI.

`KeuanganJavaFXApp` memakai `new FXMLLoader(...)` non-statis, `loader.getController()`, lalu menyuntikkan `AppSession` ke Controller.

## Konsep OOP

- **Inheritance**: `Pemasukan`/`Pengeluaran` mewarisi `Transaksi`.
- **Polymorphism**: method spesifik transaksi dipanggil melalui tipe abstrak.
- **Composition**: `Mahasiswa` memiliki `Dompet`.
- **Aggregation**: model mengelola `ArrayList<Transaksi>` dan `HashMap<String, Mahasiswa>`.
- **Association**: `TransaksiAssociation` menghubungkan mahasiswa dan transaksi.
- **Exception Handling**: `KeuanganException`, `IOException`, `ClassNotFoundException`.
- **Encapsulation**: collection getter read-only.
- **Serialization**: `Serializable`, `ObjectOutputStream`, `ObjectInputStream`.

## Prasyarat

| Komponen | Konfigurasi |
|---|---|
| JDK | JDK 26 (`maven.compiler.release=26`) |
| Maven | Apache Maven |
| JavaFX | JavaFX 21.0.2 |
| JavaFX Maven Plugin | `org.openjfx:javafx-maven-plugin:0.0.8` |

Periksa:

```bash
java -version
mvn -version
```

## Clone dan Build

```bash
git clone https://github.com/mahagacor777/PBO-UAS-TES.git
cd PBO-UAS-TES
mvn clean compile
```

## Menjalankan GUI JavaFX

```bash
mvn clean javafx:run
```

Main class GUI pada `pom.xml`:

```text
com.mycompany.pencatatan_keuangan_mahasiswa.view.Launcher
```

Melalui IDE, pilih `view.Launcher` sebagai main class. `Launcher` menjalankan `Application.launch(KeuanganJavaFXApp.class, args)`.

## Menjalankan CLI

```bash
mvn clean compile
java -cp target/classes com.mycompany.pencatatan_keuangan_mahasiswa.controller.Pencatatan_keuangan_mahasiswa
```

Windows PowerShell menggunakan `;` untuk classpath:

```powershell
java -cp "target/classes" com.mycompany.pencatatan_keuangan_mahasiswa.controller.Pencatatan_keuangan_mahasiswa
```

## Akun Dummy

Akun dibuat saat tidak ada file `.ser` yang dapat dimuat:

| NPM | Nama | Jurusan | Password GUI |
|---|---|---|---|
| `2517051026` | Chalilaika Novikri | Imu Komputer | `1234` |
| `23081010002` | Ahmad Fauzi | Sistem Informasi | `1234` |
| `23081010003` | Siti Aisyah | Teknik Komputer | `1234` |

CLI hanya meminta NPM. Enter pada prompt CLI menggunakan `2517051026` bila tersedia.

## Persistensi

File berada pada direktori kerja aplikasi:

| File | Fungsi |
|---|---|
| `data_transaksi.ser` | `ArrayList<Transaksi>` |
| `data_mahasiswa.ser` | `HashMap<String, Mahasiswa>` |
| `data_dompet.ser` | Dompet sistem/kompatibilitas |
| `log_aktivitas.txt` | Log aktivitas teks |

Saat startup, aplikasi memuat data, melakukan migrasi package lama, memperbaiki pemilik transaksi, dan menormalisasi ID `1..n` per mahasiswa.

### Reset data

Backup terlebih dahulu, lalu:

Linux/macOS:

```bash
rm -f data_transaksi.ser data_mahasiswa.ser data_dompet.ser log_aktivitas.txt
```

Windows PowerShell:

```powershell
Remove-Item data_transaksi.ser, data_mahasiswa.ser, data_dompet.ser, log_aktivitas.txt -ErrorAction SilentlyContinue
```

Jalankan aplikasi kembali untuk menghasilkan data dummy.

## Pengujian Model

`ModelTest` tidak membuka GUI dan menggunakan `assert`. Compile:

```bash
mvn clean test
```

Jalankan dengan assertions aktif:

Linux/macOS:

```bash
java -ea -cp "target/classes:target/test-classes" com.mycompany.pencatatan_keuangan_mahasiswa.test.ModelTest
```

Windows PowerShell:

```powershell
java -ea -cp "target/classes;target/test-classes" com.mycompany.pencatatan_keuangan_mahasiswa.test.ModelTest
```

Pengujian mencakup:

- Positive Test Case: tambah transaksi dan generator ID.
- Negative Test Case: nominal invalid dan ID duplikat.
- Encapsulation: getter collection harus memunculkan `UnsupportedOperationException`.
- Integration File I/O: simpan/muat `.dat` melalui try-with-resources.

## UI Black-Box Testing

Skenario minimum yang perlu diuji pada formulir FXML:

1. Input valid: isi 5 komponen, centang konfirmasi, klik OK pada confirmation, lalu pastikan transaksi tersimpan.
2. Kolom kosong: kosongkan keterangan atau nominal, pastikan WARNING dan data tidak tersimpan.
3. Nominal salah: masukkan `abc`, `0`, atau negatif, pastikan error visual dan tidak ada crash.
4. Duplikasi: ulangi tanggal, nominal, keterangan, tipe, dan kategori yang sama, pastikan model menolak.
5. Persistensi: simpan transaksi, tutup aplikasi, jalankan kembali, lalu pastikan data dan ID tetap konsisten.

## Checklist Code Review MVC

1. **Model bebas JavaFX**: paket `model` tidak mengandung import `javafx.*`.
2. **View dumb**: FXML tidak mengandung logika bisnis.
3. **Dependency Injection**: Controller menerima objek Model/Session melalui setter dari `loader.getController()`.
4. **Encapsulation**: getter collection read-only.
5. **Error handling**: exception I/O/validasi tidak ditangkap secara diam-diam dan ditampilkan melalui status/Alert.

## Troubleshooting

### `mvn` tidak dikenali

Pasang Maven pada `PATH`, lalu buka terminal baru.

### `release version 26 not supported`

Gunakan JDK 26 dan pilih JDK 26 sebagai Project SDK/Java Platform IDE.

### JavaFX tidak terbuka

Gunakan `mvn clean javafx:run` atau pilih `view.Launcher` pada IDE.

### FXML tidak ditemukan

Pastikan file ada pada:

```text
src/main/resources/com/mycompany/pencatatan_keuangan_mahasiswa/FormTambahTransaksi.fxml
```

Jalankan `mvn clean compile` agar resource disalin ke `target/classes`.

### File `.ser` lama gagal dimuat

Backup file terlebih dahulu. `FileManager` memetakan class package lama ke package `model`.

## Lisensi

Repositori saat ini tidak menyertakan file lisensi tambahan.

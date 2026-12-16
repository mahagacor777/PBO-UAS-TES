# Pembagian Tugas UAS PBO — Pencatatan Keuangan Mahasiswa

## 1. Judul dan Deskripsi Aplikasi

**Pencatatan Keuangan Mahasiswa** adalah aplikasi berbasis Java dan JavaFX untuk mencatat pemasukan serta pengeluaran mahasiswa secara terpisah berdasarkan NPM. Pengguna dapat mendaftar dan masuk, mencatat transaksi, melihat riwayat dan statistik, memproses transaksi ke dompet pribadi, mengelola profil, serta membuat laporan dan mengelola data tersimpan.

Data aplikasi disimpan menggunakan serialisasi Java ke file `.ser`; aktivitas dan laporan juga dapat disimpan ke file `.txt`. Antarmuka grafis terdiri atas 12 halaman. Proyek juga memiliki mode CLI, tetapi pembagian halaman dan panduan presentasi di dokumen ini berfokus pada aplikasi JavaFX.

## 2. Anggota Kelompok



| Urutan | Nama | NPM |
|---:|---|---|
| 1 | Zalika Alhena Dinar Setiawan | `[Isi NPM Zalika]` |
| 2 | Tessa Aufi Muzakiah | `[Isi NPM Tessa]` |
| 3 |Chalilaika Novikri | `[2517051026]` |
| 4 | Fajri Ramadhan | `[Isi NPM Fajri]` |

## 3. Struktur Proyek dan Teknologi

### Struktur folder dengan SoC dan MVC

```text
PBO-UAS-TES/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/mycompany/pencatatan_keuangan_mahasiswa/
│   │   │   ├── controller/
│   │   │   │   ├── AppSession.java
│   │   │   │   ├── FormTambahTransaksiController.java
│   │   │   │   └── Pencatatan_keuangan_mahasiswa.java
│   │   │   ├── model/
│   │   │   │   ├── KeuanganModel.java
│   │   │   │   ├── Mahasiswa.java
│   │   │   │   ├── Dompet.java
│   │   │   │   ├── Transaksi.java
│   │   │   │   ├── Pemasukan.java
│   │   │   │   ├── Pengeluaran.java
│   │   │   │   ├── TransaksiAssociation.java
│   │   │   │   ├── ValidasiTransaksi.java
│   │   │   │   ├── CetakLaporan.java
│   │   │   │   ├── FileManager.java
│   │   │   │   └── KeuanganException.java
│   │   │   └── view/
│   │   │       ├── Launcher.java
│   │   │       ├── KeuanganJavaFXApp.java
│   │   │       ├── AuthPages.java
│   │   │       ├── CorePages.java
│   │   │       └── FeaturePages.java
│   │   ├── resources/com/mycompany/pencatatan_keuangan_mahasiswa/
│   │   │   ├── FormTambahTransaksi.fxml
│   │   │   └── style.css
│   │   └── ...
│   └── test/java/com/mycompany/pencatatan_keuangan_mahasiswa/test/
│       └── ModelTest.java
└── README.md
```

**Catatan arsitektur:** proyek saat ini tidak mempunyai folder/paket terpisah bernama `service` atau `util`. Logika domain dan persistensi berada terutama di `model` (`KeuanganModel`, `TransaksiAssociation`, `FileManager`), sedangkan state sesi, alur autentikasi, dan penghubung ke model berada di `controller/AppSession.java`. Tidak semua layar mempunyai class Controller sendiri: sebagian layar dibangun secara programatik di kelas `view`; formulir tambah transaksi memakai FXML dan `FormTambahTransaksiController`.

### Teknologi sesuai `pom.xml`

| Teknologi | Konfigurasi |
|---|---|
| Bahasa Java | Target kompilasi `maven.compiler.release` **26** |
| JavaFX | **21.0.2**, dependency `javafx-controls` dan `javafx-fxml` |
| Build | Apache Maven |
| JavaFX Maven Plugin | `org.openjfx:javafx-maven-plugin:0.0.8` |
| Entry point GUI | `com.mycompany.pencatatan_keuangan_mahasiswa.view.Launcher` |
| Penyimpanan | Serialisasi Java `.ser` dan file teks `.txt` |

Pastikan JDK yang terpasang mendukung Java 26, karena `pom.xml` menetapkan release tersebut.

## 4. Arsitektur dan Alur Umum Aplikasi

1. `view/Launcher.java` menjalankan `KeuanganJavaFXApp`, turunan JavaFX `Application`.
2. `KeuanganJavaFXApp.start(...)` menginisialisasi `AppSession`, memasang scene, stylesheet, dan menampilkan halaman login.
3. Router `KeuanganJavaFXApp.navigateTo(...)` memilih halaman berdasarkan `AppSession.Page`. Halaman selain login dan registrasi dilindungi agar hanya dapat dibuka setelah login.
4. Halaman grafis berada pada `AuthPages`, `CorePages`, `FeaturePages`, atau file `FormTambahTransaksi.fxml`.
5. Aksi dari halaman memanggil fungsi di `AppSession`; operasi domain diteruskan ke `KeuanganModel`, `TransaksiAssociation`, dan kelas model lainnya.
6. `FileManager` menangani penyimpanan/pemuatan data serialisasi dan log. `AppSession` juga menyediakan operasi baca log dan ekspor laporan.

## 5. Penerapan Empat Pilar PBO

### Encapsulation (Enkapsulasi)

- `model/Transaksi.java`, `model/Mahasiswa.java`, dan `model/Dompet.java` menyimpan atribut sebagai `private` dan menyediakan method untuk membaca atau memperbarui data. Setter dapat menerapkan pemeriksaan nilai.
- `model/KeuanganModel.java` mengelola koleksi internal, antara lain `daftarTransaksi` dan `dataMahasiswa`. `getDaftarTransaksi()` mengembalikan `Collections.unmodifiableList(...)`, sedangkan `getDataMahasiswa()` mengembalikan `Collections.unmodifiableMap(...)`. Pemanggil tidak dapat mengubah koleksi internal secara langsung.
- `controller/AppSession.java` mengelola mahasiswa yang sedang login dan transaksi yang dipilih. `setTransaksiTerpilih(...)` memeriksa bahwa transaksi yang dipilih memang milik mahasiswa aktif.

### Inheritance (Pewarisan)

- `model/Transaksi.java` adalah kelas abstrak.
- `model/Pemasukan.java` dan `model/Pengeluaran.java` mewarisi `Transaksi` dengan `extends Transaksi`, menggunakan data/operasi umum transaksi dan menambahkan data khusus pemasukan atau pengeluaran.
- Kedua kelas turunan meng-override `prosesSpesifik()` untuk perilaku masing-masing jenis transaksi.

### Polymorphism (Polimorfisme)

- Objek pemasukan dan pengeluaran dapat disimpan dan digunakan melalui referensi bertipe `Transaksi`.
- `TransaksiAssociation.prosesAssociation(...)` memanggil `transaksi.prosesSpesifik()`. Implementasi yang dijalankan bergantung pada kelas nyata objek (pemasukan atau pengeluaran).
- `ValidasiTransaksi` diterapkan oleh kelas transaksi yang mendukung validasi nominal khusus; `KeuanganModel` dan `TransaksiAssociation` dapat melakukan validasi melalui tipe interface tersebut.

### Abstraction (Abstraksi)

- `Transaksi` mendefinisikan konsep umum transaksi dan method abstrak `prosesSpesifik()`. Kelas ini tidak dapat digunakan untuk membuat objek transaksi umum secara langsung; subclass memberikan perilaku konkretnya.
- Interface `ValidasiTransaksi` hanya menetapkan kontrak `validasiNominalData()`. Kelas implementasi menyediakan detail validasinya.
- Interface `CetakLaporan` menetapkan kontrak `cetakStrukDigital()` untuk perilaku struk yang didukung oleh kelas terkait.

## 6. Pembagian Tanggung Jawab

Pembagian dibuat seimbang: setiap anggota menjadi penanggung jawab utama **3 dari 12 halaman**, beserta file UI dan kode controller/model yang berhubungan langsung. Halaman-halaman memang berada di beberapa class `view` bersama; pembagian kepemilikan di bawah adalah tanggung jawab fitur dan pemahaman, bukan klaim bahwa setiap halaman memiliki file sendiri.

### Ringkasan halaman

| Anggota | Halaman yang menjadi tanggung jawab utama | Fokus presentasi |
|---|---|---|
| **Zalika** | 1. Login; 2. Registrasi; 3. Dashboard Ringkasan | Autentikasi, data akun, pembatasan akses, ringkasan keuangan |
| **Tessa** | 4. Tambah Transaksi; 5. Daftar & Riwayat; 6. Detail Transaksi | Validasi input, pembuatan transaksi, pencarian/filter, konteks transaksi terpilih |
| **Ical** | 7. Statistik & Analisis; 8. Simulasi Association & Dompet; 9. Profil Mahasiswa | Perhitungan/visualisasi, pemrosesan saldo, keamanan transaksi, pengelolaan profil |
| **Fajri** | 10. Direktori Mahasiswa; 11. Cetak & Pratinjau Laporan; 12. Manajemen File & Log | Privasi direktori, laporan, ekspor, serialisasi dan log aktivitas |

### Zalika — Login, Registrasi, dan Dashboard

**Halaman yang dimiliki**

1. **Login Mahasiswa** — input NPM dan password; menampilkan umpan balik saat autentikasi gagal dan meneruskan pengguna berhasil login ke dashboard.
2. **Registrasi Mahasiswa** — menerima NPM, nama, jurusan, password, dan konfirmasi password; menampilkan hasil validasi/registrasi.
3. **Dashboard Ringkasan** — merangkum saldo, pemasukan/pengeluaran yang sudah diproses, kondisi surplus/impas/defisit, aktivitas terakhir, dan aksi cepat.

**File dan class terkait**

- `view/AuthPages.java`: `buatHalamanLogin(...)` dan `buatHalamanRegistrasi(...)`.
- `view/CorePages.java`: `buatHalamanDashboard(...)`.
- `controller/AppSession.java`: `login(...)`, `register(...)`, `isLoggedIn()`, `getMahasiswaAktif()`, `getTransaksiUserAktif()`, dan method total/saldo pengguna.
- `model/Mahasiswa.java`: data dan perilaku akun mahasiswa.
- `model/KeuanganModel.java`: penyimpanan/validasi data mahasiswa dan transaksi.
- `model/KeuanganException.java`: kesalahan validasi domain yang ditampilkan sebagai umpan balik.
- `model/FileManager.java`: penyimpanan akun dan penulisan log saat registrasi/login.
- `view/KeuanganJavaFXApp.java`: router dan route guard, khususnya `navigateTo(...)`.

**Alur kerja dan bahan pemahaman**

- Tombol login memanggil `session.login(npm, password)`. `AppSession` memeriksa input, mencari mahasiswa berdasarkan NPM, memeriksa password, menetapkan sesi aktif, lalu mencatat aktivitas. Jika berhasil, halaman berpindah ke `DASHBOARD`; jika gagal, `KeuanganException` ditampilkan di halaman login.
- Registrasi memanggil `session.register(...)`. Method ini memeriksa field wajib, NPM duplikat, panjang password minimal, dan kecocokan konfirmasi. Setelah valid, objek `Mahasiswa` ditambahkan ke model dan data mahasiswa disimpan.
- Dashboard membaca data milik pengguna aktif dari `AppSession`. Total yang berstatus sudah diproses dibedakan dari total transaksi yang sekadar tercatat. Kartu aksi cepat meneruskan navigasi ke fitur lain.
- Router memblokir halaman selain login/registrasi jika tidak ada sesi login. Ini adalah pemeriksaan akses tingkat navigasi, bukan pengganti validasi di tiap operasi.

**Konsep PBO untuk tanya jawab**

- Enkapsulasi: `Mahasiswa` menyimpan data akun; `KeuanganModel` membatasi akses langsung ke map internal.
- Abstraksi pemisahan tugas: view menampilkan form dan umpan balik; `AppSession` menangani alur login/registrasi; model menyimpan entitas.
- Jelaskan kenapa login berhasil mengubah `mahasiswaAktif`, dan bagaimana route guard menggunakan `isLoggedIn()`.

### Tessa — Tambah, Daftar/Riwayat, dan Detail Transaksi

**Halaman yang dimiliki**

4. **Tambah Transaksi** — menerima tipe, nominal, kategori/sumber, tanggal, dan keterangan; menyimpan transaksi atas nama mahasiswa aktif.
5. **Daftar & Riwayat Transaksi** — menampilkan tabel transaksi pengguna, pencarian, filter tipe, dan aksi ke detail/association.
6. **Detail Transaksi** — menampilkan informasi lengkap transaksi terpilih dan status pemrosesan ke dompet.

**File dan class terkait**

- `resources/.../FormTambahTransaksi.fxml`: definisi form JavaFX dan `fx:controller`.
- `controller/FormTambahTransaksiController.java`: inisialisasi form, event, validasi input, parsing nominal, konfirmasi, dan reset.
- `view/CorePages.java`: `buatHalamanDaftarTransaksi(...)` dan `buatHalamanDetailTransaksi(...)`. File ini juga memiliki versi programatik `buatHalamanTambahTransaksi(...)`; router utama saat ini memuat halaman tambah melalui FXML.
- `view/KeuanganJavaFXApp.java`: `muatFormTambahTransaksiFXML()` memuat FXML dan mengirim `AppSession` serta callback ke controller.
- `controller/AppSession.java`: `tambahTransaksi(...)`, `getTransaksiUserAktif()`, `setTransaksiTerpilih(...)`, dan `getTransaksiTerpilih()`.
- `model/KeuanganModel.java`: `tambahTransaksi(...)`, validasi nominal/teks, pemeriksaan pemilik dan integritas ID.
- `model/Transaksi.java`, `model/Pemasukan.java`, dan `model/Pengeluaran.java`: struktur data dan tipe transaksi.
- `model/FileManager.java` dan `model/KeuanganException.java`: persistensi serta penanganan kegagalan domain.

**Alur kerja dan bahan pemahaman**

- `FXMLLoader` membaca `FormTambahTransaksi.fxml`, membuat `FormTambahTransaksiController`, lalu `KeuanganJavaFXApp` mengambil controller melalui `loader.getController()`. `session`, navigator, dan callback refresh diberikan melalui setter. Dengan demikian, injeksi dependensi yang digunakan proyek adalah setter injection setelah FXML dimuat.
- Controller memanggil `initialize()` untuk menyiapkan tanggal, tipe awal, kategori, dan event. `prosesSimpan()` menjalankan validasi form, membaca tipe dan nominal, meminta konfirmasi, lalu memanggil `session.tambahTransaksi(...)`.
- `AppSession` membuat `Pemasukan` atau `Pengeluaran`, menentukan ID berikutnya untuk pemilik, meneruskan transaksi ke model, menyimpan transaksi, dan mencatat log. Transaksi yang baru dibuat disimpan dalam sesi sebagai pilihan agar dapat diteruskan ke detail atau simulasi association.
- Daftar mengambil transaksi pengguna aktif, bukan seluruh transaksi. Pencarian dan filter memperbarui isi tabel. Aksi detail memasang transaksi terpilih di `AppSession`; halaman detail membaca pilihan itu dan menampilkan atributnya.
- Jika tidak ada transaksi yang dipilih, halaman detail menampilkan keadaan kosong dan tombol kembali.

**Konsep PBO untuk tanya jawab**

- Enkapsulasi: transaksi dimanipulasi lewat model/session; daftar model yang dikembalikan bersifat read-only.
- Inheritance: `Pemasukan` dan `Pengeluaran` adalah turunan `Transaksi`.
- Polimorfisme: tabel menerima `Transaksi`, lalu tampilan tipe/kategori membedakan implementasi konkretnya.
- Jelaskan perbedaan tugas view FXML, `FormTambahTransaksiController`, `AppSession`, dan `KeuanganModel`.

### Ical — Statistik, Association, dan Profil

**Halaman yang dimiliki**

7. **Statistik & Analisis** — menggambarkan pemasukan/pengeluaran yang telah diproses dan komposisi pengeluaran per kategori.
8. **Simulasi Association & Dompet** — memilih transaksi milik mahasiswa aktif, memprosesnya ke dompet, dan mencegah pemrosesan ganda.
9. **Profil Mahasiswa** — menampilkan data profil, mengganti password, dan logout.

**File dan class terkait**

- `view/FeaturePages.java`: `buatHalamanStatistik(...)`, `buatHalamanAssociation(...)`, dan `buatHalamanProfil(...)`.
- `controller/AppSession.java`: method total/saldo pengguna, `jalankanAssociation(...)`, `gantiPassword(...)`, `logout()`, dan pengelolaan transaksi terpilih.
- `model/TransaksiAssociation.java`: aturan pemilik, validasi, update dompet, dan penanda sudah diproses.
- `model/Dompet.java`: saldo, deposit, dan penarikan.
- `model/Transaksi.java`, `model/Pemasukan.java`, `model/Pengeluaran.java`, `model/ValidasiTransaksi.java`: tipe transaksi, pemrosesan khusus, serta kontrak validasi.
- `model/KeuanganModel.java`, `model/FileManager.java`, `model/Mahasiswa.java`, dan `model/KeuanganException.java`: state, persistensi, data pengguna, dan kesalahan domain.

**Alur kerja dan bahan pemahaman**

- Statistik membaca transaksi pengguna aktif melalui `AppSession`. Grafik hanya menghitung transaksi yang sudah diproses; data yang tercatat tetapi belum diproses dilaporkan terpisah.
- Halaman association memuat pilihan transaksi milik pengguna. Saat tombol proses ditekan, view meminta `session.jalankanAssociation(...)`.
- `AppSession` memeriksa sesi aktif dan memanggil `TransaksiAssociation.prosesAssociation(...)`. Association memeriksa nilai null, kepemilikan transaksi, dan status sudah diproses. Sesudah valid, objek transaksi menjalankan proses spesifik, nominal divalidasi, lalu pemasukan menambah saldo atau pengeluaran mengurangi saldo. Pengeluaran yang melebihi saldo dapat ditolak oleh `Dompet`.
- Setelah berhasil, transaksi ditandai sudah diproses dan state disimpan ke file. Penanda itu mencegah saldo berubah dua kali akibat transaksi yang sama.
- Profil menggunakan `session.gantiPassword(...)` yang mengecek password lama, panjang password baru, dan konfirmasi sebelum menyimpan. Logout menghapus pengguna dan transaksi terpilih dari sesi, lalu kembali ke login.

**Konsep PBO untuk tanya jawab**

- Association: `TransaksiAssociation` menghubungkan objek `Mahasiswa`, `Transaksi`, dan `Dompet` untuk menjalankan aturan pemrosesan.
- Polimorfisme: pemanggilan `prosesSpesifik()` pada `Transaksi` memanggil implementasi `Pemasukan` atau `Pengeluaran`.
- Abstraksi: `Transaksi` dan interface `ValidasiTransaksi` memberikan kontrak umum tanpa mengikat pemanggil pada detail setiap tipe.
- Jelaskan mengapa transaksi harus lolos pemeriksaan kepemilikan dan status sebelum mengubah saldo.

### Fajri — Direktori, Laporan, dan Manajemen File

**Halaman yang dimiliki**

10. **Direktori Mahasiswa** — mencari dan menampilkan informasi dasar mahasiswa terdaftar, dengan saldo pengguna lain tetap privat.
11. **Cetak & Pratinjau Laporan** — menyusun laporan berdasarkan rentang tanggal dan format, kemudian mengekspor laporan ke `.txt`.
12. **Manajemen File & Log** — menampilkan status berkas serialisasi, menyimpan/memuat data, dan membaca log aktivitas.

**File dan class terkait**

- `view/FeaturePages.java`: `buatHalamanDirektori(...)`, `buatHalamanLaporan(...)`, `buatHalamanManajemenFile(...)`, dan helper status file.
- `controller/AppSession.java`: `getTransaksiUserAktif()`, `eksporLaporanKeFile(...)`, `bacaIsiLogText()`, `simpanSemuaManual()`, dan `muatUlangManual()`.
- `model/CetakLaporan.java`: kontrak untuk mencetak struk digital.
- `model/Pemasukan.java`: implementasi `CetakLaporan` yang dapat menyajikan struk pemasukan.
- `model/KeuanganModel.java`: `getDataMahasiswa()`, `simpanKeFile(...)`, dan `muatDariFile(...)`.
- `model/FileManager.java`: serialisasi/deserialisasi dan log aktivitas.
- `model/Transaksi.java`, `model/Pengeluaran.java`, `model/Mahasiswa.java`, serta `model/KeuanganException.java`: sumber data yang ditampilkan/dilaporkan dan penanganan kegagalan.

**Alur kerja dan bahan pemahaman**

- Direktori membaca mahasiswa dari map model dan menyediakan pencarian berdasarkan NPM, nama, atau jurusan. Saldo hanya ditampilkan untuk akun yang sedang aktif; akun lain diberi keterangan privat.
- Laporan memfilter transaksi pengguna aktif berdasarkan tanggal. Format ringkasan menghitung pemasukan dan pengeluaran; format struk menggunakan kontrak `CetakLaporan` untuk transaksi yang mendukungnya. Tombol ekspor meneruskan teks pratinjau ke `session.eksporLaporanKeFile(...)`.
- Halaman manajemen file menampilkan keberadaan/ukuran file `.ser`, membaca `log_aktivitas.txt`, dan menyediakan aksi simpan atau muat ulang. `AppSession` meneruskan operasi ke `KeuanganModel`/`FileManager` serta memperbarui sesi aktif setelah muat ulang.
- `FileManager` menggunakan aliran serialisasi untuk data dan operasi file untuk log; `KeuanganModel` menjadi jalur pemuatan/penyimpanan seluruh state model.

**Konsep PBO untuk tanya jawab**

- Enkapsulasi: halaman membaca koleksi melalui getter model yang read-only, bukan mengubah koleksi internal langsung.
- Abstraksi: `CetakLaporan` menyatakan kemampuan cetak struk; `Pemasukan` memberikan implementasinya.
- Jelaskan batas data privat di direktori, filter tanggal laporan, serta perbedaan file data `.ser`, laporan `.txt`, dan log `.txt`.

## 7. Panduan Belajar dan Presentasi Kelompok

- Setiap anggota mempelajari alur **dari tombol/halaman → method `AppSession` atau controller → model/service yang digunakan → hasil yang ditampilkan/disimpan** untuk ketiga halaman tanggung jawabnya.
- Setiap anggota harus mampu menjelaskan file UI, aturan validasi, data yang dibaca/diubah, error yang mungkin terjadi, dan konsep PBO yang relevan tanpa mengandalkan anggota lain saat sesi tanya jawab.
- Class lintas fitur seperti `AppSession`, `KeuanganModel`, dan `FileManager` digunakan oleh beberapa halaman. Semua anggota sebaiknya memahami fungsi umumnya, sedangkan setiap anggota menguasai secara mendalam pemanggilan yang terkait dengan halaman miliknya.
- Saat demonstrasi, tunjukkan skenario normal dan setidaknya satu kondisi gagal: login salah, input transaksi tidak valid, transaksi bukan milik pengguna/sudah diproses, atau file gagal dibaca/disimpan.
- Kode halaman tertentu berada dalam file `CorePages.java` atau `FeaturePages.java` bersama halaman lain. Gunakan nama method halaman yang disebutkan di atas ketika mencari kode di IDE.

## 8. Cara Menjalankan Aplikasi

### Melalui Maven di Windows PowerShell

1. Buka PowerShell pada direktori proyek.
2. Pastikan Java dan Maven tersedia:

   ```powershell
   java -version
   mvn -version
   ```

3. Kompilasi proyek:

   ```powershell
   mvn clean compile
   ```

4. Jalankan aplikasi JavaFX:

   ```powershell
   mvn clean javafx:run
   ```

### Melalui NetBeans atau IDE

1. Buka/import direktori proyek sebagai proyek Maven.
2. Pastikan IDE menggunakan JDK yang mendukung target Java 26.
3. Tunggu Maven memuat dependency JavaFX sesuai `pom.xml`.
4. Jalankan main class `com.mycompany.pencatatan_keuangan_mahasiswa.view.Launcher`, atau gunakan goal Maven `javafx:run`.

### Menjalankan tes model

Kompilasi dan jalankan fase tes Maven:

```powershell
mvn clean test
```

`ModelTest.java` adalah tes mandiri berbasis `assert`. Untuk menjalankan pemeriksaannya secara langsung dengan assertions aktif setelah kompilasi:

```powershell
mvn clean test
java -ea -cp "target/classes;target/test-classes" com.mycompany.pencatatan_keuangan_mahasiswa.test.ModelTest
```

Tes tersebut mencakup skenario positif, validasi negatif/ID duplikat, enkapsulasi koleksi read-only, serta integrasi simpan dan muat file.

package com.mycompany.pencatatan_keuangan_mahasiswa.logic;

import java.io.Serializable;

/**
 * Model class untuk merepresentasikan data Mahasiswa / Anggota.
 * Digunakan sebagai Value pada HashMap dengan NPM sebagai Key.
 */
public class Mahasiswa implements Serializable {

    private static final long serialVersionUID = 1L;

    private String npm;
    private String nama;
    private String jurusan;
    private String password;
    // Composition: setiap Mahasiswa memiliki Dompet sendiri
    private Dompet dompet;

    public Mahasiswa(String npm, String nama, String jurusan) {
        this(npm, nama, jurusan, "1234");
    }

    public Mahasiswa(String npm, String nama, String jurusan, String password) {
        this.npm = npm;
        this.nama = nama;
        this.jurusan = jurusan;
        this.password = (password != null && !password.trim().isEmpty()) ? password.trim() : "1234";
        this.dompet = new Dompet();
    }

    public String getNpm() {
        return npm;
    }

    public void setNpm(String npm) {
        this.npm = npm;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getJurusan() {
        return jurusan;
    }

    public void setJurusan(String jurusan) {
        this.jurusan = jurusan;
    }

    /**
     * Mengembalikan password mahasiswa dengan fallback default "1234"
     * untuk kompatibilitas file .ser lama yang belum memiliki atribut password.
     */
    public String getPassword() {
        if (this.password == null || this.password.trim().isEmpty()) {
            this.password = "1234";
        }
        return this.password;
    }

    public void setPassword(String password) {
        if (password != null && !password.trim().isEmpty()) {
            this.password = password.trim();
        }
    }

    public boolean cocokPassword(String inputPassword) {
        return inputPassword != null && getPassword().equals(inputPassword.trim());
    }

    /**
     * Mengembalikan Dompet pribadi mahasiswa.
     * Fallback aman jika data dimuat dari file .ser lama yang belum memiliki field dompet.
     */
    public Dompet getDompet() {
        if (this.dompet == null) {
            this.dompet = new Dompet();
        }
        return this.dompet;
    }

    public void setDompet(Dompet dompet) {
        this.dompet = (dompet != null) ? dompet : new Dompet();
    }

    public void tampilkanBaris() {
        System.out.printf("%-15s %-25s %-25s%n", npm, nama, jurusan);
    }

    @Override
    public String toString() {
        return "NPM: " + npm + " | Nama: " + nama + " | Jurusan: " + jurusan;
    }
}

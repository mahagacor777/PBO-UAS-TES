/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pencatatan_keuangan_mahasiswa.logic;

import java.io.Serializable;
import java.io.ObjectInputStream;
import java.io.IOException;

/**
 *
 * @author novik
 */
public abstract class Transaksi implements Serializable {

    private static final long serialVersionUID = 1L;
    
    // ATRIBUT dan FIELD

    private int id;
    private String tanggal;
    private double nominal;
    private String keterangan;
    private String pemilikNpm;
    private boolean sudahDiproses;
    private boolean sudahDiprosesAsosiasi;
    

    // Variabel static untuk menghitung jumlah objek transaksi
    private static int jumlahTransaksi = 0;

    
    // CONSTRUCTOR
    
    public Transaksi(int id, String tanggal, double nominal, String keterangan) {
        this(id, tanggal, nominal, keterangan, null);
    }

    public Transaksi(int id, String tanggal, double nominal, String keterangan, String pemilikNpm) {
        this.id = id;
        this.tanggal = tanggal;
        setNominal(nominal);
        setKeterangan(keterangan);
        this.pemilikNpm = pemilikNpm;
        this.sudahDiproses = false;
        this.sudahDiprosesAsosiasi = false;

        // Setiap objek Transaksi dibuat, counter bertambah
        jumlahTransaksi++;
    }

   
    // GETTER DAN SETTER
    

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id > 0) {
            this.id = id;
        }
    }

    public String getTanggal() {
        return tanggal;
    }

    public void setTanggal(String tanggal) {
        if (tanggal != null && !tanggal.trim().isEmpty()) {
            this.tanggal = tanggal;
        }
    }

    public double getNominal() {
        return nominal;
    }

    public void setNominal(double nominal) {
        if (nominal > 0) {
            this.nominal = nominal;
        } else {
            System.out.println("Nominal harus lebih dari 0.");
        }
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        if (keterangan != null && !keterangan.trim().isEmpty()) {
            this.keterangan = keterangan;
        }
    }

    public String getPemilikNpm() {
        return pemilikNpm;
    }

    public void setPemilikNpm(String pemilikNpm) {
        if (pemilikNpm != null && !pemilikNpm.trim().isEmpty()) {
            this.pemilikNpm = pemilikNpm.trim();
        }
    }

    public boolean isSudahDiproses() {
        return sudahDiprosesAsosiasi || sudahDiproses;
    }

    public void setSudahDiproses(boolean sudahDiproses) {
        if (sudahDiproses) {
            tandaiSudahDiprosesAsosiasi();
        }
    }

    public void tandaiSudahDiprosesAsosiasi() {
        this.sudahDiproses = true;
        this.sudahDiprosesAsosiasi = true;
    }

    private void readObject(ObjectInputStream input)
            throws IOException, ClassNotFoundException {
        input.defaultReadObject();
        if (!sudahDiprosesAsosiasi) {
            sudahDiprosesAsosiasi = sudahDiproses;
        }
    }

    public boolean milikMahasiswa(String npm) {
        return npm != null && pemilikNpm != null && pemilikNpm.equals(npm);
    }

    // ==============================
    // STATIC METHOD
    // ==============================

    public static int getJumlahTransaksi() {
        return jumlahTransaksi;
    }

    // Method untuk mereset counter setelah deserialization
    public static void resetJumlahTransaksi(int jumlah) {
        jumlahTransaksi = jumlah;
    }

    
    public abstract void prosesSpesifik();

    public void tampilkanInfo() {
        System.out.printf(
                "%-4d %-14s %-15s Rp%-12.0f %-25s%n",
                id,
                tanggal,
                "Transaksi",
                nominal,
                keterangan
        );
    }

    
    // METHOD OVERLOADING
 
    // cari berdasarkan ID
    public boolean cari(int id) {
        return this.id == id;
    }

    // cari berdasarkan keterangan
    public boolean cari(String keterangan) {
        return this.keterangan.toLowerCase()
                .contains(keterangan.toLowerCase());
    }
}
    

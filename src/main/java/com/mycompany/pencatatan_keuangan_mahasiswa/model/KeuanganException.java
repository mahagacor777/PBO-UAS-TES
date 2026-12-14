package com.mycompany.pencatatan_keuangan_mahasiswa.model;

/**
 * Custom Exception untuk menangani kesalahan pada aplikasi keuangan mahasiswa.
 * Turunan dari class Exception.
 */
public class KeuanganException extends Exception {

    private static final long serialVersionUID = 1L;

    public KeuanganException(String pesan) {
        super(pesan);
    }

    public KeuanganException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}

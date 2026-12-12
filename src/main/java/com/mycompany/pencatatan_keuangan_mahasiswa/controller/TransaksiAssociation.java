package com.mycompany.pencatatan_keuangan_mahasiswa.controller;

import com.mycompany.pencatatan_keuangan_mahasiswa.logic.Dompet;
import com.mycompany.pencatatan_keuangan_mahasiswa.logic.KeuanganException;
import com.mycompany.pencatatan_keuangan_mahasiswa.logic.Mahasiswa;
import com.mycompany.pencatatan_keuangan_mahasiswa.logic.Pemasukan;
import com.mycompany.pencatatan_keuangan_mahasiswa.logic.Pencatatan_keuangan_mahasiswa;
import com.mycompany.pencatatan_keuangan_mahasiswa.logic.Pengeluaran;
import com.mycompany.pencatatan_keuangan_mahasiswa.logic.Transaksi;
/**
 * Demonstrates Association between Mahasiswa (entity) and Transaksi (action).
 * Memproses transaksi milik mahasiswa tertentu ke Dompet pribadi mahasiswa tersebut,
 * dengan validasi kepemilikan dan pencegahan pemrosesan ganda.
 */
public class TransaksiAssociation {

    public static void prosesAssociation(Mahasiswa mahasiswa, Transaksi transaksi) throws KeuanganException {
        if (mahasiswa == null) {
            throw new KeuanganException("Data mahasiswa tidak boleh kosong saat memproses transaksi!");
        }
        if (transaksi == null) {
            throw new KeuanganException("Data transaksi tidak boleh kosong!");
        }

        // Validasi kepemilikan: transaksi harus milik mahasiswa yang sedang aktif
        if (!transaksi.milikMahasiswa(mahasiswa.getNpm())) {
            throw new KeuanganException(
                    "Akses ditolak! Transaksi ID " + transaksi.getId()
                    + " bukan milik mahasiswa " + mahasiswa.getNama() + " (NPM: " + mahasiswa.getNpm() + ")."
            );
        }

        // Cegah pemrosesan ganda untuk transaksi yang sama
        if (transaksi.isSudahDiproses()) {
            throw new KeuanganException(
                    "Transaksi ID " + transaksi.getId() + " (" + transaksi.getKeterangan()
                    + ") sudah pernah diproses ke dompet sebelumnya!"
            );
        }

        System.out.println("[ASSOCIATION] Memproses transaksi untuk Mahasiswa: "
                + mahasiswa.getNama() + " (NPM: " + mahasiswa.getNpm() + ")");

        // Call specific processing of the transaction (polymorphic)
        transaksi.prosesSpesifik();

        // Validate transaction
        if (transaksi instanceof ValidasiTransaksi) {
            boolean valid = ((ValidasiTransaksi) transaksi).validasiNominalData();
            if (!valid) {
                throw new KeuanganException("Transaksi ID " + transaksi.getId() + " tidak valid, proses dibatalkan.");
            }
        }

        // Update dompet pribadi milik mahasiswa (Composition per Mahasiswa)
        Dompet dompetMahasiswa = mahasiswa.getDompet();
        if (transaksi instanceof Pemasukan) {
            dompetMahasiswa.deposit(transaksi.getNominal());
        } else if (transaksi instanceof Pengeluaran) {
            dompetMahasiswa.withdraw(transaksi.getNominal());
        } else {
            throw new KeuanganException(
                    "Jenis transaksi ID " + transaksi.getId() + " tidak didukung oleh association."
            );
        }

        // Tandai sudah diproses agar tidak bisa diproses ulang secara ganda
        transaksi.tandaiSudahDiprosesAsosiasi();

        // Sinkronkan dompet sistem aktif agar kompatibel dengan file data_dompet.ser
        Pencatatan_keuangan_mahasiswa.dompet.setSaldo(dompetMahasiswa.getSaldo());

        // Tampilkan info transaksi dan saldo akhir
        transaksi.tampilkanInfo();
        System.out.println("[INFO] Saldo akhir dompet " + mahasiswa.getNama()
                + ": Rp" + String.format("%,.0f", dompetMahasiswa.getSaldo()));
    }
}

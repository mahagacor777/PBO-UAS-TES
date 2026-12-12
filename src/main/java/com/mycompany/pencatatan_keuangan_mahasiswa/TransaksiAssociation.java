package com.mycompany.pencatatan_keuangan_mahasiswa;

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
            if (transaksi.getNominal() > dompetMahasiswa.getSaldo()) {
                throw new KeuanganException(
                        "Saldo dompet " + mahasiswa.getNama() + " (Rp"
                        + String.format("%,.0f", dompetMahasiswa.getSaldo())
                        + ") tidak mencukupi untuk pengeluaran Rp"
                        + String.format("%,.0f", transaksi.getNominal()) + "."
                );
            }
            dompetMahasiswa.withdraw(transaksi.getNominal());
        }

        // Tandai sudah diproses agar tidak bisa diproses ulang secara ganda
        transaksi.setSudahDiproses(true);

        // Sinkronkan dompet sistem aktif agar kompatibel dengan file data_dompet.ser
        Pencatatan_keuangan_mahasiswa.dompet.setSaldo(dompetMahasiswa.getSaldo());

        // Tampilkan info transaksi dan saldo akhir
        transaksi.tampilkanInfo();
        System.out.println("[INFO] Saldo akhir dompet " + mahasiswa.getNama()
                + ": Rp" + String.format("%,.0f", dompetMahasiswa.getSaldo()));
    }
}

package com.mycompany.pencatatan_keuangan_mahasiswa.logic;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;

/**
 * Komponen internal yang merepresentasikan dompet (saldo) seorang mahasiswa.
 * Ini adalah contoh Composition: class {@code SistemKeuangan} memiliki
 * instance {@code Dompet} yang dibuat langsung di dalam konstructor.
 */
public class Dompet implements Serializable {

    private static final long serialVersionUID = 1L;

    private double saldo;
    private double saldoAwal;
    private boolean saldoAwalDidefinisikan;

    public Dompet() {
        this(0.0);
    }

    public Dompet(double saldoAwal) {
        this.saldoAwal = saldoAwal;
        this.saldo = saldoAwal;
        this.saldoAwalDidefinisikan = true;
    }

    public double getSaldo() {
        return saldo;
    }

    public void setSaldo(double saldo) {
        this.saldo = saldo;
    }

    public double getSaldoAwal() {
        return saldoAwal;
    }

    public boolean isSaldoAwalDidefinisikan() {
        return saldoAwalDidefinisikan;
    }

    public void setSaldoAwal(double saldoAwal) {
        if (saldoAwal < 0) {
            throw new IllegalArgumentException("Saldo awal tidak boleh negatif.");
        }
        this.saldoAwal = saldoAwal;
        this.saldoAwalDidefinisikan = true;
    }

    public void deposit(double amount) throws KeuanganException {
        if (amount <= 0) {
            throw new KeuanganException("Deposit harus lebih dari 0.");
        }
        saldo += amount;
        System.out.println("[INFO] Deposit berhasil: Rp" + amount);
    }

    public void withdraw(double amount) throws KeuanganException {
        if (amount <= 0) {
            throw new KeuanganException("Penarikan harus lebih dari 0.");
        }
        if (amount > saldo) {
            throw new KeuanganException("Saldo tidak cukup untuk penarikan Rp" + amount + ".");
        }
        saldo -= amount;
        System.out.println("[INFO] Penarikan berhasil: Rp" + amount);
    }

    private void readObject(ObjectInputStream input)
            throws IOException, ClassNotFoundException {
        input.defaultReadObject();
        if (!saldoAwalDidefinisikan) {
            saldoAwal = 0.0;
        }
    }
}

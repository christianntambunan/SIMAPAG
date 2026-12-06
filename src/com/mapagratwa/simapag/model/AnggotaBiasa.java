// Atribusi AI: Kelas turunan AnggotaBiasa diperbarui dengan bantuan AI untuk implementasi method polimorfik.
package com.mapagratwa.simapag.model;

public class AnggotaBiasa extends Personel {
    private String angkatan;

    public AnggotaBiasa(String idPersonel, String nama, String nia, String angkatan) {
        super(idPersonel, nama, nia);
        this.angkatan = angkatan;
    }

    @Override
    public int getBatasPinjamAlat() {
        return 3;
    }

    @Override
    public double hitungDendaTerlambat(int hariTerlambat) {
        return hariTerlambat * 5000.0;
    }

    @Override
    public String getJenisPeran() {
        return "Anggota Biasa";
    }

    @Override
    public String getDetailKeterangan() {
        return angkatan;
    }

    public String getAngkatan() { return angkatan; }
}
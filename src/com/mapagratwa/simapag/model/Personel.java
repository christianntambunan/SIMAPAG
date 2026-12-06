// Atribusi AI: Kerangka abstract class Personel diperbarui dengan bantuan AI untuk mendukung pemrosesan polimorfik penuh tanpa instanceof.
package com.mapagratwa.simapag.model;

public abstract class Personel {
    protected String idPersonel;
    protected String nama;
    protected String nia;

    public Personel(String idPersonel, String nama, String nia) {
        this.idPersonel = idPersonel;
        this.nama = nama;
        this.nia = nia;
    }

    public abstract int getBatasPinjamAlat();
    public abstract double hitungDendaTerlambat(int hariTerlambat);
    public abstract String getJenisPeran();
    public abstract String getDetailKeterangan();

    public String getIdPersonel() { return idPersonel; }
    public String getNama() { return nama; }
    public String getNia() { return nia; }

    @Override
    public String toString() {
        return nama + " (" + nia + ")";
    }
}
// Atribusi AI: Kelas TransaksiService disempurnakan dengan bantuan AI untuk mengoordinasikan transaksi peminjaman/pengembalian, pengolahan koleksi Map/Comparator/Lambda, perhitungan denda polimorfik, dan dokumentasi JavaDoc.
package com.mapagratwa.simapag.service;

import com.mapagratwa.simapag.dao.AlatDAO;
import com.mapagratwa.simapag.dao.TransaksiDAO;
import com.mapagratwa.simapag.exception.SimapagException;
import com.mapagratwa.simapag.exception.ValidasiInputException;
import com.mapagratwa.simapag.model.AlatOutdoor;
import com.mapagratwa.simapag.model.Personel;
import com.mapagratwa.simapag.model.TransaksiPeminjaman;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TransaksiService {
    private final AlatDAO alatDAO;
    private final TransaksiDAO transaksiDAO;

    public TransaksiService() {
        this.alatDAO = new AlatDAO();
        this.transaksiDAO = new TransaksiDAO();
    }

    public TransaksiService(AlatDAO alatDAO, TransaksiDAO transaksiDAO) {
        this.alatDAO = alatDAO;
        this.transaksiDAO = transaksiDAO;
    }

    /**
     * Memproses transaksi peminjaman alat, memvalidasi batas pinjam personel secara polimorfik,
     * dan otomatis mengurangi stok alat pada basis data.
     *
     * @param peminjam Objek personel (AnggotaBiasa atau PengurusInti) yang meminjam alat.
     * @param alat     Objek perlengkapan outdoor yang akan dipinjam.
     * @param jumlah   Jumlah unit alat yang dipinjam.
     * @throws SimapagException Jika input tidak valid, melebihi batas pinjam, stok tidak cukup, atau gagal akses basis data.
     */
    public void prosesPeminjaman(Personel peminjam, AlatOutdoor alat, int jumlah) throws SimapagException {
        if (peminjam == null || alat == null) {
            throw new ValidasiInputException("Peminjam dan Alat Outdoor");
        }
        if (jumlah <= 0) {
            throw new ValidasiInputException("Jumlah Pinjam (minimal 1)");
        }
        if (jumlah > peminjam.getBatasPinjamAlat()) {
            throw new ValidasiInputException("Jumlah melebihi batas pinjam maksimal (" + peminjam.getBatasPinjamAlat() + " unit)");
        }

        alat.kurangiStok(jumlah);
        alatDAO.update(alat);

        TransaksiPeminjaman trx = new TransaksiPeminjaman(0, peminjam, alat, jumlah, LocalDate.now(), "DIPINJAM");
        transaksiDAO.insert(trx);
    }

    /**
     * Menyelesaikan pengembalian alat yang sedang dipinjam dan menambahkan
     * kembali jumlah stok alat ke basis data secara otomatis.
     *
     * @param trx Objek transaksi peminjaman yang akan diselesaikan.
     * @throws SimapagException Jika transaksi null, sudah berstatus DIKEMBALIKAN, atau gagal akses basis data.
     */
    public void prosesPengembalian(TransaksiPeminjaman trx) throws SimapagException {
        if (trx == null) {
            throw new ValidasiInputException("Data Transaksi");
        }
        if ("DIKEMBALIKAN".equalsIgnoreCase(trx.getStatus())) {
            throw new ValidasiInputException("Transaksi ini sudah berstatus DIKEMBALIKAN.");
        }
        trx.selesaikanPengembalian();
        alatDAO.update(trx.getAlat());
        transaksiDAO.updateStatus(trx.getIdTransaksi(), "DIKEMBALIKAN");
    }

    /**
     * Menghitung total denda keterlambatan pengembalian alat secara polimorfik
     * berdasarkan jenis personel tanpa pemeriksaan instanceof.
     *
     * @param trx            Objek transaksi peminjaman yang dievaluasi.
     * @param tanggalKembali Tanggal aktual alat dikembalikan.
     * @param batasHari      Batas durasi peminjaman normal dalam satuan hari.
     * @return Total nominal denda dalam Rupiah (0.0 jika tidak terlambat).
     * @throws ValidasiInputException Jika parameter transaksi null, tanggal tidak valid, atau batas hari negatif.
     */
    public double hitungTotalDenda(TransaksiPeminjaman trx, LocalDate tanggalKembali, int batasHari) throws ValidasiInputException {
        if (trx == null || tanggalKembali == null || batasHari < 0) {
            throw new ValidasiInputException("Parameter Perhitungan Denda");
        }
        if (tanggalKembali.isBefore(trx.getTanggalPinjam())) {
            throw new ValidasiInputException("Tanggal Kembali tidak boleh sebelum Tanggal Pinjam");
        }
        long selisihHari = ChronoUnit.DAYS.between(trx.getTanggalPinjam(), tanggalKembali);
        int hariTerlambat = (int) Math.max(0, selisihHari - batasHari);
        return trx.getPeminjam().hitungDendaTerlambat(hariTerlambat);
    }

    /**
     * Memetakan daftar perlengkapan ke dalam struktur Map berdasarkan kode alat
     * untuk mempermudah pencarian cepat menggunakan kode unik.
     *
     * @param daftarAlat Daftar objek AlatOutdoor yang akan dipetakan.
     * @return Map berisi pasangan kunci kodeAlat dan nilai objek AlatOutdoor.
     */
    public Map<String, AlatOutdoor> petakanAlatByKode(List<AlatOutdoor> daftarAlat) {
        Map<String, AlatOutdoor> petaAlat = new HashMap<>();
        if (daftarAlat != null) {
            for (AlatOutdoor alat : daftarAlat) {
                petaAlat.put(alat.getKodeAlat(), alat);
            }
        }
        return petaAlat;
    }

    /**
     * Menghitung total stok perlengkapan per kategori menggunakan struktur Map
     * untuk keperluan rekapitulasi inventaris sekretariat.
     *
     * @param daftarAlat Daftar seluruh objek AlatOutdoor.
     * @return Map berisi nama kategori sebagai kunci dan total jumlah stok sebagai nilai.
     */
    public Map<String, Integer> hitungStokPerKategori(List<AlatOutdoor> daftarAlat) {
        Map<String, Integer> rekapKategori = new HashMap<>();
        if (daftarAlat != null) {
            for (AlatOutdoor alat : daftarAlat) {
                rekapKategori.merge(alat.getKategori(), alat.getStok(), Integer::sum);
            }
        }
        return rekapKategori;
    }

    /**
     * Menyaring perlengkapan yang masih memiliki stok tersedia menggunakan lambda
     * dan mengurutkannya dari stok paling sedikit menggunakan Comparator.
     *
     * @param daftarAlat Daftar seluruh perlengkapan outdoor.
     * @return List perlengkapan dengan stok lebih dari 0 yang sudah terurut menaik berdasarkan jumlah stok.
     */
    public List<AlatOutdoor> getAlatTersediaTerurutStok(List<AlatOutdoor> daftarAlat) {
        if (daftarAlat == null) {
            return List.of();
        }
        return daftarAlat.stream()
                .filter(alat -> alat.getStok() > 0)
                .sorted(Comparator.comparingInt(AlatOutdoor::getStok))
                .collect(Collectors.toList());
    }
}
// Atribusi AI: Kelas pengujian unit TransaksiServiceTest dibuat dengan bantuan AI untuk memenuhi syarat minimal 5 kasus uji JUnit (normal, 2 nilai batas, dan 1 keadaan gagal).
package com.mapagratwa.simapag.service;

import com.mapagratwa.simapag.dao.AlatDAO;
import com.mapagratwa.simapag.dao.TransaksiDAO;
import com.mapagratwa.simapag.exception.SimapagException;
import com.mapagratwa.simapag.exception.StokTidakCukupException;
import com.mapagratwa.simapag.exception.ValidasiInputException;
import com.mapagratwa.simapag.model.AlatOutdoor;
import com.mapagratwa.simapag.model.AnggotaBiasa;
import com.mapagratwa.simapag.model.PengurusInti;
import com.mapagratwa.simapag.model.TransaksiPeminjaman;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;

public class TransaksiServiceTest {

    private TransaksiService service;
    private AnggotaBiasa anggotaBiasa;
    private PengurusInti pengurusInti;
    private AlatOutdoor tenda;

    // Stub DAO agar unit test berjalan cepat & terisolasi tanpa mengubah database asli
    private static class StubAlatDAO extends AlatDAO {
        @Override
        public void update(AlatOutdoor alat) {
            // Simulasi update sukses di memori
        }
    }

    private static class StubTransaksiDAO extends TransaksiDAO {
        @Override
        public void insert(TransaksiPeminjaman trx) {
            // Simulasi insert sukses di memori
        }
    }

    @Before
    public void setUp() {
        service = new TransaksiService(new StubAlatDAO(), new StubTransaksiDAO());
        anggotaBiasa = new AnggotaBiasa("PRS-003", "Siti Rahmawati", "MPG-2025-011", "Angkatan XV");
        pengurusInti = new PengurusInti("PRS-001", "Christian Bonardo", "MPG-2024-001", "Logistik");
        tenda = new AlatOutdoor("ALT-001", "Tenda Dome 4P", "Tenda", 5, "Baik");
    }

    // 1. KASUS NORMAL: Peminjaman valid mengurangi stok alat sesuai jumlah
    @Test
    public void testProsesPeminjamanNormalMengurangiStok() throws SimapagException {
        service.prosesPeminjaman(pengurusInti, tenda, 2);
        assertEquals("Stok tenda harus berkurang dari 5 menjadi 3", 3, tenda.getStok());
    }

    // 2. KASUS NORMAL (POLIMORFISME): Perhitungan denda berbeda antara AnggotaBiasa dan PengurusInti
    @Test
    public void testHitungTotalDendaPolimorfik() throws ValidasiInputException {
        LocalDate tglPinjam = LocalDate.of(2026, 12, 1);
        LocalDate tglKembali = LocalDate.of(2026, 12, 6); // Selisih 5 hari, batas 3 hari -> telat 2 hari

        TransaksiPeminjaman trxAnggota = new TransaksiPeminjaman(1, anggotaBiasa, tenda, 1, tglPinjam, "DIPINJAM");
        TransaksiPeminjaman trxPengurus = new TransaksiPeminjaman(2, pengurusInti, tenda, 1, tglPinjam, "DIPINJAM");

        assertEquals("Denda anggota biasa (2 hari x 5000)", 10000.0, service.hitungTotalDenda(trxAnggota, tglKembali, 3), 0.01);
        assertEquals("Denda pengurus inti (2 hari x 2000)", 4000.0, service.hitungTotalDenda(trxPengurus, tglKembali, 3), 0.01);
    }

    // 3. NILAI BATAS (BOUNDARY 1): AnggotaBiasa meminjam tepat di batas maksimal (3 unit)
    @Test
    public void testBatasMaksimalPinjamAnggotaBiasa() throws SimapagException {
        service.prosesPeminjaman(anggotaBiasa, tenda, 3);
        assertEquals("Peminjaman tepat batas maksimal 3 unit harus berhasil", 2, tenda.getStok());
    }

    // 4. NILAI BATAS (BOUNDARY 2): Peminjaman tepat menghabiskan seluruh sisa stok (sisa menjadi 0)
    @Test
    public void testPinjamTepatMenghabiskanStok() throws SimapagException {
        service.prosesPeminjaman(pengurusInti, tenda, 5);
        assertEquals("Sisa stok harus tepat 0 setelah dipinjam semua", 0, tenda.getStok());
    }

    // 5. KEADAAN GAGAL (ERROR CASE 1): AnggotaBiasa meminjam melebihi batas (4 unit > batas 3)
    @Test(expected = ValidasiInputException.class)
    public void testGagalPinjamMelebihiBatasAnggota() throws SimapagException {
        service.prosesPeminjaman(anggotaBiasa, tenda, 4);
    }

    // 6. KEADAAN GAGAL (ERROR CASE 2): Jumlah pinjam melebihi stok alat yang tersedia
    @Test(expected = StokTidakCukupException.class)
    public void testGagalPinjamStokTidakCukup() throws SimapagException {
        service.prosesPeminjaman(pengurusInti, tenda, 6);
    }
}
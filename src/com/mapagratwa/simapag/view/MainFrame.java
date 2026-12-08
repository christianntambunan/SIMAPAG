// Atribusi AI: Antarmuka Swing MainFrame dirancang ulang dengan tata letak Sidebar-CardLayout, Split Form-Tabel, dan tema Navy-Amber.
package com.mapagratwa.simapag.view;

import com.mapagratwa.simapag.dao.*;
import com.mapagratwa.simapag.exception.SimapagException;
import com.mapagratwa.simapag.exception.ValidasiInputException;
import com.mapagratwa.simapag.model.*;
import com.mapagratwa.simapag.service.TransaksiService;
import com.mapagratwa.simapag.util.CsvExporterWorker;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class MainFrame extends JFrame {
    // Palet Warna Tema Ekspedisi (Navy Slate & Amber)
    private static final Color SIDEBAR_BG = new Color(30, 41, 59);        // Navy Gelap
    private static final Color SIDEBAR_AKTIF = new Color(217, 119, 6);    // Oranye Amber
    private static final Color SIDEBAR_NONAKTIF = new Color(51, 65, 85);  // Slate Abu
    private static final Color HEADER_TABEL = new Color(30, 58, 95);      // Biru Ekspedisi
    private static final Color LATAR_UTAMA = new Color(241, 245, 249);    // Abu Terang Bersih
    private static final Color BARIS_GENAP = new Color(248, 250, 252);
    private static final Color BARIS_SELEKSI = new Color(254, 243, 199);  // Kuning Lembut
    private static final Color AKSI_SIMPAN = new Color(13, 148, 136);     // Teal
    private static final Color AKSI_UBAH = new Color(37, 99, 235);        // Biru Cerah
    private static final Color AKSI_HAPUS = new Color(220, 38, 38);       // Merah
    private static final Color AKSI_EKSPOR = new Color(217, 119, 6);      // Amber

    private final AlatDAO alatDAO = new AlatDAO();
    private final PersonelDAO personelDAO = new PersonelDAO();
    private final TransaksiDAO transaksiDAO = new TransaksiDAO();
    private final TransaksiService transaksiService = new TransaksiService();

    private CardLayout cardLayout;
    private JPanel contentCards;
    private final List<JButton> menuButtons = new ArrayList<>();
    private JLabel lblStatusBar;

    // Komponen Tab Alat
    private JTextField txtKodeAlat, txtNamaAlat, txtKategori, txtStok, txtKondisi, txtCariAlat;
    private DefaultTableModel modelAlat;
    private JTable tblAlat;

    // Komponen Tab Personel
    private JTextField txtIdPersonel, txtNamaPersonel, txtNia, txtKeterangan;
    private JComboBox<String> cmbJenisPersonel;
    private DefaultTableModel modelPersonel;
    private JTable tblPersonel;

    // Komponen Tab Transaksi
    private JComboBox<Personel> cmbPeminjam;
    private JComboBox<AlatItemWrapper> cmbAlatPinjam;
    private JTextField txtJumlahPinjam;
    private DefaultTableModel modelTransaksi;
    private JTable tblTransaksi;

    public MainFrame() {
        setTitle("SIMAPAG — Sistem Informasi Manajemen Perlengkapan & Anggota Mapagratwa");
        setSize(1080, 660);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(LATAR_UTAMA);

        add(createSidebar(), BorderLayout.WEST);

        cardLayout = new CardLayout();
        contentCards = new JPanel(cardLayout);
        contentCards.setBackground(LATAR_UTAMA);
        contentCards.add(createPanelAlat(), "ALAT");
        contentCards.add(createPanelPersonel(), "PERSONEL");
        contentCards.add(createPanelTransaksi(), "TRANSAKSI");
        add(contentCards, BorderLayout.CENTER);

        add(createStatusBar(), BorderLayout.SOUTH);

        pilihHalaman("ALAT", 0);
        refreshAllData();
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(215, 0));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setBorder(BorderFactory.createEmptyBorder(18, 14, 18, 14));

        JPanel brandPanel = new JPanel(new GridLayout(3, 1, 0, 2));
        brandPanel.setBackground(SIDEBAR_BG);
        brandPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, SIDEBAR_NONAKTIF));

        JLabel lblLogo = new JLabel("SIMAPAG v2.0");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblLogo.setForeground(SIDEBAR_AKTIF);

        JLabel lblOrg = new JLabel("MAPAGRATWA");
        lblOrg.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblOrg.setForeground(Color.WHITE);

        JLabel lblDesc = new JLabel("Logistik & Keanggotaan");
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblDesc.setForeground(new Color(148, 163, 184));
        lblDesc.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));

        brandPanel.add(lblLogo);
        brandPanel.add(lblOrg);
        brandPanel.add(lblDesc);

        JPanel navList = new JPanel(new GridLayout(6, 1, 0, 10));
        navList.setBackground(SIDEBAR_BG);
        navList.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        JButton btnMenuAlat = createNavButton("Inventaris Alat", "ALAT", 0);
        JButton btnMenuPersonel = createNavButton("Data Personel", "PERSONEL", 1);
        JButton btnMenuTransaksi = createNavButton("Sirkulasi Pinjam", "TRANSAKSI", 2);

        menuButtons.add(btnMenuAlat);
        menuButtons.add(btnMenuPersonel);
        menuButtons.add(btnMenuTransaksi);

        navList.add(btnMenuAlat);
        navList.add(btnMenuPersonel);
        navList.add(btnMenuTransaksi);

        JLabel lblFooter = new JLabel("<html><center>Divisi Logistik & Perlengkapan<br>Sistem Terintegrasi MySQL</center></html>");
        lblFooter.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblFooter.setForeground(new Color(148, 163, 184));
        lblFooter.setHorizontalAlignment(SwingConstants.CENTER);

        sidebar.add(brandPanel, BorderLayout.NORTH);
        sidebar.add(navList, BorderLayout.CENTER);
        sidebar.add(lblFooter, BorderLayout.SOUTH);
        return sidebar;
    }

    private JButton createNavButton(String teks, String cardName, int index) {
        JButton btn = new JButton(teks);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(SIDEBAR_NONAKTIF);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        btn.addActionListener(e -> pilihHalaman(cardName, index));
        return btn;
    }

    private void pilihHalaman(String cardName, int activeIndex) {
        cardLayout.show(contentCards, cardName);
        for (int i = 0; i < menuButtons.size(); i++) {
            menuButtons.get(i).setBackground(i == activeIndex ? SIDEBAR_AKTIF : SIDEBAR_NONAKTIF);
        }
    }

    private JPanel createStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(226, 232, 240));
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(203, 213, 225)),
                BorderFactory.createEmptyBorder(6, 16, 6, 16)));
        lblStatusBar = new JLabel("Memuat ringkasan data...");
        lblStatusBar.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblStatusBar.setForeground(SIDEBAR_BG);
        bar.add(lblStatusBar, BorderLayout.WEST);
        return bar;
    }

    // ================= PANEL 1: INVENTARIS ALAT =================
    private JPanel createPanelAlat() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(LATAR_UTAMA);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        panel.add(createPageTitle("Manajemen Perlengkapan Outdoor", "Kelola stok peralatan, kondisi fisik, dan ekspor laporan inventaris"), BorderLayout.NORTH);

        // Form Kiri
        JPanel leftCard = createCardPanel("Input / Edit Perlengkapan", 275);
        JPanel fields = new JPanel(new GridLayout(10, 1, 4, 4));
        fields.setBackground(Color.WHITE);

        txtKodeAlat = createStyledTextField("");
        txtNamaAlat = createStyledTextField("");
        txtKategori = createStyledTextField("");
        txtStok = createStyledTextField("");
        txtKondisi = createStyledTextField("Baik");

        fields.add(createStyledLabel("Kode Alat"));
        fields.add(txtKodeAlat);
        fields.add(createStyledLabel("Nama Perlengkapan"));
        fields.add(txtNamaAlat);
        fields.add(createStyledLabel("Kategori"));
        fields.add(txtKategori);
        fields.add(createStyledLabel("Jumlah Stok"));
        fields.add(txtStok);
        fields.add(createStyledLabel("Kondisi Fisik"));
        fields.add(txtKondisi);

        JPanel formBtns = new JPanel(new GridLayout(3, 1, 0, 6));
        formBtns.setBackground(Color.WHITE);
        formBtns.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        JButton btnTambah = createStyledButton("+ Tambah Alat", AKSI_SIMPAN);
        JButton btnUbah = createStyledButton("Simpan Perubahan", AKSI_UBAH);
        JButton btnHapus = createStyledButton("Hapus Alat Terpilih", AKSI_HAPUS);
        formBtns.add(btnTambah);
        formBtns.add(btnUbah);
        formBtns.add(btnHapus);

        leftCard.add(fields, BorderLayout.CENTER);
        leftCard.add(formBtns, BorderLayout.SOUTH);

        // Tabel & Filter Kanan
        JPanel rightCard = createCardPanel("Daftar Inventaris Terdaftar", 0);
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        toolbar.setBackground(Color.WHITE);
        txtCariAlat = createStyledTextField("");
        txtCariAlat.setColumns(9);
        JButton btnCari = createStyledButton("Cari", AKSI_UBAH);
        JButton btnUrutStok = createStyledButton("Urut Stok", HEADER_TABEL);
        JButton btnEksporAlat = createStyledButton("Ekspor CSV", AKSI_EKSPOR);

        toolbar.add(createStyledLabel("Cari Nama:"));
        toolbar.add(txtCariAlat);
        toolbar.add(btnCari);
        toolbar.add(btnUrutStok);
        toolbar.add(btnEksporAlat);

        modelAlat = new DefaultTableModel(new String[]{"Kode", "Nama Alat", "Kategori", "Stok", "Kondisi"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblAlat = new JTable(modelAlat);
        styleTable(tblAlat);

        tblAlat.getSelectionModel().addListSelectionListener(e -> {
            int row = tblAlat.getSelectedRow();
            if (row >= 0) {
                txtKodeAlat.setText(modelAlat.getValueAt(row, 0).toString());
                txtNamaAlat.setText(modelAlat.getValueAt(row, 1).toString());
                txtKategori.setText(modelAlat.getValueAt(row, 2).toString());
                txtStok.setText(modelAlat.getValueAt(row, 3).toString());
                txtKondisi.setText(modelAlat.getValueAt(row, 4).toString());
            }
        });

        btnTambah.addActionListener(e -> aksiTambahAlat());
        btnUbah.addActionListener(e -> aksiUbahAlat());
        btnHapus.addActionListener(e -> aksiHapusAlat());
        btnUrutStok.addActionListener(e -> loadTabelAlat(true, ""));
        btnCari.addActionListener(e -> loadTabelAlat(false, txtCariAlat.getText().trim()));
        btnEksporAlat.addActionListener(e -> aksiEksporAlat());

        rightCard.add(toolbar, BorderLayout.NORTH);
        rightCard.add(createStyledScrollPane(tblAlat), BorderLayout.CENTER);

        panel.add(leftCard, BorderLayout.WEST);
        panel.add(rightCard, BorderLayout.CENTER);
        return panel;
    }

    // ================= PANEL 2: DATA PERSONEL =================
    private JPanel createPanelPersonel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(LATAR_UTAMA);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        panel.add(createPageTitle("Data Anggota & Pengurus", "Registrasi personel serta hak batas peminjaman dan tarif denda"), BorderLayout.NORTH);

        JPanel leftCard = createCardPanel("Registrasi Personel", 275);
        JPanel fields = new JPanel(new GridLayout(10, 1, 4, 4));
        fields.setBackground(Color.WHITE);

        txtIdPersonel = createStyledTextField("");
        txtNamaPersonel = createStyledTextField("");
        txtNia = createStyledTextField("");
        cmbJenisPersonel = new JComboBox<>(new String[]{"ANGGOTA", "PENGURUS"});
        cmbJenisPersonel.setBackground(Color.WHITE);
        txtKeterangan = createStyledTextField("");

        fields.add(createStyledLabel("ID Personel"));
        fields.add(txtIdPersonel);
        fields.add(createStyledLabel("Nama Lengkap"));
        fields.add(txtNamaPersonel);
        fields.add(createStyledLabel("Nomor Induk Anggota (NIA)"));
        fields.add(txtNia);
        fields.add(createStyledLabel("Peran Keanggotaan"));
        fields.add(cmbJenisPersonel);
        fields.add(createStyledLabel("Angkatan / Jabatan"));
        fields.add(txtKeterangan);

        JPanel formBtns = new JPanel(new GridLayout(2, 1, 0, 6));
        formBtns.setBackground(Color.WHITE);
        formBtns.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        JButton btnTambah = createStyledButton("+ Simpan Personel", AKSI_SIMPAN);
        JButton btnHapus = createStyledButton("Hapus Personel Terpilih", AKSI_HAPUS);
        formBtns.add(btnTambah);
        formBtns.add(btnHapus);

        leftCard.add(fields, BorderLayout.CENTER);
        leftCard.add(formBtns, BorderLayout.SOUTH);

        JPanel rightCard = createCardPanel("Daftar Personel Aktif", 0);
        modelPersonel = new DefaultTableModel(new String[]{"ID", "Nama", "NIA", "Status", "Keterangan", "Maks Pinjam", "Denda/Hari"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblPersonel = new JTable(modelPersonel);
        styleTable(tblPersonel);

        btnTambah.addActionListener(e -> aksiTambahPersonel());
        btnHapus.addActionListener(e -> aksiHapusPersonel());

        rightCard.add(createStyledScrollPane(tblPersonel), BorderLayout.CENTER);

        panel.add(leftCard, BorderLayout.WEST);
        panel.add(rightCard, BorderLayout.CENTER);
        return panel;
    }

    // ================= PANEL 3: TRANSAKSI PEMINJAMAN =================
    private JPanel createPanelTransaksi() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(LATAR_UTAMA);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        panel.add(createPageTitle("Sirkulasi Peminjaman & Pengembalian", "Catat peminjaman alat lapangan dan pantau pengembalian stok"), BorderLayout.NORTH);

        JPanel leftCard = createCardPanel("Form Peminjaman Baru", 285);
        JPanel fields = new JPanel(new GridLayout(6, 1, 4, 6));
        fields.setBackground(Color.WHITE);

        cmbPeminjam = new JComboBox<>();
        cmbPeminjam.setBackground(Color.WHITE);
        cmbAlatPinjam = new JComboBox<>();
        cmbAlatPinjam.setBackground(Color.WHITE);
        txtJumlahPinjam = createStyledTextField("1");

        fields.add(createStyledLabel("Peminjam"));
        fields.add(cmbPeminjam);
        fields.add(createStyledLabel("Perlengkapan Dipinjam"));
        fields.add(cmbAlatPinjam);
        fields.add(createStyledLabel("Jumlah Unit"));
        fields.add(txtJumlahPinjam);

        JPanel formBtns = new JPanel(new GridLayout(3, 1, 0, 6));
        formBtns.setBackground(Color.WHITE);
        formBtns.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        JButton btnPinjam = createStyledButton("Proses Peminjaman", AKSI_SIMPAN);
        JButton btnKembali = createStyledButton("Tandai Dikembalikan", AKSI_UBAH);
        JButton btnEksporTrx = createStyledButton("Ekspor Laporan (CSV)", AKSI_EKSPOR);
        formBtns.add(btnPinjam);
        formBtns.add(btnKembali);
        formBtns.add(btnEksporTrx);

        leftCard.add(fields, BorderLayout.NORTH);
        leftCard.add(formBtns, BorderLayout.SOUTH);

        JPanel rightCard = createCardPanel("Riwayat Transaksi Peminjaman", 0);
        modelTransaksi = new DefaultTableModel(new String[]{"ID Trx", "Peminjam", "Alat", "Jumlah", "Tanggal Pinjam", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblTransaksi = new JTable(modelTransaksi);
        styleTable(tblTransaksi);

        btnPinjam.addActionListener(e -> aksiProsesPinjam());
        btnKembali.addActionListener(e -> aksiProsesKembali());
        btnEksporTrx.addActionListener(e -> aksiEksporTransaksi());

        rightCard.add(createStyledScrollPane(tblTransaksi), BorderLayout.CENTER);

        panel.add(leftCard, BorderLayout.WEST);
        panel.add(rightCard, BorderLayout.CENTER);
        return panel;
    }

    // ================= HELPER KOMPONEN UI =================
    private JPanel createPageTitle(String judul, String subjudul) {
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
        header.setBackground(LATAR_UTAMA);
        header.setBorder(BorderFactory.createMatteBorder(0, 4, 0, 0, SIDEBAR_AKTIF));

        JLabel lblTitle = new JLabel("  " + judul);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblTitle.setForeground(SIDEBAR_BG);

        JLabel lblSub = new JLabel("  " + subjudul);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(100, 116, 139));

        header.add(lblTitle);
        header.add(lblSub);
        return header;
    }

    private JPanel createCardPanel(String judul, int fixedWidth) {
        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setBackground(Color.WHITE);
        if (fixedWidth > 0) {
            card.setPreferredSize(new Dimension(fixedWidth, 0));
        }
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)), judul);
        border.setTitleFont(new Font("Segoe UI", Font.BOLD, 12));
        border.setTitleColor(HEADER_TABEL);
        card.setBorder(BorderFactory.createCompoundBorder(
                border, BorderFactory.createEmptyBorder(10, 12, 12, 12)));
        return card;
    }

    private JLabel createStyledLabel(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setForeground(new Color(51, 65, 85));
        return label;
    }

    private JTextField createStyledTextField(String nilaiAwal) {
        JTextField field = new JTextField(nilaiAwal);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                BorderFactory.createEmptyBorder(4, 7, 4, 7)));
        return field;
    }

    private JButton createStyledButton(String teks, Color warnaLatar) {
        JButton btn = new JButton(teks);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(warnaLatar);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        return btn;
    }

    private JScrollPane createStyledScrollPane(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        return scroll;
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(26);
        table.setGridColor(new Color(226, 232, 240));
        table.setSelectionBackground(BARIS_SELEKSI);
        table.setSelectionForeground(SIDEBAR_BG);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(HEADER_TABEL);
        header.setForeground(Color.WHITE);
        header.setOpaque(true);
        header.setPreferredSize(new Dimension(header.getWidth(), 30));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : BARIS_GENAP);
                    c.setForeground(SIDEBAR_BG);
                }
                return c;
            }
        });
    }

    // ================= LOGIKA EVENT & VALIDASI =================
    private void aksiTambahAlat() {
        try {
            validasiTeks(txtKodeAlat.getText(), "Kode Alat");
            validasiTeks(txtNamaAlat.getText(), "Nama Alat");
            validasiTeks(txtKategori.getText(), "Kategori");
            int stok = Integer.parseInt(txtStok.getText().trim());
            if (stok < 0) throw new ValidasiInputException("Stok tidak boleh negatif");

            AlatOutdoor alat = new AlatOutdoor(
                    txtKodeAlat.getText().trim(), txtNamaAlat.getText().trim(),
                    txtKategori.getText().trim(), stok, txtKondisi.getText().trim()
            );
            alatDAO.insert(alat);
            refreshAllData();
            JOptionPane.showMessageDialog(this, "Alat berhasil ditambahkan.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Kolom Stok harus berupa angka.", "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (SimapagException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiUbahAlat() {
        try {
            validasiTeks(txtKodeAlat.getText(), "Kode Alat");
            validasiTeks(txtNamaAlat.getText(), "Nama Alat");
            validasiTeks(txtKategori.getText(), "Kategori");
            int stok = Integer.parseInt(txtStok.getText().trim());
            if (stok < 0) throw new ValidasiInputException("Stok tidak boleh negatif");

            AlatOutdoor alat = new AlatOutdoor(
                    txtKodeAlat.getText().trim(), txtNamaAlat.getText().trim(),
                    txtKategori.getText().trim(), stok, txtKondisi.getText().trim()
            );
            alatDAO.update(alat);
            refreshAllData();
            JOptionPane.showMessageDialog(this, "Data alat berhasil diperbarui.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Kolom Stok harus berupa angka.", "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (SimapagException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengubah alat: " + ex.getMessage(), "Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiHapusAlat() {
        int row = tblAlat.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris alat yang akan dihapus terlebih dahulu.");
            return;
        }
        String kode = modelAlat.getValueAt(row, 0).toString();
        try {
            alatDAO.delete(kode);
            refreshAllData();
            JOptionPane.showMessageDialog(this, "Alat berhasil dihapus.");
        } catch (SimapagException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiTambahPersonel() {
        try {
            validasiTeks(txtIdPersonel.getText(), "ID Personel");
            validasiTeks(txtNamaPersonel.getText(), "Nama Lengkap");
            validasiTeks(txtNia.getText(), "NIA");
            validasiTeks(txtKeterangan.getText(), "Angkatan / Jabatan");

            String jenis = cmbJenisPersonel.getSelectedItem().toString();
            Personel p = "PENGURUS".equals(jenis)
                    ? new PengurusInti(txtIdPersonel.getText().trim(), txtNamaPersonel.getText().trim(), txtNia.getText().trim(), txtKeterangan.getText().trim())
                    : new AnggotaBiasa(txtIdPersonel.getText().trim(), txtNamaPersonel.getText().trim(), txtNia.getText().trim(), txtKeterangan.getText().trim());

            personelDAO.insert(p);
            refreshAllData();
            JOptionPane.showMessageDialog(this, "Personel berhasil disimpan.");
        } catch (SimapagException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiHapusPersonel() {
        int row = tblPersonel.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris personel yang akan dihapus.");
            return;
        }
        String id = modelPersonel.getValueAt(row, 0).toString();
        try {
            personelDAO.delete(id);
            refreshAllData();
            JOptionPane.showMessageDialog(this, "Personel berhasil dihapus.");
        } catch (SimapagException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiProsesPinjam() {
        try {
            Personel peminjam = (Personel) cmbPeminjam.getSelectedItem();
            AlatItemWrapper wrapper = (AlatItemWrapper) cmbAlatPinjam.getSelectedItem();
            if (peminjam == null || wrapper == null) {
                throw new ValidasiInputException("Peminjam dan Alat");
            }
            int jumlah = Integer.parseInt(txtJumlahPinjam.getText().trim());
            transaksiService.prosesPeminjaman(peminjam, wrapper.alat, jumlah);
            refreshAllData();
            JOptionPane.showMessageDialog(this, "Peminjaman berhasil dicatat dan stok otomatis berkurang.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah pinjam harus berupa angka.", "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (SimapagException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Peminjaman", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiProsesKembali() {
        int row = tblTransaksi.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris transaksi yang akan dikembalikan.");
            return;
        }
        int idTrx = Integer.parseInt(modelTransaksi.getValueAt(row, 0).toString());
        try {
            List<TransaksiPeminjaman> semuaTrx = transaksiDAO.getAll();
            for (TransaksiPeminjaman trx : semuaTrx) {
                if (trx.getIdTransaksi() == idTrx) {
                    transaksiService.prosesPengembalian(trx);
                    refreshAllData();
                    JOptionPane.showMessageDialog(this, "Alat telah dikembalikan dan stok bertambah.");
                    return;
                }
            }
        } catch (SimapagException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiEksporAlat() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("laporan_inventaris_mapagratwa.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                List<AlatOutdoor> list = alatDAO.getAll();
                new CsvExporterWorker(list, "Kode Alat,Nama Alat,Kategori,Stok,Kondisi",
                        chooser.getSelectedFile().getAbsolutePath(), this).execute();
            } catch (SimapagException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void aksiEksporTransaksi() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("laporan_transaksi_mapagratwa.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                List<TransaksiPeminjaman> list = transaksiDAO.getAll();
                new CsvExporterWorker(list, "ID Transaksi,Peminjam,Alat,Jumlah,Tanggal Pinjam,Status",
                        chooser.getSelectedFile().getAbsolutePath(), this).execute();
            } catch (SimapagException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ================= PEMUATAN DATA TABEL =================
    private void refreshAllData() {
        loadTabelAlat(false, "");
        loadTabelPersonel();
        loadTabelTransaksi();
        perbaruiStatusBar();
    }

    private void perbaruiStatusBar() {
        lblStatusBar.setText("Ringkasan Sistem:  " + modelAlat.getRowCount() + " Jenis Perlengkapan   |   "
                + modelPersonel.getRowCount() + " Personel Terdaftar   |   "
                + modelTransaksi.getRowCount() + " Total Riwayat Transaksi");
    }

    private void loadTabelAlat(boolean urutStok, String keyword) {
        try {
            List<AlatOutdoor> list = alatDAO.getAll();
            if (!keyword.isEmpty()) {
                list = list.stream()
                        .filter(a -> a.getNamaAlat().toLowerCase().contains(keyword.toLowerCase()))
                        .collect(Collectors.toList());
            }
            if (urutStok) {
                list.sort(Comparator.comparingInt(AlatOutdoor::getStok));
            }
            modelAlat.setRowCount(0);
            cmbAlatPinjam.removeAllItems();
            for (AlatOutdoor a : list) {
                modelAlat.addRow(new Object[]{a.getKodeAlat(), a.getNamaAlat(), a.getKategori(), a.getStok(), a.getKondisi()});
                cmbAlatPinjam.addItem(new AlatItemWrapper(a));
            }
        } catch (SimapagException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadTabelPersonel() {
        try {
            List<Personel> list = personelDAO.getAll();
            modelPersonel.setRowCount(0);
            cmbPeminjam.removeAllItems();
            for (Personel p : list) {
                modelPersonel.addRow(new Object[]{
                        p.getIdPersonel(), p.getNama(), p.getNia(),
                        p.getJenisPeran(), p.getDetailKeterangan(),
                        p.getBatasPinjamAlat() + " unit", "Rp " + p.hitungDendaTerlambat(1)
                });
                cmbPeminjam.addItem(p);
            }
        } catch (SimapagException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadTabelTransaksi() {
        try {
            List<TransaksiPeminjaman> list = transaksiDAO.getAll();
            modelTransaksi.setRowCount(0);
            for (TransaksiPeminjaman t : list) {
                modelTransaksi.addRow(new Object[]{
                        t.getIdTransaksi(), t.getPeminjam().getNama(), t.getAlat().getNamaAlat(),
                        t.getJumlah(), t.getTanggalPinjam(), t.getStatus()
                });
            }
        } catch (SimapagException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void validasiTeks(String nilai, String namaKolom) throws ValidasiInputException {
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new ValidasiInputException(namaKolom);
        }
    }

    private static class AlatItemWrapper {
        final AlatOutdoor alat;
        AlatItemWrapper(AlatOutdoor alat) { this.alat = alat; }
        @Override
        public String toString() { return alat.getNamaAlat() + " (Stok: " + alat.getStok() + ")"; }
    }
}
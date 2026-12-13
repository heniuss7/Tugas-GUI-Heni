import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class KalenderMenstruasiGUI extends JFrame implements ActionListener {

    // ====================== DATA ======================
    private static final String[] NAMA_BULAN = {
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    };
    private static final String[] NAMA_HARI = {"Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"};

    private static final Color WARNA_LATAR = new Color(255, 245, 247);
    private static final Color WARNA_HEADER = new Color(233, 84, 110);

    // Status setiap hari pada kalender
    private enum Status {
        HAID("Haid", new Color(220, 53, 80), Color.WHITE),
        PREDIKSI("Prediksi haid", new Color(255, 200, 210), Color.BLACK),
        OVULASI("Ovulasi", new Color(142, 68, 173), Color.WHITE),
        SUBUR("Masa subur", new Color(190, 235, 200), Color.BLACK),
        BIASA("Biasa", Color.WHITE, Color.BLACK);

        final String label;
        final Color latar;
        final Color teks;

        Status(String label, Color latar, Color teks) {
            this.label = label;
            this.latar = latar;
            this.teks = teks;
        }
    }

    private LocalDate bulanTampil = LocalDate.now().withDayOfMonth(1); // selalu tanggal 1
    private LocalDate tanggalDipilih = null;
    private final ArrayList<LocalDate> riwayat = new ArrayList<>(); // tanggal mulai haid
    private final ArrayList<String> catatan = new ArrayList<>();    // sejajar dengan riwayat

    // ====================== KOMPONEN ======================
    private JLabel lblBulan;
    private JButton btnPrev, btnNext, btnHariIni;
    private JPanel panelGrid;
    private JTextField txtTanggal;
    private JComboBox<Integer> cmbSiklus, cmbDurasi;
    private JComboBox<String> cmbMood;
    private JCheckBox chkKram, chkPusing, chkLelah;
    private JButton btnCatat, btnHapus, btnReset;
    private JTextArea areaInfo, areaRiwayat;

    // ====================== CONSTRUCTOR ======================
    public KalenderMenstruasiGUI() {
        super("Kalender Menstruasi");                  // Top-level container
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE); // ditangani WindowAdapter
        setSize(940, 650);
        setMinimumSize(new Dimension(840, 580));
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(10, 10));           // Layout 1: BorderLayout
        getContentPane().setBackground(WARNA_LATAR);

        add(buatHeader(), BorderLayout.NORTH);
        add(buatPanelKalender(), BorderLayout.CENTER);
        add(buatPanelKanan(), BorderLayout.EAST);
        add(buatLegenda(), BorderLayout.SOUTH);

        daftarkanListener();
        refreshKalender();
        refreshInfo();
    }

    // ====================== MEMBUAT TAMPILAN ======================

    private JPanel buatHeader() {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setBackground(WARNA_HEADER);
        p.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        btnPrev = new JButton("<");
        btnNext = new JButton(">");
        btnHariIni = new JButton("Hari Ini");

        lblBulan = new JLabel("", SwingConstants.CENTER);
        lblBulan.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblBulan.setForeground(Color.WHITE);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0)); // Layout 2: FlowLayout
        kanan.setOpaque(false);
        kanan.add(btnHariIni);
        kanan.add(btnNext);

        p.add(btnPrev, BorderLayout.WEST);
        p.add(lblBulan, BorderLayout.CENTER);
        p.add(kanan, BorderLayout.EAST);
        return p;
    }

    private JPanel buatPanelKalender() {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);

        JPanel panelHari = new JPanel(new GridLayout(1, 7, 4, 4)); // Layout 3: GridLayout
        panelHari.setOpaque(false);
        for (String h : NAMA_HARI) {
            JLabel l = new JLabel(h, SwingConstants.CENTER);
            l.setFont(new Font("SansSerif", Font.BOLD, 14));
            l.setForeground(WARNA_HEADER);
            panelHari.add(l);
        }

        panelGrid = new JPanel(new GridLayout(0, 7, 4, 4));
        panelGrid.setOpaque(false);

        p.add(panelHari, BorderLayout.NORTH);
        p.add(panelGrid, BorderLayout.CENTER);
        return p;
    }

    private JTabbedPane buatPanelKanan() {
        JTabbedPane tab = new JTabbedPane();
        tab.setPreferredSize(new Dimension(340, 0));
        tab.addTab("Catat Haid", buatTabCatat());
        tab.addTab("Riwayat", buatTabRiwayat());
        return tab;
    }

    private JPanel buatTabCatat() {
        JPanel p = new JPanel(new GridBagLayout());    // Layout 4: GridBagLayout
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        txtTanggal = new JTextField(LocalDate.now().toString(), 10);
        cmbSiklus = buatAngka(21, 45, 28);
        cmbDurasi = buatAngka(2, 10, 5);
        cmbMood = new JComboBox<>(new String[]{"Senang", "Biasa saja", "Sensitif", "Sedih", "Mudah marah"});

        JPanel panelGejala = new JPanel();             // Layout 5: BoxLayout
        panelGejala.setLayout(new BoxLayout(panelGejala, BoxLayout.Y_AXIS));
        chkKram = new JCheckBox("Kram perut");
        chkPusing = new JCheckBox("Sakit kepala");
        chkLelah = new JCheckBox("Lelah");
        panelGejala.add(chkKram);
        panelGejala.add(chkPusing);
        panelGejala.add(chkLelah);

        btnCatat = new JButton("Catat");
        btnHapus = new JButton("Hapus Terakhir");
        btnReset = new JButton("Reset");
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        panelTombol.add(btnCatat);
        panelTombol.add(btnHapus);
        panelTombol.add(btnReset);

        areaInfo = new JTextArea(8, 20);
        areaInfo.setEditable(false);
        areaInfo.setLineWrap(true);
        areaInfo.setWrapStyleWord(true);

        tambahBaris(p, g, 0, "Mulai haid (yyyy-MM-dd):", txtTanggal);
        tambahBaris(p, g, 1, "Lama siklus (hari):", cmbSiklus);
        tambahBaris(p, g, 2, "Lama haid (hari):", cmbDurasi);
        tambahBaris(p, g, 3, "Mood:", cmbMood);
        tambahBaris(p, g, 4, "Gejala:", panelGejala);

        g.gridx = 0; g.gridy = 5; g.gridwidth = 2;
        p.add(panelTombol, g);

        g.gridy = 6; g.weighty = 1.0; g.fill = GridBagConstraints.BOTH;
        p.add(new JScrollPane(areaInfo), g);
        return p;
    }

    private JComboBox<Integer> buatAngka(int dari, int sampai, int awal) {
        JComboBox<Integer> cmb = new JComboBox<>();
        for (int i = dari; i <= sampai; i++) {
            cmb.addItem(i);
        }
        cmb.setSelectedItem(awal);
        return cmb;
    }

    private void tambahBaris(JPanel p, GridBagConstraints g, int baris, String teks, Component isi) {
        g.gridy = baris; g.gridwidth = 1; g.weighty = 0; g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0; g.weightx = 0;
        p.add(new JLabel(teks), g);
        g.gridx = 1; g.weightx = 1;
        p.add(isi, g);
    }

    private JPanel buatTabRiwayat() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        areaRiwayat = new JTextArea();
        areaRiwayat.setEditable(false);
        areaRiwayat.setLineWrap(true);
        areaRiwayat.setWrapStyleWord(true);
        p.add(new JScrollPane(areaRiwayat), BorderLayout.CENTER);
        return p;
    }

    private JPanel buatLegenda() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        p.setOpaque(false);
        for (Status s : Status.values()) {
            if (s == Status.BIASA) continue;
            JLabel l = new JLabel("  " + s.label + "  ", SwingConstants.CENTER);
            l.setOpaque(true);
            l.setBackground(s.latar);
            l.setForeground(s.teks);
            l.setBorder(BorderFactory.createLineBorder(Color.GRAY));
            p.add(l);
        }
        p.add(new JLabel("   Klik tanggal untuk memilih, klik 2x untuk langsung mencatat."));
        return p;
    }

    // ====================== EVENT LISTENER ======================

    private void daftarkanListener() {
        // 1) ActionListener (interface) -> frame ini sendiri
        btnPrev.addActionListener(this);
        btnNext.addActionListener(this);
        btnHariIni.addActionListener(this);
        btnCatat.addActionListener(this);
        btnHapus.addActionListener(this);
        btnReset.addActionListener(this);
        cmbSiklus.addActionListener(this);
        cmbDurasi.addActionListener(this);

        // 2) KeyAdapter -> tekan ENTER di kolom tanggal = catat
        txtTanggal.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    catatHaid();
                }
            }
        });

        // 3) WindowAdapter -> konfirmasi sebelum keluar
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                keluarAplikasi();
            }
        });
    }

    /** Event method override dari ActionListener. */
    @Override
    public void actionPerformed(ActionEvent e) {
        Object sumber = e.getSource();
        if (sumber == btnPrev) {
            bulanTampil = bulanTampil.minusMonths(1);
            refreshKalender();
        } else if (sumber == btnNext) {
            bulanTampil = bulanTampil.plusMonths(1);
            refreshKalender();
        } else if (sumber == btnHariIni) {
            bulanTampil = LocalDate.now().withDayOfMonth(1);
            tanggalDipilih = LocalDate.now();
            txtTanggal.setText(tanggalDipilih.toString());
            refreshKalender();
        } else if (sumber == btnCatat) {
            catatHaid();
        } else if (sumber == btnHapus) {
            hapusTerakhir();
        } else if (sumber == btnReset) {
            resetData();
        } else if (sumber == cmbSiklus || sumber == cmbDurasi) {
            refreshKalender();   // prediksi ikut berubah
            refreshInfo();
        }
    }

    // ====================== LOGIKA PROGRAM ======================

    private int getSiklus() {
        return (Integer) cmbSiklus.getSelectedItem();
    }

    private int getDurasi() {
        return (Integer) cmbDurasi.getSelectedItem();
    }

    private void catatHaid() {
        LocalDate tgl;
        try {
            tgl = LocalDate.parse(txtTanggal.getText().trim());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Format tanggal salah. Gunakan yyyy-MM-dd, contoh: 2026-12-14.",
                "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
            txtTanggal.requestFocus();
            return;
        }
        if (riwayat.contains(tgl)) {
            JOptionPane.showMessageDialog(this, "Tanggal tersebut sudah tercatat.",
                "Duplikat", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String gejala = "";
        if (chkKram.isSelected()) gejala += "kram perut, ";
        if (chkPusing.isSelected()) gejala += "sakit kepala, ";
        if (chkLelah.isSelected()) gejala += "lelah, ";
        gejala = gejala.isEmpty() ? "-" : gejala.substring(0, gejala.length() - 2);
        String teks = "Mood: " + cmbMood.getSelectedItem() + " | Gejala: " + gejala;

        // Sisipkan sesuai urutan tanggal
        int posisi = 0;
        while (posisi < riwayat.size() && riwayat.get(posisi).isBefore(tgl)) {
            posisi++;
        }
        riwayat.add(posisi, tgl);
        catatan.add(posisi, teks);
        bulanTampil = tgl.withDayOfMonth(1);

        refreshKalender();
        refreshInfo();
    }

    private void hapusTerakhir() {
        if (riwayat.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Belum ada data untuk dihapus.",
                "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        riwayat.remove(riwayat.size() - 1);
        catatan.remove(catatan.size() - 1);
        refreshKalender();
        refreshInfo();
    }

    private void resetData() {
        int pilihan = JOptionPane.showConfirmDialog(this,
            "Hapus semua data haid yang tercatat?", "Konfirmasi Reset",
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (pilihan == JOptionPane.YES_OPTION) {
            riwayat.clear();
            catatan.clear();
            tanggalDipilih = null;
            chkKram.setSelected(false);
            chkPusing.setSelected(false);
            chkLelah.setSelected(false);
            cmbMood.setSelectedIndex(0);
            refreshKalender();
            refreshInfo();
        }
    }

    private void keluarAplikasi() {
        int pilihan = JOptionPane.showConfirmDialog(this,
            "Yakin ingin keluar dari aplikasi?", "Konfirmasi Keluar",
            JOptionPane.YES_NO_OPTION);
        if (pilihan == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    /** Menentukan status sebuah tanggal (haid / prediksi / ovulasi / subur / biasa). */
    private Status statusHari(LocalDate d) {
        int siklus = getSiklus();
        int durasi = getDurasi();

        for (LocalDate mulai : riwayat) {              // haid yang sudah dicatat
            if (!d.isBefore(mulai) && d.isBefore(mulai.plusDays(durasi))) {
                return Status.HAID;
            }
        }
        if (riwayat.isEmpty()) return Status.BIASA;

        LocalDate terakhir = riwayat.get(riwayat.size() - 1);
        for (int k = 1; k <= 12; k++) {                // prediksi 12 siklus ke depan
            LocalDate mulai = terakhir.plusDays((long) k * siklus);
            if (!d.isBefore(mulai) && d.isBefore(mulai.plusDays(durasi))) {
                return Status.PREDIKSI;
            }
            LocalDate ovulasi = mulai.minusDays(14);   // ovulasi ~14 hari sebelum haid
            if (d.equals(ovulasi)) return Status.OVULASI;
            if (!d.isBefore(ovulasi.minusDays(5)) && !d.isAfter(ovulasi.plusDays(1))) {
                return Status.SUBUR;
            }
        }
        return Status.BIASA;
    }

    private void refreshKalender() {
        lblBulan.setText(NAMA_BULAN[bulanTampil.getMonthValue() - 1] + " " + bulanTampil.getYear());
        panelGrid.removeAll();

        int offset = bulanTampil.getDayOfWeek().getValue() - 1; // minggu mulai Senin
        for (int i = 0; i < offset; i++) {
            panelGrid.add(new JLabel(""));
        }
        for (int hari = 1; hari <= bulanTampil.lengthOfMonth(); hari++) {
            panelGrid.add(buatSelTanggal(bulanTampil.withDayOfMonth(hari)));
        }
        panelGrid.revalidate();
        panelGrid.repaint();
    }

    private javax.swing.border.Border borderSel(LocalDate tgl) {
        if (tgl.equals(tanggalDipilih)) {
            return BorderFactory.createLineBorder(new Color(255, 140, 0), 3);
        }
        if (tgl.equals(LocalDate.now())) {
            return BorderFactory.createLineBorder(new Color(30, 60, 160), 3);
        }
        return BorderFactory.createLineBorder(new Color(225, 225, 225));
    }

    private JLabel buatSelTanggal(final LocalDate tgl) {
        Status st = statusHari(tgl);
        final JLabel sel = new JLabel(String.valueOf(tgl.getDayOfMonth()), SwingConstants.CENTER);
        sel.setOpaque(true);
        sel.setBackground(st.latar);
        sel.setForeground(st.teks);
        sel.setFont(new Font("SansSerif", Font.BOLD, 16));
        sel.setBorder(borderSel(tgl));
        sel.setToolTipText(tgl + " - " + st.label);

        // MouseAdapter: override hanya method yang dibutuhkan
        sel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                tanggalDipilih = tgl;
                txtTanggal.setText(tgl.toString());
                if (e.getClickCount() == 2) {
                    catatHaid();          // klik 2x = catat sebagai mulai haid
                } else {
                    refreshKalender();
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                sel.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                sel.setBorder(borderSel(tgl));
            }
        });
        return sel;
    }

    private void refreshInfo() {
        String info;
        if (riwayat.isEmpty()) {
            info = "Belum ada data.\nPilih tanggal pada kalender lalu tekan 'Catat' "
                 + "untuk mencatat hari pertama haid.";
        } else {
            LocalDate terakhir = riwayat.get(riwayat.size() - 1);
            LocalDate hariIni = LocalDate.now();
            LocalDate berikut = terakhir.plusDays(getSiklus());
            while (berikut.isBefore(hariIni)) {
                berikut = berikut.plusDays(getSiklus());
            }
            LocalDate ovulasi = berikut.minusDays(14);
            long sisa = berikut.toEpochDay() - hariIni.toEpochDay();

            info = "Haid terakhir: " + terakhir
                 + "\nHaid berikutnya: " + berikut + " (" + sisa + " hari lagi)"
                 + "\nPerkiraan selesai: " + berikut.plusDays(getDurasi() - 1)
                 + "\nOvulasi: " + ovulasi
                 + "\nMasa subur: " + ovulasi.minusDays(5) + " s.d. " + ovulasi.plusDays(1);
        }
        areaInfo.setText(info + "\n\nCatatan: ini hanya perkiraan, bukan alat kontrasepsi atau diagnosis medis.");
        areaInfo.setCaretPosition(0);

        String r = "";
        for (int i = 0; i < riwayat.size(); i++) {
            r += (i + 1) + ". " + riwayat.get(i);
            if (i > 0) {
                r += "  (siklus " + (riwayat.get(i).toEpochDay() - riwayat.get(i - 1).toEpochDay()) + " hari)";
            }
            r += "\n   " + catatan.get(i) + "\n";
        }
        areaRiwayat.setText(riwayat.isEmpty() ? "Riwayat masih kosong." : r);
    }

    // ====================== MAIN ======================
    public void tampilkan() {
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new KalenderMenstruasiGUI().tampilkan();
            }
        });
    }
}
# Kalender Menstruasi (Java Swing GUI)

Aplikasi desktop sederhana berbasis **Java Swing** untuk mencatat hari pertama haid dan menampilkan
prediksi haid berikutnya, ovulasi, serta masa subur pada tampilan kalender bulanan.
Proyek ini dibuat sebagai tugas latihan/eksplorasi GUI.

## Identitas Mahasiswa

| Informasi | Keterangan |
| --- | --- |
| NAMA | Heni Patun Pidani |
| NIM | F1D02510009 |
| Mata Kuliah | Pemrograman Berorientasi Objek (PBO) |

## Screenshot

(Tambahkan Screenshot1.png dan Screenshot2.png dari hasil menjalankan program)

## Pemetaan Komponen GUI

### 1. Top-level Container Class
| Class | Fungsi |
| --- | --- |
| `JFrame` | Jendela utama. `KalenderMenstruasiGUI` meng-extend `JFrame`. |

### 2. Intermediate Container Class
| Class | Fungsi |
| --- | --- |
| `JPanel` | Header, panel kalender, panel nama hari, grid tanggal, legenda, panel tombol. |
| `JTabbedPane` | Tab "Catat Haid" dan "Riwayat" di sisi kanan. |
| `JScrollPane` | Pembungkus area teks ringkasan dan riwayat agar bisa di-scroll. |

### 3. Atomic Component Class
| Class | Fungsi |
| --- | --- |
| `JButton` | Bulan sebelumnya/berikutnya, Hari Ini, Catat, Hapus Terakhir, Reset. |
| `JLabel` | Judul bulan, nama hari, sel tanggal, legenda warna. |
| `JTextField` | Input tanggal mulai haid (`yyyy-MM-dd`). |
| `JComboBox` | Lama siklus (21-45 hari), lama haid (2-10 hari), dan mood. |
| `JCheckBox` | Gejala: kram perut, sakit kepala, lelah. |
| `JTextArea` | Ringkasan prediksi dan daftar riwayat. |

### 4. Layout Classes (5 buah)
| Layout | Dipakai pada |
| --- | --- |
| `BorderLayout` | Frame utama (header, kalender, panel kanan, legenda) dan header bulan. |
| `GridLayout` | Baris nama hari (1x7) dan grid tanggal (7 kolom). |
| `FlowLayout` | Legenda warna, panel tombol, tombol di header. |
| `GridBagLayout` | Form input pada tab "Catat Haid". |
| `BoxLayout` | Susunan vertikal checkbox gejala. |

### 5. Event Listener
| Listener | Jenis | Method yang di-override | Fungsi |
| --- | --- | --- | --- |
| `ActionListener` | Interface (di-implement frame) | `actionPerformed` | Semua tombol dan pilihan siklus/durasi. |
| `MouseAdapter` | Adapter class | `mouseClicked`, `mouseEntered`, `mouseExited` | Pilih tanggal, klik 2x = catat, efek hover. |
| `KeyAdapter` | Adapter class | `keyPressed` | ENTER di kolom tanggal = catat. |
| `WindowAdapter` | Adapter class | `windowClosing` | Konfirmasi sebelum keluar. |

## Fitur Utama

1. Kalender bulanan dengan navigasi bulan, hari ini diberi border biru.
2. Catat tanggal mulai haid, lengkap dengan mood dan gejala.
3. Prediksi otomatis: haid berikutnya (12 siklus ke depan), ovulasi, dan masa subur.
4. Pewarnaan kalender: haid (merah), prediksi haid (pink), ovulasi (ungu), masa subur (hijau).
5. Riwayat pencatatan beserta selisih hari antar siklus.
6. Validasi format tanggal dan konfirmasi dengan `JOptionPane`.

## Rumus Prediksi

```
Haid berikutnya = Haid terakhir + Lama siklus
Ovulasi         = Haid berikutnya - 14 hari
Masa subur      = Ovulasi - 5 hari  s.d.  Ovulasi + 1 hari
```

> Catatan: hasil hanya perkiraan, bukan alat kontrasepsi dan bukan diagnosis medis.

## Cara Menjalankan

```
git clone https://github.com/USERNAME/NAMA_REPO.git
cd NAMA_REPO/src
javac KalenderMenstruasiGUI.java
java KalenderMenstruasiGUI
```

## Panduan Penggunaan

1. Klik sebuah tanggal pada kalender (atau ketik di kolom tanggal).
2. Atur lama siklus dan lama haid, pilih mood dan gejala jika perlu.
3. Tekan **Catat** (atau klik 2x pada tanggal) untuk menyimpan hari pertama haid.
4. Lihat prediksi pada kalender dan ringkasan di tab "Catat Haid".
5. Gunakan **Hapus Terakhir** untuk membatalkan catatan terakhir, atau **Reset** untuk mengosongkan semua data.
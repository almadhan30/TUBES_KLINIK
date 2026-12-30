package view;

import dao.PasienDao;
import dao.PasienDaoImpl;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Pasien;
import model.User;

/** Tampilan Swing untuk mengelola data pasien: tambah, ubah, hapus, cari. */
public class PasienView extends JFrame {
    private final PasienDao pasienDao = new PasienDaoImpl();
    private List<Pasien> data = new ArrayList<>();

    private final JTextField txtNik = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JTextField txtTanggal = new JTextField();
    private final JComboBox<String> cmbJk = new JComboBox<>(new String[] { "L", "P" });
    private final JTextField txtAlamat = new JTextField();
    private final JTextField txtTelepon = new JTextField();
    private final JTextField txtCari = new JTextField(20);

    private final DefaultTableModel model = new DefaultTableModel(
            new String[] { "ID", "NIK", "Nama", "Tgl Lahir", "JK", "Alamat", "Telepon" }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    public PasienView(User user) {
        if (user == null ||
                (!"ADMIN".equalsIgnoreCase(user.getRole())
                        && !"RESEPSIONIS".equalsIgnoreCase(user.getRole()))) {

            JOptionPane.showMessageDialog(
                    null,
                    "Anda tidak memiliki hak akses ke halaman Data Pasien.",
                    "Akses Ditolak",
                    JOptionPane.WARNING_MESSAGE);

            dispose();
            return;
        }

        setTitle("Data Pasien - Klinik Pratama");
        setSize(850, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("NIK (16 digit)"));
        form.add(txtNik);
        form.add(new JLabel("Nama"));
        form.add(txtNama);
        form.add(new JLabel("Tanggal Lahir (2000-12-31)"));
        form.add(txtTanggal);
        form.add(new JLabel("Jenis Kelamin"));
        form.add(cmbJk);
        form.add(new JLabel("Alamat"));
        form.add(txtAlamat);
        form.add(new JLabel("No. Telepon"));
        form.add(txtTelepon);

        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersih = new JButton("Bersihkan");
        JButton btnCari = new JButton("Cari");

        JPanel tombol = new JPanel();
        tombol.add(btnTambah);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersih);
        tombol.add(txtCari);
        tombol.add(btnCari);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);

        btnTambah.addActionListener(e -> tambahPasien());
        btnUbah.addActionListener(e -> ubahPasien());
        btnHapus.addActionListener(e -> hapusPasien());
        btnBersih.addActionListener(e -> bersihkan());
        btnCari.addActionListener(e -> cariPasien());
        tabel.getSelectionModel().addListSelectionListener(e -> isiForm());

        tampilDataPasien();
    }

    public void tampilDataPasien() {
        txtCari.setText("");
        cariPasien();
    }

    public void cariPasien() {
        try {
            data = pasienDao.search(txtCari.getText().trim());
            model.setRowCount(0);
            for (Pasien p : data) {
                model.addRow(new Object[] { p.getIdPasien(), p.getNik(), p.getNama(),
                        p.getTanggalLahir(), p.getJenisKelamin(), p.getAlamat(), p.getNoTelepon() });
            }
        } catch (SQLException e) {
            pesan("Gagal mengambil data: " + e.getMessage());
        }
    }

    public void tambahPasien() {
        Pasien p = bacaForm();
        if (p == null) {
            return;
        }
        try {
            pasienDao.insert(p);
            selesai("Pasien berhasil ditambahkan.");
        } catch (SQLIntegrityConstraintViolationException e) {
            pesan("NIK sudah terdaftar.");
        } catch (SQLException e) {
            pesan("Gagal menambah: " + e.getMessage());
        }
    }

    public void ubahPasien() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            pesan("Pilih pasien di tabel dulu.");
            return;
        }
        Pasien p = bacaForm();
        if (p == null) {
            return;
        }
        p.setIdPasien(data.get(baris).getIdPasien());
        try {
            pasienDao.update(p);
            selesai("Data pasien berhasil diubah.");
        } catch (SQLIntegrityConstraintViolationException e) {
            pesan("NIK sudah dipakai pasien lain.");
        } catch (SQLException e) {
            pesan("Gagal mengubah: " + e.getMessage());
        }
    }

    public void hapusPasien() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            pesan("Pilih pasien di tabel dulu.");
            return;
        }
        Pasien p = data.get(baris);
        int jawab = JOptionPane.showConfirmDialog(this, "Hapus pasien " + p.getNama() + "?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            pasienDao.delete(p.getIdPasien());
            selesai("Pasien berhasil dihapus.");
        } catch (SQLIntegrityConstraintViolationException e) {
            pesan("Pasien tidak bisa dihapus karena sudah punya pendaftaran.");
        } catch (SQLException e) {
            pesan("Gagal menghapus: " + e.getMessage());
        }
    }

    // Mengambil isi form dan memeriksanya; null kalau ada yang salah
    private Pasien bacaForm() {
        String nik = txtNik.getText().trim();
        String nama = txtNama.getText().trim();
        String tanggal = txtTanggal.getText().trim();

        if (!nik.matches("\\d{16}") || nama.isEmpty()) {
            pesan("NIK harus 16 angka dan nama wajib diisi.");
            return null;
        }

        Pasien p = new Pasien();
        try {
            if (!tanggal.isEmpty()) {
                p.setTanggalLahir(Date.valueOf(LocalDate.parse(tanggal)));
            }
        } catch (DateTimeParseException e) {
            pesan("Format tanggal harus tahun-bulan-hari, contoh 2000-12-31.");
            return null;
        }
        p.setNik(nik);
        p.setNama(nama);
        p.setJenisKelamin((String) cmbJk.getSelectedItem());
        p.setAlamat(txtAlamat.getText().trim());
        p.setNoTelepon(txtTelepon.getText().trim());
        return p;
    }

    // Menyalin baris yang diklik ke form
    private void isiForm() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            return;
        }
        Pasien p = data.get(baris);
        txtNik.setText(p.getNik());
        txtNama.setText(p.getNama());
        txtTanggal.setText(Objects.toString(p.getTanggalLahir(), ""));
        cmbJk.setSelectedItem(p.getJenisKelamin());
        txtAlamat.setText(p.getAlamat());
        txtTelepon.setText(p.getNoTelepon());
    }

    private void bersihkan() {
        tabel.clearSelection();
        txtNik.setText("");
        txtNama.setText("");
        txtTanggal.setText("");
        cmbJk.setSelectedIndex(0);
        txtAlamat.setText("");
        txtTelepon.setText("");
    }

    private void selesai(String teks) {
        pesan(teks);
        bersihkan();
        tampilDataPasien();
    }

    private void pesan(String teks) {
        JOptionPane.showMessageDialog(this, teks);
    }

}
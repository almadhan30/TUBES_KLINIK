package view;

import dao.PasienDao;
import dao.PasienDaoImpl;
import dao.PendaftaranDao;
import dao.PendaftaranDaoJdbc;
import dao.UserDao;
import dao.UserDaoJdbc;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Pasien;
import model.Pendaftaran;
import model.User;

/** Tampilan Swing untuk mendaftarkan pasien dan mengubah status pendaftaran. */
public class PendaftaranView extends JFrame {

    private final PendaftaranDao pendaftaranDao = new PendaftaranDaoJdbc();
    private final PasienDao pasienDao = new PasienDaoImpl();
    private final UserDao userDao = new UserDaoJdbc();

    private List<Pasien> daftarPasien = new ArrayList<>();
    private List<User> daftarUser = new ArrayList<>();
    private List<Pendaftaran> data = new ArrayList<>();

    private final JComboBox<String> cmbPasien = new JComboBox<>();
    private final JComboBox<String> cmbPetugas = new JComboBox<>();
    private final JTextField txtKeluhan = new JTextField();

    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[] { "Menunggu", "Diperiksa", "Selesai" });

    private final DefaultTableModel model = new DefaultTableModel(
            new String[] { "ID", "Pasien", "Petugas", "Tanggal", "Keluhan", "Status" }, 0) {

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tabel = new JTable(model);

    public PendaftaranView(User user) {

        // Pemeriksaan hak akses pengguna
        if (user == null ||
                (!"ADMIN".equalsIgnoreCase(user.getRole())
                        && !"RESEPSIONIS".equalsIgnoreCase(user.getRole()))) {

            JOptionPane.showMessageDialog(
                    null,
                    "Anda tidak memiliki hak akses ke halaman Pendaftaran.",
                    "Akses Ditolak",
                    JOptionPane.WARNING_MESSAGE);

            dispose();
            return;
        }

        setTitle("Pendaftaran - Klinik Pratama");
        setSize(850, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));

        form.add(new JLabel("Pasien"));
        form.add(cmbPasien);

        form.add(new JLabel("Petugas"));
        form.add(cmbPetugas);

        form.add(new JLabel("Keluhan Awal"));
        form.add(txtKeluhan);

        form.add(new JLabel("Status"));
        form.add(cmbStatus);

        JButton btnDaftar = new JButton("Daftarkan");
        JButton btnStatus = new JButton("Ubah Status");

        JPanel tombol = new JPanel();
        tombol.add(btnDaftar);
        tombol.add(btnStatus);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);

        btnDaftar.addActionListener(e -> tambahPendaftaran());
        btnStatus.addActionListener(e -> ubahStatus());

        muatPilihan();
        tampilDataPendaftaran();
    }

    // Mengisi pilihan pasien dan petugas dari database
    private void muatPilihan() {
        try {
            daftarPasien = pasienDao.findAll();
            daftarUser = userDao.findAll();

            for (Pasien p : daftarPasien) {
                cmbPasien.addItem(p.getNik() + " - " + p.getNama());
            }

            for (User u : daftarUser) {
                cmbPetugas.addItem(u.getNamaLengkap());
            }

        } catch (SQLException e) {
            pesan("Gagal memuat pilihan: " + e.getMessage());
        }
    }

    // Menampilkan seluruh data pendaftaran
    public void tampilDataPendaftaran() {
        try {
            data = pendaftaranDao.findAll();
            model.setRowCount(0);

            for (Pendaftaran d : data) {
                model.addRow(new Object[] {
                        d.getIdPendaftaran(),
                        namaPasien(d.getIdPasien()),
                        namaPetugas(d.getIdUser()),
                        d.getTanggalPendaftaran(),
                        d.getKeluhanAwal(),
                        d.getStatus()
                });
            }

        } catch (SQLException e) {
            pesan("Gagal mengambil data: " + e.getMessage());
        }
    }

    // Menambahkan pendaftaran pasien
    public void tambahPendaftaran() {
        int pasien = cmbPasien.getSelectedIndex();
        int petugas = cmbPetugas.getSelectedIndex();
        String keluhan = txtKeluhan.getText().trim();

        if (pasien < 0 || petugas < 0 || keluhan.isEmpty()) {
            pesan("Pasien, petugas, dan keluhan wajib diisi.");
            return;
        }

        Pendaftaran d = new Pendaftaran();

        d.setIdPasien(daftarPasien.get(pasien).getIdPasien());
        d.setIdUser(daftarUser.get(petugas).getId());
        d.setTanggalPendaftaran(new Date());
        d.setKeluhanAwal(keluhan);
        d.setStatus("Menunggu");

        try {
            pendaftaranDao.insert(d);

            txtKeluhan.setText("");
            tampilDataPendaftaran();

            pesan("Pendaftaran berhasil.");

        } catch (SQLException e) {
            pesan("Gagal mendaftar: " + e.getMessage());
        }
    }

    // Mengubah status pendaftaran
    private void ubahStatus() {
        int baris = tabel.getSelectedRow();

        if (baris < 0) {
            pesan("Pilih pendaftaran di tabel dulu.");
            return;
        }

        Pendaftaran d = data.get(baris);
        d.ubahStatus((String) cmbStatus.getSelectedItem());

        try {
            pendaftaranDao.update(d);
            tampilDataPendaftaran();

            pesan("Status berhasil diubah.");

        } catch (SQLException e) {
            pesan("Gagal mengubah: " + e.getMessage());
        }
    }

    // Mengambil nama pasien berdasarkan ID
    private String namaPasien(int id) {
        for (Pasien p : daftarPasien) {
            if (p.getIdPasien() == id) {
                return p.getNama();
            }
        }

        return "?";
    }

    // Mengambil nama petugas berdasarkan ID
    private String namaPetugas(int id) {
        for (User u : daftarUser) {
            if (u.getId() == id) {
                return u.getNamaLengkap();
            }
        }

        return "?";
    }

    // Menampilkan pesan kepada pengguna
    private void pesan(String teks) {
        JOptionPane.showMessageDialog(this, teks);
    }
}
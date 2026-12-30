package view;

import javax.swing.*;
import java.awt.*;
import model.User;
import report.ReportView;

public class DashboardView extends JFrame {

    public DashboardView(User user) {
        setTitle("Dashboard - Klinik Pratama");
        setSize(700, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("KLINIK PRATAMA", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 26));

        JPanel info = new JPanel(new GridLayout(2, 1));
        info.setBackground(Color.WHITE);
        info.add(new JLabel("Selamat datang, " + user.getNamaLengkap()));
        info.add(new JLabel("Role: " + user.getRole()));

        JPanel menu = new JPanel(new GridLayout(0, 2, 15, 15));
        menu.setBackground(Color.WHITE);

        // Menu khusus ADMIN
        if ("ADMIN".equalsIgnoreCase(user.getRole())) {

            tambahTombolAksi(menu, "Data Pasien",
                    () -> new PasienView(user).setVisible(true));

            tambahTombolAksi(menu, "Pendaftaran",
                    () -> new PendaftaranView(user).setVisible(true));
            tambahTombolAksi(menu, "Data Obat",
                    () -> new ObatView().setVisible(true));
            tambahTombolAksi(menu, "Resep",
                    () -> new ResepView().setVisible(true));
            tambahTombolAksi(menu, "Pembayaran",
                    () -> new PembayaranView().setVisible(true));
            tambahTombol(menu, "Laporan", new ReportView());

            // Menu khusus RESEPSIONIS
        } else if ("RESEPSIONIS".equalsIgnoreCase(user.getRole())) {

            tambahTombolAksi(menu, "Data Pasien",
                    () -> new PasienView(user).setVisible(true));
            tambahTombolAksi(menu, "Pendaftaran",
                    () -> new PendaftaranView(user).setVisible(true));
            tambahTombolAksi(menu, "Pendaftaran",
                    () -> new PendaftaranView(user).setVisible(true));

            // Menu khusus DOKTER
        } else if ("DOKTER".equalsIgnoreCase(user.getRole())) {

            String dokterUsername = (user.getUsername() == null || user.getUsername().isBlank())
                    ? "dokter01"
                    : user.getUsername();

            tambahTombolAksi(menu, "Pemeriksaan", () -> {
                new PemeriksaanDokterView(dokterUsername).setVisible(true);
            tambahTombolAksi(menu, "Resep",
                    () -> new ResepView().setVisible(true));
            tambahTombolAksi(menu, "Data Obat",
                    () -> new ObatView().setVisible(true));
            });
        }

        // Tombol Logout
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginView().setVisible(true);
        });

        panel.add(title, BorderLayout.NORTH);
        panel.add(info, BorderLayout.CENTER);
        panel.add(menu, BorderLayout.SOUTH);

        add(panel, BorderLayout.CENTER);
        add(btnLogout, BorderLayout.SOUTH);
    }

    // Membuat tombol untuk membuka halaman JFrame
    private void tambahTombol(JPanel panel, String nama, JFrame halaman) {
        tambahTombolAksi(panel, nama, () -> {
            if (halaman != null) {
                halaman.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Fitur " + nama + " belum tersedia.");
            }
        });
    }

    // Membuat tombol dengan aksi tertentu
    private void tambahTombolAksi(JPanel panel, String nama, Runnable aksi) {
        JButton tombol = new JButton(nama);
        tombol.setFont(new Font("Arial", Font.BOLD, 14));
        tombol.addActionListener(e -> aksi.run());
        panel.add(tombol);
    }
}
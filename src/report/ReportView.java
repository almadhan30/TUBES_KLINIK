package report;

import dao.ReportDaoJdbc;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;
import java.util.Calendar;

public class ReportView extends JFrame {

    private JSpinner tanggalAwal;
    private JSpinner tanggalAkhir;
    private JTable tabel;
    private DefaultTableModel model;

    public ReportView() {
        setTitle("Laporan Pendaftaran - Klinik Pratama");
        setSize(1100, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel judul = new JLabel(
                "LAPORAN PENDAFTARAN PASIEN",
                SwingConstants.CENTER);
        judul.setFont(new Font("Arial", Font.BOLD, 22));

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));

        tanggalAwal = buatDateSpinner();
        tanggalAkhir = buatDateSpinner();

        JButton btnTampilkan = new JButton("Tampilkan Laporan");
        JButton btnCetak = new JButton("Cetak Laporan");

        filter.add(new JLabel("Tanggal Awal:"));
        filter.add(tanggalAwal);
        filter.add(new JLabel("Tanggal Akhir:"));
        filter.add(tanggalAkhir);
        filter.add(btnTampilkan);
        filter.add(btnCetak);

        String[] kolom = {
                "ID",
                "Nama Pasien",
                "NIK",
                "Nama Petugas",
                "Tanggal Pendaftaran",
                "Keluhan Awal",
                "Status"
        };

        model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabel = new JTable(model);
        tabel.setAutoCreateRowSorter(true);

        JScrollPane scroll = new JScrollPane(tabel);

        btnTampilkan.addActionListener(e -> tampilkanLaporan());
        btnCetak.addActionListener(e -> cetakLaporan());

        JPanel atas = new JPanel(new BorderLayout(10, 10));
        atas.add(judul, BorderLayout.NORTH);
        atas.add(filter, BorderLayout.SOUTH);

        panel.add(atas, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        add(panel);
    }

    private JSpinner buatDateSpinner() {
        JSpinner spinner = new JSpinner(
                new SpinnerDateModel());

        spinner.setEditor(new JSpinner.DateEditor(
                spinner, "dd-MM-yyyy"));

        return spinner;
    }

    private void tampilkanLaporan() {
        java.util.Date awal = (java.util.Date) tanggalAwal.getValue();
        java.util.Date akhir = (java.util.Date) tanggalAkhir.getValue();

        if (awal.after(akhir)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Tanggal awal tidak boleh melebihi tanggal akhir!");
            return;
        }

        try {
            Date sqlAwal = new Date(awal.getTime());
            Date sqlAkhir = new Date(akhir.getTime());

            ReportDaoJdbc dao = new ReportDaoJdbc();

            List<Map<String, Object>> data = dao.getLaporanPendaftaran(sqlAwal, sqlAkhir);

            model.setRowCount(0);

            SimpleDateFormat format = new SimpleDateFormat("dd-MM-yyyy HH:mm");

            for (Map<String, Object> row : data) {
                Object tanggal = row.get("tanggal_pendaftaran");

                model.addRow(new Object[] {
                        row.get("id_pendaftaran"),
                        row.get("nama_pasien"),
                        row.get("nik"),
                        row.get("nama_petugas"),
                        tanggal == null ? "" : format.format(tanggal),
                        row.get("keluhan_awal"),
                        row.get("status")
                });
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Laporan berhasil dimuat. Total data: " + data.size());

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal mengambil laporan: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void cetakLaporan() {
        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Tidak ada data untuk dicetak!");
            return;
        }

        try {
            boolean berhasil = tabel.print(
                    JTable.PrintMode.FIT_WIDTH,
                    new java.text.MessageFormat("Laporan Pendaftaran Pasien"),
                    new java.text.MessageFormat("Halaman {0}"));

            if (berhasil) {
                JOptionPane.showMessageDialog(
                        this,
                        "Proses pencetakan selesai.");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal mencetak laporan: " + e.getMessage());
        }
    }
}
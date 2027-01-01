package view;

import dao.PembayaranDao;
import dao.ResepDao;
import java.awt.BorderLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Pembayaran;

public class PembayaranView extends JFrame {
    private final PembayaranDao dao = new PembayaranDao();
    private final ResepDao resepDao = new ResepDao();
    private List<Pembayaran> data = new ArrayList<>();
    private final JComboBox<String> cmbMetode = new JComboBox<>(new String[]{"Tunai", "Transfer", "QRIS"});
    private final DefaultTableModel model = new DefaultTableModel(new String[]{
            "No. Resep", "Pasien", "Obat", "Pemeriksaan", "Total", "Status", "Metode"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabel = new JTable(model);

    public PembayaranView() {
        setTitle("Pembayaran");
        setSize(850, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JButton btnRincian = new JButton("Lihat Resep");
        JButton btnBayar = new JButton("Bayar");
        JButton btnBatal = new JButton("Batalkan Resep");
        JPanel bawah = new JPanel();
        bawah.add(btnRincian);
        bawah.add(new JLabel("Metode"));
        bawah.add(cmbMetode);
        bawah.add(btnBayar);
        bawah.add(btnBatal);
        JButton btnKembali = new JButton("Kembali");
        btnKembali.addActionListener(e -> dispose());
        bawah.add(btnKembali);

        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        btnRincian.addActionListener(e -> aksi("rincian"));
        btnBayar.addActionListener(e -> aksi("bayar"));
        btnBatal.addActionListener(e -> aksi("batal"));
        muat();
    }

    private void muat() {
        try {
            data = dao.findAll();
            model.setRowCount(0);
            for (Pembayaran b : data) {
                model.addRow(new Object[]{b.getIdResep(), b.getNamaPasien(), b.getBiayaObat(),
                    b.getBiayaPemeriksaan(), b.getTotal(), b.getStatus(), b.getMetode()});
            }
        } catch (SQLException e) {
            pesan(e.getMessage());
        }
    }

    private void aksi(String jenis) {
        int i = tabel.getSelectedRow();
        if (i < 0) {
            pesan("Pilih data di tabel dulu.");
            return;
        }
        Pembayaran b = data.get(i);
        try {
            if (jenis.equals("rincian")) {
                pesan(resepDao.rincian(b.getIdResep()) + "\nTotal: Rp" + b.getTotal());
                return;
            }
            String tanya = jenis.equals("bayar") ? "Terima pembayaran Rp" + b.getTotal() + "?" : "Batalkan resep ini?";
            if (JOptionPane.showConfirmDialog(this, tanya, "Konfirmasi",
                    JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                return;
            }
            if (jenis.equals("batal")) {
                resepDao.batalkan(b.getIdResep());
                pesan("Resep dibatalkan.");
            } else {
                boolean sukses = dao.bayar(b.getIdPembayaran(), (String) cmbMetode.getSelectedItem());
                pesan(sukses ? "Pembayaran berhasil." : "Tagihan sudah lunas.");
            }
            muat();
        } catch (SQLException e) {
            pesan(e.getMessage());
        }
    }

    private void pesan(String teks) {
        JOptionPane.showMessageDialog(this, teks);
    }
}

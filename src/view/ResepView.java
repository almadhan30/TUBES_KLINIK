package view;

import dao.ObatDao;
import dao.ResepDao;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.DetailResep;
import model.Obat;
import model.Resep;

public class ResepView extends JFrame {
    private final ResepDao resepDao = new ResepDao();
    private final List<Integer> idDaftar = new ArrayList<>();
    private final List<String> keterangan = new ArrayList<>();
    private Resep resep = new Resep();

    private final JComboBox<String> cmbDaftar = new JComboBox<>();
    private final JTextField txtHasil = new JTextField();
    private final JTextField txtBiaya = new JTextField("50000");
    private final JComboBox<Obat> cmbObat = new JComboBox<>();
    private final JSpinner spnJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
    private final JTextField txtAturan = new JTextField("3 x 1 sehari");
    private final JLabel lblTotal = new JLabel();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Obat", "Jumlah", "Aturan Pakai", "Subtotal"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabel = new JTable(model);

    public ResepView() {
        setTitle("Resep");
        setSize(750, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Pemeriksaan"));
        form.add(cmbDaftar);
        form.add(new JLabel("Hasil Pemeriksaan"));
        form.add(txtHasil);
        form.add(new JLabel("Biaya Pemeriksaan"));
        form.add(txtBiaya);
        form.add(new JLabel("Obat"));
        form.add(cmbObat);
        form.add(new JLabel("Jumlah"));
        form.add(spnJumlah);
        form.add(new JLabel("Aturan Pakai"));
        form.add(txtAturan);

        JButton btnTambah = new JButton("Tambah Obat");
        JButton btnHapus = new JButton("Hapus Obat");
        JButton btnSimpan = new JButton("Simpan Resep");
        JPanel bawah = new JPanel();
        bawah.add(btnTambah);
        bawah.add(btnHapus);
        bawah.add(btnSimpan);
        bawah.add(lblTotal);
        JButton btnKembali = new JButton("Kembali");
        btnKembali.addActionListener(e -> dispose());
        bawah.add(btnKembali);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        txtHasil.setEditable(false);
        cmbDaftar.addActionListener(e -> tampilKeterangan());
        btnTambah.addActionListener(e -> tambahObat());
        btnHapus.addActionListener(e -> {
            int i = tabel.getSelectedRow();
            if (i >= 0) {
                resep.getDetails().remove(i);
                tampil();
            }
        });
        btnSimpan.addActionListener(e -> simpan());
        muat();
    }

    private void muat() {
        try {
            cmbDaftar.removeAllItems();
            idDaftar.clear();
            keterangan.clear();
            for (Map.Entry<Integer, String[]> d : resepDao.pemeriksaanTanpaResep().entrySet()) {
                idDaftar.add(d.getKey());
                keterangan.add(d.getValue()[1]);
                cmbDaftar.addItem(d.getValue()[0]);
            }
            tampilKeterangan();
            cmbObat.removeAllItems();
            for (Obat o : new ObatDao().findAll()) {
                cmbObat.addItem(o);
            }
            tampil();
        } catch (SQLException e) {
            pesan(e.getMessage());
        }
    }

    private void tampilKeterangan() {
        int i = cmbDaftar.getSelectedIndex();
        txtHasil.setText(i >= 0 && i < keterangan.size() ? keterangan.get(i) : "");
        txtHasil.setToolTipText(txtHasil.getText());
    }

    private void tambahObat() {
        Obat o = (Obat) cmbObat.getSelectedItem();
        if (o == null) {
            pesan("Isi data obat dulu.");
            return;
        }
        int jumlah = (Integer) spnJumlah.getValue();
        for (DetailResep d : resep.getDetails()) {
            if (d.getObat().getIdObat() == o.getIdObat()) {
                pesan("Obat sudah ada di daftar.");
                return;
            }
        }
        if (jumlah > o.getStok()) {
            pesan("Stok tidak cukup.");
            return;
        }
        resep.getDetails().add(new DetailResep(o, jumlah, txtAturan.getText().trim()));
        tampil();
    }

    // Menghitung ulang biaya pemeriksaan dan total
    private boolean bacaBiaya() {
        try {
            long biaya = Long.parseLong(txtBiaya.getText().trim());
            resep.setBiayaPemeriksaan(biaya);
            return biaya >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private void tampil() {
        model.setRowCount(0);
        for (DetailResep d : resep.getDetails()) {
            model.addRow(new Object[]{d.getObat().getNama(), d.getJumlah(), d.getAturanPakai(), d.getSubtotal()});
        }
        bacaBiaya();
        lblTotal.setText("Obat: Rp" + resep.getBiayaObat() + " | Total: Rp" + resep.getTotal());
    }

    private void simpan() {
        int i = cmbDaftar.getSelectedIndex();
        if (i < 0 || !bacaBiaya()) {
            pesan("Pilih pemeriksaan dan isi biaya dengan benar.");
            return;
        }
        resep.setIdPemeriksaan(idDaftar.get(i));
        try {
            resepDao.simpan(resep);
            pesan("Resep tersimpan. Total tagihan: Rp" + resep.getTotal());
            resep = new Resep();
            muat();
        } catch (SQLException e) {
            pesan("Gagal menyimpan: " + e.getMessage());
        }
    }

    private void pesan(String teks) {
        JOptionPane.showMessageDialog(this, teks);
    }
}
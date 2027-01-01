package view;

import dao.ObatDao;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Obat;

public class ObatView extends JFrame {
    private final ObatDao dao = new ObatDao();
    private List<Obat> data = new ArrayList<>();
    private final JTextField txtNama = new JTextField();
    private final JTextField txtHarga = new JTextField();
    private final JTextField txtStok = new JTextField();
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"Nama", "Harga", "Stok"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabel = new JTable(model);

    public ObatView() {
        setTitle("Data Obat");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Nama Obat"));
        form.add(txtNama);
        form.add(new JLabel("Harga"));
        form.add(txtHarga);
        form.add(new JLabel("Stok"));
        form.add(txtStok);

        JButton btnSimpan = new JButton("Simpan");
        JButton btnBaru = new JButton("Baru");
        JPanel tombol = new JPanel();
        tombol.add(btnSimpan);
        JButton btnHapus = new JButton("Hapus");
        btnHapus.addActionListener(e -> hapus());
        tombol.add(btnHapus);
        tombol.add(btnBaru);
        JButton btnKembali = new JButton("Kembali");
        btnKembali.addActionListener(e -> dispose());
        tombol.add(btnKembali);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);

        btnSimpan.addActionListener(e -> simpan());
        btnBaru.addActionListener(e -> {
            tabel.clearSelection();
            txtNama.setText("");
            txtHarga.setText("");
            txtStok.setText("");
        });
        tabel.getSelectionModel().addListSelectionListener(e -> {
            int i = tabel.getSelectedRow();
            if (i >= 0) {
                txtNama.setText(data.get(i).getNama());
                txtHarga.setText(String.valueOf(data.get(i).getHarga()));
                txtStok.setText(String.valueOf(data.get(i).getStok()));
            }
        });
        muat();
    }

    private void muat() {
        try {
            data = dao.findAll();
            model.setRowCount(0);
            for (Obat o : data) {
                model.addRow(new Object[]{o.getNama(), o.getHarga(), o.getStok()});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void simpan() {
        try {
            String nama = txtNama.getText().trim();
            long harga = Long.parseLong(txtHarga.getText().trim());
            int stok = Integer.parseInt(txtStok.getText().trim());
            if (nama.isEmpty() || harga < 0 || stok < 0) {
                throw new NumberFormatException();
            }
            int i = tabel.getSelectedRow();
            dao.save(new Obat(i < 0 ? 0 : data.get(i).getIdObat(), nama, harga, stok));
            muat();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Isi nama, harga, dan stok dengan benar.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + e.getMessage());
        }
    }

        private void hapus() {
        int i = tabel.getSelectedRow();
        if (i < 0) {
            JOptionPane.showMessageDialog(this, "Pilih obat di tabel dulu.");
            return;
        }
        Obat o = data.get(i);
        if (JOptionPane.showConfirmDialog(this, "Hapus " + o.getNama() + "?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.delete(o.getIdObat());
            txtNama.setText("");
            txtHarga.setText("");
            txtStok.setText("");
            muat();
        } catch (java.sql.SQLIntegrityConstraintViolationException e) {
            JOptionPane.showMessageDialog(this, "Obat sudah dipakai di resep, tidak bisa dihapus.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menghapus: " + e.getMessage());
        }
    }
}

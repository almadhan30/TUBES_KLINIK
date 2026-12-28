package view;

import dao.PemeriksaanDao;
import dao.PemeriksaanDaoJdbc;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import model.Pemeriksaan;

public class PemeriksaanDokterView extends JFrame {
    private final String usernameDokter;
    private final PemeriksaanDao pemeriksaanDao = new PemeriksaanDaoJdbc();

    private final JTextField txtKode = new JTextField();
    private final JTextField txtPasien = new JTextField();
    private final JTextField txtKeluhan = new JTextField();
    private final JTextField txtDiagnosa = new JTextField();
    private final JTextField txtResep = new JTextField();
    private final JTextField txtCatatan = new JTextField();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Kode", "Pasien", "Keluhan", "Diagnosa", "Resep", "Catatan", "Waktu"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(tableModel);
    private Integer selectedId = null;

    public PemeriksaanDokterView(String usernameDokter) {
        this.usernameDokter = (usernameDokter == null || usernameDokter.isBlank()) ? "dokter01" : usernameDokter;
        setTitle("Pemeriksaan Pasien - Dokter (" + this.usernameDokter + ")");
        setSize(920, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initComponents();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(8, 8));

        JPanel formPanel = new JPanel(new GridLayout(6, 2, 8, 6));
        formPanel.setBorder(BorderFactory.createTitledBorder("Input Pemeriksaan"));
        formPanel.add(new JLabel("Kode Pendaftaran:"));
        formPanel.add(txtKode);
        formPanel.add(new JLabel("Nama Pasien:"));
        formPanel.add(txtPasien);
        formPanel.add(new JLabel("Keluhan:"));
        formPanel.add(txtKeluhan);
        formPanel.add(new JLabel("Diagnosa:"));
        formPanel.add(txtDiagnosa);
        formPanel.add(new JLabel("Resep Obat:"));
        formPanel.add(txtResep);
        formPanel.add(new JLabel("Catatan Dokter:"));
        formPanel.add(txtCatatan);

        JButton btnSimpan = new JButton("Simpan");
        JButton btnUpdate = new JButton("Update");
        JButton btnHapus = new JButton("Hapus");
        JButton btnClear = new JButton("Bersihkan");
        JButton btnRefresh = new JButton("Refresh");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(btnSimpan);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnHapus);
        buttonPanel.add(btnClear);
        buttonPanel.add(btnRefresh);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                selectedId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
                txtKode.setText(str(tableModel.getValueAt(row, 1)));
                txtPasien.setText(str(tableModel.getValueAt(row, 2)));
                txtKeluhan.setText(str(tableModel.getValueAt(row, 3)));
                txtDiagnosa.setText(str(tableModel.getValueAt(row, 4)));
                txtResep.setText(str(tableModel.getValueAt(row, 5)));
                txtCatatan.setText(str(tableModel.getValueAt(row, 6)));
            }
        });

        btnSimpan.addActionListener(e -> simpanData());
        btnUpdate.addActionListener(e -> updateData());
        btnHapus.addActionListener(e -> hapusData());
        btnClear.addActionListener(e -> clearForm());
        btnRefresh.addActionListener(e -> loadData());
    }

    private void simpanData() {
        if (!validasiInput()) return;
        try {
            Pemeriksaan p = ambilForm();
            if (pemeriksaanDao.simpan(p)) {
                JOptionPane.showMessageDialog(this, "Pemeriksaan berhasil disimpan.");
                clearForm();
                loadData();
            }
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateData() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih baris pemeriksaan terlebih dahulu.");
            return;
        }
        if (!validasiInput()) return;
        try {
            Pemeriksaan p = ambilForm();
            p.setId(selectedId);
            if (pemeriksaanDao.update(p)) {
                JOptionPane.showMessageDialog(this, "Pemeriksaan berhasil diupdate.");
                clearForm();
                loadData();
            }
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusData() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih baris pemeriksaan terlebih dahulu.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus data pemeriksaan ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            if (pemeriksaanDao.hapus(selectedId, usernameDokter)) {
                JOptionPane.showMessageDialog(this, "Pemeriksaan berhasil dihapus.");
                clearForm();
                loadData();
            }
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadData() {
        tableModel.setRowCount(0);
        try {
            List<Pemeriksaan> list = pemeriksaanDao.findByDokter(usernameDokter);
            for (Pemeriksaan p : list) {
                tableModel.addRow(new Object[]{
                        p.getId(),
                        p.getKodePendaftaran(),
                        p.getNamaPasien(),
                        p.getKeluhan(),
                        p.getDiagnosa(),
                        p.getResepObat(),
                        p.getCatatanDokter(),
                        p.getTanggalPeriksa()
                });
            }
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validasiInput() {
        if (txtKode.getText().trim().isEmpty() || txtPasien.getText().trim().isEmpty()
                || txtKeluhan.getText().trim().isEmpty() || txtDiagnosa.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kode, Nama Pasien, Keluhan, dan Diagnosa wajib diisi.");
            return false;
        }
        return true;
    }

    private Pemeriksaan ambilForm() {
        Pemeriksaan p = new Pemeriksaan();
        p.setKodePendaftaran(txtKode.getText().trim());
        p.setNamaPasien(txtPasien.getText().trim());
        p.setUsernameDokter(usernameDokter);
        p.setKeluhan(txtKeluhan.getText().trim());
        p.setDiagnosa(txtDiagnosa.getText().trim());
        p.setResepObat(txtResep.getText().trim());
        p.setCatatanDokter(txtCatatan.getText().trim());
        return p;
    }

    private void clearForm() {
        selectedId = null;
        table.clearSelection();
        txtKode.setText("");
        txtPasien.setText("");
        txtKeluhan.setText("");
        txtDiagnosa.setText("");
        txtResep.setText("");
        txtCatatan.setText("");
    }

    private String str(Object val) {
        return val == null ? "" : val.toString();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PemeriksaanDokterView("dokter01").setVisible(true));
    }
}

package view;
import dao.*;
import java.awt.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Pemeriksaan;

public class PemeriksaanDokterView extends JFrame {
    private final String usernameDokter;
    private final PemeriksaanDao pemeriksaanDao = new PemeriksaanDaoJdbc();
    private final JComboBox<String> cmbPendaftaran = new JComboBox<>();
    private final JTextField txtKode = new JTextField(), txtPasien = new JTextField(), txtKeluhan = new JTextField();
    private final JTextField txtDiagnosa = new JTextField(), txtResep = new JTextField(), txtCatatan = new JTextField();
    private final JTextField txtCari = new JTextField(24);
    private final DefaultTableModel tableModel = new DefaultTableModel(new Object[]{"ID","Kode","Pasien","Keluhan","Diagnosa","Resep","Catatan","Waktu"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private Integer selectedId = null;
    private final JLabel lblAntrean = new JLabel("Antrean: 0");

    public PemeriksaanDokterView(String dokter) {
        this.usernameDokter = (dokter == null || dokter.isBlank()) ? "dokter01" : dokter;
        setTitle("Pemeriksaan Pasien - Dokter (" + this.usernameDokter + ")");
        setSize(980, 640); setLocationRelativeTo(null); setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initComponents(); muatOpsiPendaftaran(); loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(8, 8));
        JPanel lookup = new JPanel(new FlowLayout(FlowLayout.LEFT));
        lookup.setBorder(BorderFactory.createTitledBorder("Lookup Pendaftaran"));
        JButton btnMuat = new JButton("Muat Pendaftaran"), btnPakai = new JButton("Isi ke Form");
        cmbPendaftaran.setPrototypeDisplayValue("REG-0001 | Nama Pasien Contoh Panjang");
        lookup.add(new JLabel("Antrean:")); lookup.add(cmbPendaftaran); lookup.add(btnMuat); lookup.add(btnPakai);
        lookup.add(lblAntrean);

        JPanel form = new JPanel(new GridLayout(6, 2, 8, 6));
        form.setBorder(BorderFactory.createTitledBorder("Input Pemeriksaan"));
        String[] lbl = {"Kode Pendaftaran:","Nama Pasien:","Keluhan:","Diagnosa:","Resep Obat:","Catatan Dokter:"};
        JTextField[] fld = {txtKode, txtPasien, txtKeluhan, txtDiagnosa, txtResep, txtCatatan};
        for (int i = 0; i < lbl.length; i++) { form.add(new JLabel(lbl[i])); form.add(fld[i]); }

        JButton btnSimpan = new JButton("Simpan"), btnUpdate = new JButton("Update"), btnHapus = new JButton("Hapus");
        JButton btnClear = new JButton("Bersihkan"), btnRefresh = new JButton("Refresh"), btnExport = new JButton("Export Resep TXT");
        JButton btnResepView = new JButton("Buka Form Resep");
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        for (JButton b : new JButton[]{btnSimpan, btnUpdate, btnHapus, btnClear, btnRefresh, btnExport, btnResepView}) btns.add(b);

        JPanel stack = new JPanel(new BorderLayout(4, 4)); stack.add(lookup, BorderLayout.NORTH); stack.add(form, BorderLayout.CENTER);
        JPanel top = new JPanel(new BorderLayout()); top.add(stack, BorderLayout.CENTER); top.add(btns, BorderLayout.SOUTH);

        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT));
        search.setBorder(BorderFactory.createTitledBorder("Pencarian Riwayat"));
        JButton btnCari = new JButton("Cari"), btnReset = new JButton("Reset");
        search.add(new JLabel("Kode / Pasien / Diagnosa:")); search.add(txtCari); search.add(btnCari); search.add(btnReset);
        JPanel center = new JPanel(new BorderLayout(4, 4)); center.add(search, BorderLayout.NORTH); center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(top, BorderLayout.NORTH); add(center, BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int r = table.getSelectedRow();
                selectedId = Integer.parseInt(tableModel.getValueAt(r, 0).toString());
                for (int i = 0; i < fld.length; i++) fld[i].setText(str(tableModel.getValueAt(r, i + 1)));
            }
        });
        btnMuat.addActionListener(e -> muatOpsiPendaftaran());
        btnPakai.addActionListener(e -> terapkanPendaftaranTerpilih());
        btnSimpan.addActionListener(e -> simpanData());
        btnUpdate.addActionListener(e -> updateData());
        btnHapus.addActionListener(e -> hapusData());
        btnClear.addActionListener(e -> clearForm());
        btnRefresh.addActionListener(e -> loadData());
        btnCari.addActionListener(e -> cariData());
        btnReset.addActionListener(e -> { txtCari.setText(""); loadData(); });
        btnExport.addActionListener(e -> exportResepTxt());
        btnResepView.addActionListener(e -> bukaResepView());
    }

    private void muatOpsiPendaftaran() {
        cmbPendaftaran.removeAllItems();
        try {
            List<String> opsi = pemeriksaanDao.cariOpsiPendaftaran();
            for (String s : opsi) cmbPendaftaran.addItem(s);
            lblAntrean.setText("Antrean: " + opsi.size());
            if (!opsi.isEmpty()) terapkanPendaftaranTerpilih();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Lookup pendaftaran belum bisa dimuat: " + ex.getMessage(), "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void terapkanPendaftaranTerpilih() {
        Object sel = cmbPendaftaran.getSelectedItem();
        if (sel == null) return;
        String[] parts = sel.toString().split("\\s*\\|\\s*", 2);
        txtKode.setText(parts[0].trim());
        if (parts.length > 1) txtPasien.setText(parts[1].trim());
    }

    private void simpanData() {
        if (!validasiInput()) return;
        try { if (pemeriksaanDao.simpan(ambilForm())) { JOptionPane.showMessageDialog(this, "Pemeriksaan berhasil disimpan."); clearForm(); loadData(); } }
        catch (RuntimeException ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
    }

    private void updateData() {
        if (selectedId == null) { JOptionPane.showMessageDialog(this, "Pilih baris pemeriksaan terlebih dahulu."); return; }
        if (!validasiInput()) return;
        try { Pemeriksaan p = ambilForm(); p.setId(selectedId); if (pemeriksaanDao.update(p)) { JOptionPane.showMessageDialog(this, "Pemeriksaan berhasil diupdate."); clearForm(); loadData(); } }
        catch (RuntimeException ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
    }

    private void hapusData() {
        if (selectedId == null) { JOptionPane.showMessageDialog(this, "Pilih baris pemeriksaan terlebih dahulu."); return; }
        if (JOptionPane.showConfirmDialog(this, "Hapus data pemeriksaan ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try { if (pemeriksaanDao.hapus(selectedId, usernameDokter)) { JOptionPane.showMessageDialog(this, "Pemeriksaan berhasil dihapus."); clearForm(); loadData(); } }
        catch (RuntimeException ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
    }

    private void loadData() { renderRows(pemeriksaanDao.findByDokter(usernameDokter)); }

    private void cariData() {
        String kw = txtCari.getText().trim();
        if (kw.isEmpty()) { loadData(); return; }
        try { renderRows(pemeriksaanDao.cariByDokter(usernameDokter, kw)); }
        catch (RuntimeException ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
    }

    private void renderRows(List<Pemeriksaan> list) {
        tableModel.setRowCount(0);
        for (Pemeriksaan p : list) tableModel.addRow(new Object[]{p.getId(), p.getKodePendaftaran(), p.getNamaPasien(), p.getKeluhan(), p.getDiagnosa(), p.getResepObat(), p.getCatatanDokter(), p.getTanggalPeriksa()});
    }

    private void exportResepTxt() {
        if (selectedId == null) { JOptionPane.showMessageDialog(this, "Pilih baris pemeriksaan yang ingin di-export."); return; }
        String isi = "RINGKASAN PEMERIKSAAN & RESEP\nID: " + selectedId + "\nDokter: " + usernameDokter + "\nKode: " + txtKode.getText().trim()
                + "\nPasien: " + txtPasien.getText().trim() + "\nKeluhan: " + txtKeluhan.getText().trim() + "\nDiagnosa: " + txtDiagnosa.getText().trim()
                + "\nResep: " + txtResep.getText().trim() + "\nCatatan: " + txtCatatan.getText().trim() + "\n";
        try {
            Path dir = Paths.get("exports"); Files.createDirectories(dir);
            Path file = dir.resolve("resep_" + selectedId + "_" + txtKode.getText().trim().replaceAll("[^a-zA-Z0-9_-]", "_") + ".txt");
            Files.writeString(file, isi, StandardCharsets.UTF_8);
            JOptionPane.showMessageDialog(this, "Resep berhasil di-export ke:\n" + file.toAbsolutePath());
        } catch (IOException ex) { JOptionPane.showMessageDialog(this, "Gagal export resep: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
    }

    private boolean validasiInput() {
        if (txtKode.getText().trim().isEmpty() || txtPasien.getText().trim().isEmpty() || txtKeluhan.getText().trim().isEmpty() || txtDiagnosa.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kode, Nama Pasien, Keluhan, dan Diagnosa wajib diisi."); return false;
        }
        return true;
    }

    private Pemeriksaan ambilForm() {
        Pemeriksaan p = new Pemeriksaan();
        p.setKodePendaftaran(txtKode.getText().trim()); p.setNamaPasien(txtPasien.getText().trim()); p.setUsernameDokter(usernameDokter);
        p.setKeluhan(txtKeluhan.getText().trim()); p.setDiagnosa(txtDiagnosa.getText().trim()); p.setResepObat(txtResep.getText().trim()); p.setCatatanDokter(txtCatatan.getText().trim());
        return p;
    }

    private void clearForm() {
        selectedId = null; table.clearSelection();
        for (JTextField f : new JTextField[]{txtKode, txtPasien, txtKeluhan, txtDiagnosa, txtResep, txtCatatan}) f.setText("");
    }

    private String str(Object v) { return v == null ? "" : v.toString(); }
    private void bukaResepView() {
        try {
            new ResepView().setVisible(true);
        } catch (Throwable ex) {
            JOptionPane.showMessageDialog(this, "Form Resep belum bisa dibuka: " + ex.getMessage(), "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    public static void main(String[] args) { SwingUtilities.invokeLater(() -> new PemeriksaanDokterView("dokter01").setVisible(true)); }
}
package dao;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;
import model.DetailResep;
import model.Resep;
import util.DatabaseConnection;

public class ResepDao {

    // Pemeriksaan yang belum punya resep: id -> {label, keterangan}
    public Map<Integer, String[]> pemeriksaanTanpaResep() throws SQLException {
        String sql = "SELECT m.* FROM pemeriksaan m LEFT JOIN resep r ON r.id_pemeriksaan = m.id "
                + "WHERE r.id_resep IS NULL ORDER BY m.id";
        Map<Integer, String[]> hasil = new LinkedHashMap<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String resepDokter = rs.getString("resep_obat");
                hasil.put(rs.getInt("id"), new String[]{
                    rs.getString("kode_pendaftaran") + " - " + rs.getString("nama_pasien"),
                    "Diagnosa: " + rs.getString("diagnosa") + " | Resep dokter: "
                            + (resepDokter == null ? "-" : resepDokter)});
            }
        }
        return hasil;
    }

    // Simpan resep, detail, stok, dan tagihan dalam satu transaksi
    public void simpan(Resep resep) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                int idResep;
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO resep (id_pemeriksaan, biaya_pemeriksaan) VALUES (?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, resep.getIdPemeriksaan());
                    ps.setLong(2, resep.getBiayaPemeriksaan());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        idResep = rs.getInt(1);
                    }
                }
                for (DetailResep d : resep.getDetails()) {
                    int idObat = d.getObat().getIdObat();
                    if (update(c, "UPDATE obat SET stok = stok - ? WHERE id_obat = ? AND stok >= ?",
                            d.getJumlah(), idObat, d.getJumlah()) == 0) {
                        throw new SQLException("Stok tidak cukup: " + d.getObat().getNama());
                    }
                    update(c, "INSERT INTO detail_resep (id_resep, id_obat, jumlah, harga_satuan, aturan_pakai) VALUES (?, ?, ?, ?, ?)",
                            idResep, idObat, d.getJumlah(), d.getObat().getHarga(), d.getAturanPakai());
                }
                update(c, "INSERT INTO pembayaran (id_resep, biaya_obat, biaya_pemeriksaan, total) VALUES (?, ?, ?, ?)",
                        idResep, resep.getBiayaObat(), resep.getBiayaPemeriksaan(), resep.getTotal());
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public String rincian(int idResep) throws SQLException {
        StringBuilder teks = new StringBuilder();
        try (Connection c = DatabaseConnection.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement("SELECT m.diagnosa FROM resep r JOIN pemeriksaan m ON m.id = r.id_pemeriksaan WHERE r.id_resep = ?")) {
                ps.setInt(1, idResep);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        teks.append("Diagnosa: ").append(rs.getString(1)).append("\n\n");
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement("SELECT o.nama_obat, d.jumlah, d.harga_satuan, d.aturan_pakai "
                    + "FROM detail_resep d JOIN obat o ON o.id_obat = d.id_obat WHERE d.id_resep = ?")) {
                ps.setInt(1, idResep);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        teks.append(rs.getString(1)).append("  ").append(rs.getInt(2)).append(" x Rp")
                            .append(rs.getLong(3)).append("  (").append(rs.getString(4)).append(")\n");
                    }
                }
            }
        }
        return teks.toString();
    }

    // Hanya untuk resep yang belum lunas; stok dikembalikan
    public void batalkan(int idResep) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                if (update(c, "DELETE FROM pembayaran WHERE id_resep = ? AND status <> 'LUNAS'", idResep) == 0) {
                    throw new SQLException("Resep yang sudah lunas tidak bisa dibatalkan.");
                }
                update(c, "UPDATE obat o JOIN (SELECT id_obat, SUM(jumlah) AS jml FROM detail_resep "
                        + "WHERE id_resep = ? GROUP BY id_obat) d ON o.id_obat = d.id_obat SET o.stok = o.stok + d.jml", idResep);
                update(c, "DELETE FROM resep WHERE id_resep = ?", idResep);
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private int update(Connection c, String sql, Object... isi) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < isi.length; i++) {
                ps.setObject(i + 1, isi[i]);
            }
            return ps.executeUpdate();
        }
    }
}
package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Pembayaran;
import util.DatabaseConnection;

public class PembayaranDao {

    public List<Pembayaran> findAll() throws SQLException {
        String sql = "SELECT b.*, p.nama_pasien FROM pembayaran b "
                + "JOIN resep r ON r.id_resep = b.id_resep "
                + "JOIN pendaftaran d ON d.id_pendaftaran = r.id_pendaftaran "
                + "JOIN pasien p ON p.id_pasien = d.id_pasien ORDER BY b.id_pembayaran";
        List<Pembayaran> daftar = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new Pembayaran(rs.getInt("id_pembayaran"), rs.getInt("id_resep"),
                        rs.getString("nama_pasien"), rs.getLong("biaya_obat"),
                        rs.getLong("biaya_pemeriksaan"), rs.getLong("total"),
                        rs.getString("status"), rs.getString("metode")));
            }
        }
        return daftar;
    }

    public boolean bayar(int idPembayaran, String metode) throws SQLException {
        String sql = "UPDATE pembayaran SET status = 'LUNAS', metode = ?, tanggal_bayar = NOW() "
                + "WHERE id_pembayaran = ? AND status <> 'LUNAS'";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, metode);
            ps.setInt(2, idPembayaran);
            return ps.executeUpdate() > 0;
        }
    }
}

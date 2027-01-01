package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Obat;
import util.DatabaseConnection;

public class ObatDao {

    public List<Obat> findAll() throws SQLException {
        List<Obat> daftar = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM obat ORDER BY nama_obat");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new Obat(rs.getInt("id_obat"), rs.getString("nama_obat"),
                        rs.getLong("harga"), rs.getInt("stok")));
            }
        }
        return daftar;
    }

    // id 0 berarti obat baru
    public void save(Obat o) throws SQLException {
        String sql = o.getIdObat() == 0
                ? "INSERT INTO obat (nama_obat, harga, stok) VALUES (?, ?, ?)"
                : "UPDATE obat SET nama_obat = ?, harga = ?, stok = ? WHERE id_obat = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, o.getNama());
            ps.setLong(2, o.getHarga());
            ps.setInt(3, o.getStok());
            if (o.getIdObat() != 0) {
                ps.setInt(4, o.getIdObat());
            }
            ps.executeUpdate();
        }
    }

        public void delete(int idObat) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
            PreparedStatement ps = c.prepareStatement("DELETE FROM obat WHERE id_obat = ?")) {
            ps.setInt(1, idObat);
            ps.executeUpdate();
        }
    }
}

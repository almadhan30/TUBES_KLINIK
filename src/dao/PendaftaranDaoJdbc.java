package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import model.Pendaftaran;
import util.DatabaseConnection;

/** Implementasi PendaftaranDao memakai JDBC ke tabel pendaftaran. */
public class PendaftaranDaoJdbc implements PendaftaranDao {

    @Override
    public List<Pendaftaran> findAll() throws SQLException {
        String sql = "SELECT * FROM pendaftaran ORDER BY id_pendaftaran";
        List<Pendaftaran> daftar = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Pendaftaran p = new Pendaftaran();
                p.setIdPendaftaran(rs.getInt("id_pendaftaran"));
                p.setIdPasien(rs.getInt("id_pasien"));
                p.setIdUser(rs.getInt("id_user"));
                p.setTanggalPendaftaran(rs.getTimestamp("tanggal_pendaftaran"));
                p.setKeluhanAwal(rs.getString("keluhan_awal"));
                p.setStatus(rs.getString("status"));
                daftar.add(p);
            }
        }
        return daftar;
    }

    @Override
    public boolean insert(Pendaftaran data) throws SQLException {
        String sql = "INSERT INTO pendaftaran (id_pasien, id_user, tanggal_pendaftaran, keluhan_awal, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            isiParameter(ps, data);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean update(Pendaftaran data) throws SQLException {
        String sql = "UPDATE pendaftaran SET id_pasien = ?, id_user = ?, tanggal_pendaftaran = ?, keluhan_awal = ?, status = ? WHERE id_pendaftaran = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            isiParameter(ps, data);
            ps.setInt(6, data.getIdPendaftaran());
            return ps.executeUpdate() > 0;
        }
    }

    private void isiParameter(PreparedStatement ps, Pendaftaran data) throws SQLException {
        ps.setInt(1, data.getIdPasien());
        ps.setInt(2, data.getIdUser());
        ps.setTimestamp(3, new Timestamp(data.getTanggalPendaftaran().getTime()));
        ps.setString(4, data.getKeluhanAwal());
        ps.setString(5, data.getStatus());
    }
}
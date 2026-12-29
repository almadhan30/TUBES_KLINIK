package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Pasien;
import util.DatabaseConnection;

/** Implementasi PasienDao memakai JDBC dan PreparedStatement ke tabel pasien. */
public class PasienDaoImpl implements PasienDao {

    @Override
    public List<Pasien> findAll() throws SQLException {
        // keyword kosong = semua data cocok
        return search("");
    }

    @Override
    public Pasien findByNik(String nik) throws SQLException {
        String sql = "SELECT * FROM pasien WHERE nik = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nik);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    @Override
    public boolean insert(Pasien pasien) throws SQLException {
        String sql = "INSERT INTO pasien (nik, nama_pasien, tanggal_lahir, jenis_kelamin, alamat, no_telepon) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            isiParameter(ps, pasien);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean update(Pasien pasien) throws SQLException {
        String sql = "UPDATE pasien SET nik = ?, nama_pasien = ?, tanggal_lahir = ?, jenis_kelamin = ?, alamat = ?, no_telepon = ? WHERE id_pasien = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            isiParameter(ps, pasien);
            ps.setInt(7, pasien.getIdPasien());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int idPasien) throws SQLException {
        String sql = "DELETE FROM pasien WHERE id_pasien = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPasien);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<Pasien> search(String keyword) throws SQLException {
        String sql = "SELECT * FROM pasien WHERE nik LIKE ? OR nama_pasien LIKE ? ORDER BY id_pasien";
        List<Pasien> daftar = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(mapRow(rs));
                }
            }
        }
        return daftar;
    }

    // Mengisi tanda tanya (?) dengan data dari objek Pasien
    private void isiParameter(PreparedStatement ps, Pasien pasien) throws SQLException {
        ps.setString(1, pasien.getNik());
        ps.setString(2, pasien.getNama());
        ps.setDate(3, pasien.getTanggalLahir());
        ps.setString(4, pasien.getJenisKelamin());
        ps.setString(5, pasien.getAlamat());
        ps.setString(6, pasien.getNoTelepon());
    }

    // Mengubah satu baris tabel menjadi objek Pasien
    private Pasien mapRow(ResultSet rs) throws SQLException {
        Pasien pasien = new Pasien();
        pasien.setIdPasien(rs.getInt("id_pasien"));
        pasien.setNik(rs.getString("nik"));
        pasien.setNama(rs.getString("nama_pasien"));
        pasien.setTanggalLahir(rs.getDate("tanggal_lahir"));
        pasien.setJenisKelamin(rs.getString("jenis_kelamin"));
        pasien.setAlamat(rs.getString("alamat"));
        pasien.setNoTelepon(rs.getString("no_telepon"));
        return pasien;
    }
}
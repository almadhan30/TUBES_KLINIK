package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import model.Pemeriksaan;
import util.DatabaseConnection;

public class PemeriksaanDaoJdbc implements PemeriksaanDao {

    @Override
    public boolean simpan(Pemeriksaan p) {
        String sql = "INSERT INTO pemeriksaan "
                + "(kode_pendaftaran, nama_pasien, username_dokter, keluhan, diagnosa, resep_obat, catatan_dokter) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getKodePendaftaran());
            ps.setString(2, p.getNamaPasien());
            ps.setString(3, p.getUsernameDokter());
            ps.setString(4, p.getKeluhan());
            ps.setString(5, p.getDiagnosa());
            ps.setString(6, p.getResepObat());
            ps.setString(7, p.getCatatanDokter());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan pemeriksaan: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(Pemeriksaan p) {
        String sql = "UPDATE pemeriksaan SET "
                + "kode_pendaftaran = ?, nama_pasien = ?, keluhan = ?, diagnosa = ?, resep_obat = ?, catatan_dokter = ? "
                + "WHERE id = ? AND username_dokter = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getKodePendaftaran());
            ps.setString(2, p.getNamaPasien());
            ps.setString(3, p.getKeluhan());
            ps.setString(4, p.getDiagnosa());
            ps.setString(5, p.getResepObat());
            ps.setString(6, p.getCatatanDokter());
            ps.setInt(7, p.getId());
            ps.setString(8, p.getUsernameDokter());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengupdate pemeriksaan: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean hapus(int id, String usernameDokter) {
        String sql = "DELETE FROM pemeriksaan WHERE id = ? AND username_dokter = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.setString(2, usernameDokter);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus pemeriksaan: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Pemeriksaan> findByDokter(String usernameDokter) {
        String sql = "SELECT id, kode_pendaftaran, nama_pasien, username_dokter, keluhan, diagnosa, "
                + "resep_obat, catatan_dokter, tanggal_periksa "
                + "FROM pemeriksaan WHERE username_dokter = ? ORDER BY tanggal_periksa DESC, id DESC";

        List<Pemeriksaan> hasil = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, usernameDokter);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pemeriksaan p = new Pemeriksaan();
                    p.setId(rs.getInt("id"));
                    p.setKodePendaftaran(rs.getString("kode_pendaftaran"));
                    p.setNamaPasien(rs.getString("nama_pasien"));
                    p.setUsernameDokter(rs.getString("username_dokter"));
                    p.setKeluhan(rs.getString("keluhan"));
                    p.setDiagnosa(rs.getString("diagnosa"));
                    p.setResepObat(rs.getString("resep_obat"));
                    p.setCatatanDokter(rs.getString("catatan_dokter"));
                    Timestamp ts = rs.getTimestamp("tanggal_periksa");
                    if (ts != null) {
                        p.setTanggalPeriksa(ts.toLocalDateTime());
                    }
                    hasil.add(p);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat data pemeriksaan: " + e.getMessage(), e);
        }
        return hasil;
    }
}

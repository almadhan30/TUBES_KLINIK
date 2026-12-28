package dao;
import java.sql.*;
import java.util.*;
import model.Pemeriksaan;
import util.DatabaseConnection;

public class PemeriksaanDaoJdbc implements PemeriksaanDao {
    @Override public boolean simpan(Pemeriksaan p) {
        String sql = "INSERT INTO pemeriksaan (kode_pendaftaran, nama_pasien, username_dokter, keluhan, diagnosa, resep_obat, catatan_dokter) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getKodePendaftaran()); ps.setString(2, p.getNamaPasien()); ps.setString(3, p.getUsernameDokter());
            ps.setString(4, p.getKeluhan()); ps.setString(5, p.getDiagnosa()); ps.setString(6, p.getResepObat()); ps.setString(7, p.getCatatanDokter());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException("Gagal menyimpan pemeriksaan: " + e.getMessage(), e); }
    }
    @Override public boolean update(Pemeriksaan p) {
        String sql = "UPDATE pemeriksaan SET kode_pendaftaran=?, nama_pasien=?, keluhan=?, diagnosa=?, resep_obat=?, catatan_dokter=? WHERE id=? AND username_dokter=?";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getKodePendaftaran()); ps.setString(2, p.getNamaPasien()); ps.setString(3, p.getKeluhan());
            ps.setString(4, p.getDiagnosa()); ps.setString(5, p.getResepObat()); ps.setString(6, p.getCatatanDokter());
            ps.setInt(7, p.getId()); ps.setString(8, p.getUsernameDokter());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException("Gagal mengupdate pemeriksaan: " + e.getMessage(), e); }
    }
    @Override public boolean hapus(int id, String usernameDokter) {
        String sql = "DELETE FROM pemeriksaan WHERE id=? AND username_dokter=?";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id); ps.setString(2, usernameDokter);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException("Gagal menghapus pemeriksaan: " + e.getMessage(), e); }
    }
    @Override public List<Pemeriksaan> findByDokter(String dokter) {
        return queryList("SELECT id, kode_pendaftaran, nama_pasien, username_dokter, keluhan, diagnosa, resep_obat, catatan_dokter, tanggal_periksa FROM pemeriksaan WHERE username_dokter=? ORDER BY tanggal_periksa DESC, id DESC", dokter);
    }
    @Override public List<Pemeriksaan> cariByDokter(String dokter, String kw) {
        String pat = "%" + kw.trim() + "%";
        return queryList("SELECT id, kode_pendaftaran, nama_pasien, username_dokter, keluhan, diagnosa, resep_obat, catatan_dokter, tanggal_periksa FROM pemeriksaan WHERE username_dokter=? AND (kode_pendaftaran LIKE ? OR nama_pasien LIKE ? OR diagnosa LIKE ?) ORDER BY tanggal_periksa DESC, id DESC", dokter, pat, pat, pat);
    }
    private List<Pemeriksaan> queryList(String sql, String... params) {
        List<Pemeriksaan> out = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setString(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) out.add(mapRow(rs)); }
        } catch (SQLException e) { throw new RuntimeException("Gagal memuat pemeriksaan: " + e.getMessage(), e); }
        return out;
    }
    @Override public List<String> cariOpsiPendaftaran() {
        String sql = "SELECT p.id_pendaftaran, ps.nama_pasien FROM pendaftaran p LEFT JOIN pasien ps ON p.id_pasien = ps.id_pasien ORDER BY p.id_pendaftaran DESC LIMIT 50";
        List<String> out = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id_pendaftaran");
                String nama = rs.getString("nama_pasien");
                out.add("REG-" + id + " | " + ((nama == null || nama.isBlank()) ? "Pasien #" + id : nama.trim()));
            }
        } catch (SQLException e) { throw new RuntimeException("Gagal memuat daftar pendaftaran: " + e.getMessage(), e); }
        return out;
    }
    private Pemeriksaan mapRow(ResultSet rs) throws SQLException {
        Pemeriksaan p = new Pemeriksaan();
        p.setId(rs.getInt("id")); p.setKodePendaftaran(rs.getString("kode_pendaftaran")); p.setNamaPasien(rs.getString("nama_pasien"));
        p.setUsernameDokter(rs.getString("username_dokter")); p.setKeluhan(rs.getString("keluhan")); p.setDiagnosa(rs.getString("diagnosa"));
        p.setResepObat(rs.getString("resep_obat")); p.setCatatanDokter(rs.getString("catatan_dokter"));
        Timestamp ts = rs.getTimestamp("tanggal_periksa");
        if (ts != null) p.setTanggalPeriksa(ts.toLocalDateTime());
        return p;
    }
}
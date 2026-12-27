package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import util.DatabaseConnection;

public class ReportDaoJdbc implements ReportDao {

    @Override
    public List<Map<String, Object>> getLaporanPendaftaran(
            java.sql.Date tanggalAwal,
            java.sql.Date tanggalAkhir) throws SQLException {

        String sql = """
                SELECT
                    p.id_pendaftaran,
                    ps.nama_pasien,
                    ps.nik,
                    u.nama_lengkap AS nama_petugas,
                    p.tanggal_pendaftaran,
                    p.keluhan_awal,
                    p.status
                FROM pendaftaran p
                JOIN pasien ps ON p.id_pasien = ps.id_pasien
                JOIN users u ON p.id_user = u.id
                WHERE p.tanggal_pendaftaran >= ?
                  AND p.tanggal_pendaftaran < DATE_ADD(?, INTERVAL 1 DAY)
                ORDER BY p.tanggal_pendaftaran ASC
                """;

        List<Map<String, Object>> daftar = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, tanggalAwal);
            ps.setDate(2, tanggalAkhir);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> data = new LinkedHashMap<>();

                    data.put("id_pendaftaran", rs.getInt("id_pendaftaran"));
                    data.put("nama_pasien", rs.getString("nama_pasien"));
                    data.put("nik", rs.getString("nik"));
                    data.put("nama_petugas", rs.getString("nama_petugas"));
                    data.put("tanggal_pendaftaran",
                            rs.getTimestamp("tanggal_pendaftaran"));
                    data.put("keluhan_awal", rs.getString("keluhan_awal"));
                    data.put("status", rs.getString("status"));

                    daftar.add(data);
                }
            }
        }

        return daftar;
    }
}
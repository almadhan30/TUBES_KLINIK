package dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public interface ReportDao {
    List<Map<String, Object>> getLaporanPendaftaran(
            java.sql.Date tanggalAwal,
            java.sql.Date tanggalAkhir) throws SQLException;
}
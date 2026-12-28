package dao;

import java.util.List;
import model.Pemeriksaan;

public interface PemeriksaanDao {
    boolean simpan(Pemeriksaan pemeriksaan);
    boolean update(Pemeriksaan pemeriksaan);
    boolean hapus(int id, String usernameDokter);
    List<Pemeriksaan> findByDokter(String usernameDokter);
}

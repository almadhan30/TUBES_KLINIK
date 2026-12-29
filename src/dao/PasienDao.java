
package dao;

import java.sql.SQLException;
import java.util.List;
import model.Pasien;

/** Kontrak operasi data pasien: tampil, cari, tambah, ubah, hapus. */
public interface PasienDao {

    List<Pasien> findAll() throws SQLException;

    Pasien findByNik(String nik) throws SQLException;

    boolean insert(Pasien pasien) throws SQLException;

    boolean update(Pasien pasien) throws SQLException;

    boolean delete(int idPasien) throws SQLException;

    List<Pasien> search(String keyword) throws SQLException;
}

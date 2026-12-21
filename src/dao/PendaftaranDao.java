package dao;

import java.sql.SQLException;
import java.util.List;
import model.Pendaftaran;

public interface PendaftaranDao {
    List<Pendaftaran> findAll() throws SQLException;

    boolean insert(Pendaftaran data) throws SQLException;

    boolean update(Pendaftaran data) throws SQLException;
}
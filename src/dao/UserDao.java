package dao;

import java.sql.SQLException;
import java.util.List;
import model.User;

public interface UserDao {
    User authenticate(String username, String plainPassword) throws SQLException;

    User findByUsername(String username) throws SQLException;

    List<User> findAll() throws SQLException;

    boolean insert(User user, String plainPassword) throws SQLException;

    boolean update(User user) throws SQLException;

    boolean updatePassword(int userId, String newPlainPassword) throws SQLException;
}

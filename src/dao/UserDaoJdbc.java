package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.User;
import util.DatabaseConnection;
import util.PasswordUtil;

public class UserDaoJdbc implements UserDao {

    @Override
    public User authenticate(String username, String plainPassword) throws SQLException {
    User user = findByUsername(username);
    if (user == null) {
        return null;
    }

    if (!user.isActive()) {
        return null;
    }

    boolean valid = PasswordUtil.verifyPassword(plainPassword, user.getPasswordHash());
    return valid ? user : null;
    }

    @Override
    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT id, username, password_hash, nama_lengkap, role, aktif FROM users WHERE username = ? LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<User> findAll() throws SQLException {
        String sql = "SELECT id, username, password_hash, nama_lengkap, role, aktif FROM users ORDER BY id ASC";
        List<User> users = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                users.add(mapRow(rs));
            }
        }
        return users;
    }

    @Override
    public boolean insert(User user, String plainPassword) throws SQLException {
        String sql = "INSERT INTO users (username, password_hash, nama_lengkap, role, aktif) VALUES (?, ?, ?, ?, ?)";
        String hashedPassword = PasswordUtil.hashPassword(plainPassword);
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, hashedPassword);
            ps.setString(3, user.getNamaLengkap());
            ps.setString(4, user.getRole());
            ps.setBoolean(5, user.isActive());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean update(User user) throws SQLException {
        String sql = "UPDATE users SET username = ?, nama_lengkap = ?, role = ?, aktif = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getNamaLengkap());
            ps.setString(3, user.getRole());
            ps.setBoolean(4, user.isActive());
            ps.setInt(5, user.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean updatePassword(int userId, String newPlainPassword) throws SQLException {
        String sql = "UPDATE users SET password_hash = ? WHERE id = ?";
        String hashedPassword = PasswordUtil.hashPassword(newPlainPassword);
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hashedPassword);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setNamaLengkap(rs.getString("nama_lengkap"));
        user.setRole(rs.getString("role"));
        user.setActive(rs.getBoolean("aktif"));
        return user;
    }
}

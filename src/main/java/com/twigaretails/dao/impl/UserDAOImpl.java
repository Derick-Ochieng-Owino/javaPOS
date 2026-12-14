package com.twigaretails.dao.impl;

import com.twigaretails.config.DatabaseConnection;
import com.twigaretails.dao.UserDAO;
import com.twigaretails.model.User;

import java.sql.*;
import java.util.Optional;

public class UserDAOImpl implements UserDAO {

    @Override
    public Optional<User> findByUsername(String username)
            throws SQLException {

        String sql = """
                SELECT user_id, full_name, username,
                       password_hash, role, active, created_at
                FROM users
                WHERE username = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {

                    User user = new User();

                    user.setUserId(rs.getLong("user_id"));
                    user.setFullName(rs.getString("full_name"));
                    user.setUsername(rs.getString("username"));
                    user.setPasswordHash(rs.getString("password_hash"));
                    user.setRole(rs.getString("role"));
                    user.setActive(rs.getBoolean("active"));

                    Timestamp timestamp = rs.getTimestamp("created_at");

                    if (timestamp != null) {
                        user.setCreatedAt(timestamp.toLocalDateTime());
                    }

                    return Optional.of(user);
                }
            }
        }

        return Optional.empty();
    }

    @Override
    public User createUser(User user) throws SQLException {

        String sql = """
                INSERT INTO users
                (full_name, username, password_hash, role, active)
                VALUES (?, ?, ?, ?, ?)
                RETURNING user_id, created_at
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, user.getFullName());
            statement.setString(2, user.getUsername());
            statement.setString(3, user.getPasswordHash());
            statement.setString(4, user.getRole());
            statement.setBoolean(5, user.isActive());

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {

                    user.setUserId(rs.getLong("user_id"));

                    Timestamp timestamp = rs.getTimestamp("created_at");

                    if (timestamp != null) {
                        user.setCreatedAt(timestamp.toLocalDateTime());
                    }

                    return user;
                }
            }
        }

        throw new SQLException("Unable to create user.");
    }
}
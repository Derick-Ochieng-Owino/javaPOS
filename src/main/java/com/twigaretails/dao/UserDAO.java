package com.twigaretails.dao;

import com.twigaretails.model.User;
import java.sql.SQLException;
import java.util.Optional;

public interface UserDAO {

    Optional<User> findByUsername(String username) throws SQLException;

    User createUser(User user) throws SQLException;
}
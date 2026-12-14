package com.twigaretails.service;

import com.twigaretails.dao.UserDAO;
import com.twigaretails.dao.impl.UserDAOImpl;
import com.twigaretails.model.User;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.Base64;
import java.util.Optional;

public class UserService {

    private final UserDAO userDAO;

    private static final int ITERATIONS = 210000;
    private static final int KEY_LENGTH = 256;

    private static final SecureRandom RANDOM = new SecureRandom();

    public UserService() {
        this.userDAO = new UserDAOImpl();
    }

    // Register a new user
    public User registerUser(
            String fullName,
            String username,
            String password,
            String role) throws SQLException {

        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name is required.");
        }

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is required.");
        }

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters."
            );
        }

        if (role == null ||
                !(role.equalsIgnoreCase("admin")
                        || role.equalsIgnoreCase("cashier"))) {

            throw new IllegalArgumentException(
                    "Role must be admin or cashier."
            );
        }

        String cleanUsername = username.trim();

        if (userDAO.findByUsername(cleanUsername).isPresent()) {
            throw new IllegalArgumentException(
                    "Username already exists."
            );
        }

        User user = new User();

        user.setFullName(fullName.trim());
        user.setUsername(cleanUsername);
        user.setPasswordHash(hashPassword(password));
        user.setRole(role.toLowerCase());
        user.setActive(true);

        try {
            return userDAO.createUser(user);
        } catch (SQLException e) {

            // PostgreSQL unique constraint violation
            if ("23505".equals(e.getSQLState())) {
                throw new IllegalArgumentException(
                        "Username already exists."
                );
            }

            throw e;
        }
    }

    // Authenticate an existing user
    public User login(String username, String password)
            throws SQLException {

        if (username == null || username.isBlank()
                || password == null || password.isEmpty()) {

            throw new IllegalArgumentException(
                    "Username and password are required."
            );
        }

        Optional<User> result =
                userDAO.findByUsername(username.trim());

        if (result.isEmpty()) {
            throw new IllegalArgumentException(
                    "Invalid username or password."
            );
        }

        User user = result.get();

        if (!user.isActive()) {
            throw new IllegalArgumentException(
                    "This account has been deactivated."
            );
        }

        if (!verifyPassword(password, user.getPasswordHash())) {
            throw new IllegalArgumentException(
                    "Invalid username or password."
            );
        }

        // Do not expose the stored password hash to the UI.
        user.setPasswordHash(null);

        return user;
    }

    // Generate a salted PBKDF2 password hash
    private String hashPassword(String password) {

        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);

        byte[] hash = deriveHash(password.toCharArray(), salt);

        return "pbkdf2$" + ITERATIONS + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    // Verify a login password against the stored hash
    private boolean verifyPassword(
            String password,
            String storedHash) {

        try {
            String[] parts = storedHash.split("\\$");

            if (parts.length != 4 || !parts[0].equals("pbkdf2")) {
                return false;
            }

            int iterations = Integer.parseInt(parts[1]);

            if (iterations < 100000 || iterations > 1000000) {
                return false;
            }

            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[3]);

            byte[] actualHash = deriveHash(
                    password.toCharArray(),
                    salt,
                    iterations
            );

            return MessageDigest.isEqual(expectedHash, actualHash);

        } catch (Exception e) {
            return false;
        }
    }

    private byte[] deriveHash(char[] password, byte[] salt) {
        return deriveHash(password, salt, ITERATIONS);
    }

    private byte[] deriveHash(
            char[] password,
            byte[] salt,
            int iterations) {

        PBEKeySpec spec = new PBEKeySpec(
                password,
                salt,
                iterations,
                KEY_LENGTH
        );

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            return factory.generateSecret(spec).getEncoded();

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Unable to hash password.", e
            );

        } finally {
            spec.clearPassword();
            java.util.Arrays.fill(password, '\0');
        }
    }
}
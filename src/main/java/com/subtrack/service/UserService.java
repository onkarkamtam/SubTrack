package com.subtrack.service;

import com.subtrack.model.User;
import com.subtrack.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.regex.Pattern;

@Service
@Transactional
public class UserService {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final UserRepository users;
    private final PasswordEncoder encoder;

    public UserService(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    public User register(String fullName, String email, String rawPassword) {
        String name = fullName == null ? "" : fullName.trim();
        String mail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);

        if (name.isEmpty()) throw new IllegalArgumentException("Full name is required.");
        if (name.length() > 100) throw new IllegalArgumentException("Full name is too long.");
        if (!EMAIL.matcher(mail).matches() || mail.length() > 150) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        if (rawPassword == null || rawPassword.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters.");
        }
        if (rawPassword.length() > 72) { // BCrypt limit
            throw new IllegalArgumentException("Password must be at most 72 characters.");
        }
        if (rawPassword.chars().noneMatch(Character::isLetter) || rawPassword.chars().noneMatch(Character::isDigit)) {
            throw new IllegalArgumentException("Password must contain at least one letter and one number.");
        }
        if (users.existsByEmailIgnoreCase(mail)) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }

        User user = new User();
        user.setFullName(name);
        user.setEmail(mail);
        user.setPasswordHash(encoder.encode(rawPassword));
        try {
            return users.saveAndFlush(user);
        } catch (DataIntegrityViolationException race) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }
    }
}

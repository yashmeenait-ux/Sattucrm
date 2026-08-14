package service;
import org.springframework.stereotype.Service;
import dto.LoginRequest;
import dto.RegisterRequest;
import model.User;
import repository.UserRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
    }

    // =====================================================
    // REGISTER
    // =====================================================

    @Transactional
    public User register(RegisterRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Registration data is required."
            );
        }

        String name =
                request.getName()
                        .trim();

        String email =
                request.getEmail()
                        .trim()
                        .toLowerCase();

        String password =
                request.getPassword();

        // =================================================
        // DUPLICATE EMAIL
        // =================================================

        if (userRepository.existsByEmail(email)) {

            throw new DuplicateEmailException(
                    "An account with this email already exists."
            );
        }

        // =================================================
        // CREATE USER
        // =================================================

        User user =
                new User();

        user.setName(name);

        user.setEmail(email);

        /*
         * Password is ALWAYS encoded.
         */
        user.setPassword(
                passwordEncoder.encode(password)
        );

        /*
         * IMPORTANT:
         *
         * Registration can never choose its own role.
         */
        user.setRole("CUSTOMER");

        try {

            return userRepository.save(user);

        } catch (DataIntegrityViolationException e) {

            /*
             * Handles a race condition where another request
             * registers the same email between existsByEmail()
             * and save().
             */
            throw new DuplicateEmailException(
                    "An account with this email already exists.",
                    e
            );
        }
    }

    // =====================================================
    // LOGIN
    // =====================================================

    public Authentication authenticate(
            LoginRequest request) {

        if (request == null) {

            throw new IllegalArgumentException(
                    "Email and password are required."
            );
        }

        String email =
                request.getEmail()
                        .trim()
                        .toLowerCase();

        String password =
                request.getPassword();

        /*
         * AuthenticationManager + Spring Security
         * remains responsible for password verification.
         *
         * We do NOT manually compare passwords here.
         */
        return authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email,
                        password
                )
        );
    }

    // =====================================================
    // FIND USER BY EMAIL
    // =====================================================

    @Transactional(readOnly = true)
    public User findByEmail(String email) {

        if (email == null
                || email.isBlank()) {

            return null;
        }

        return userRepository
                .findByEmail(
                        email.trim().toLowerCase()
                )
                .orElse(null);
    }

    // =====================================================
    // GET AUTHENTICATED EMAIL
    // =====================================================

    public String getAuthenticatedEmail(
            Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()) {

            return null;
        }

        Object principal =
                authentication.getPrincipal();

        // =================================================
        // GOOGLE / OAUTH2
        // =================================================

        if (principal instanceof OAuth2User oauth2User) {

            String email =
                    oauth2User.getAttribute("email");

            if (email != null
                    && !email.isBlank()) {

                return email
                        .trim()
                        .toLowerCase();
            }

            return null;
        }

        // =================================================
        // NORMAL LOGIN
        // =================================================

        String email =
                authentication.getName();

        if (email == null
                || email.isBlank()) {

            return null;
        }

        return email
                .trim()
                .toLowerCase();
    }

    // =====================================================
    // GET CURRENT USER
    // =====================================================

    @Transactional(readOnly = true)
    public User getCurrentUser(
            Authentication authentication) {

        String email =
                getAuthenticatedEmail(
                        authentication
                );

        if (email == null
                || email.isBlank()) {

            return null;
        }

        return findByEmail(email);
    }

    // =====================================================
    // DUPLICATE EMAIL EXCEPTION
    // =====================================================

    public static class DuplicateEmailException
            extends RuntimeException {

        public DuplicateEmailException(
                String message) {

            super(message);
        }

        public DuplicateEmailException(
                String message,
                Throwable cause) {

            super(message, cause);
        }
    }
}
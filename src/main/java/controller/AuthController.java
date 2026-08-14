package controller;

import dto.LoginRequest;
import dto.RegisterRequest;
import model.User;
import service.AuthService;
import service.AuthService.DuplicateEmailException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.security.oauth2.core.user.OAuth2User;

import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    private final SecurityContextRepository
            securityContextRepository =
            new HttpSessionSecurityContextRepository();

    public AuthController(
            AuthService authService) {

        this.authService =
                authService;
    }

    // =====================================================
    // REGISTER
    // =====================================================

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @Valid
            @RequestBody(required = false)
            RegisterRequest request) {

        if (request == null) {

            throw new IllegalArgumentException(
                    "Registration data is required."
            );
        }

        User savedUser =
                authService.register(request);

        Map<String, Object> response =
                new HashMap<>();

        response.put(
                "message",
                "Registration successful."
        );

        response.put(
                "id",
                savedUser.getId()
        );

        response.put(
                "name",
                savedUser.getName()
        );

        response.put(
                "email",
                savedUser.getEmail()
        );

        response.put(
                "role",
                savedUser.getRole()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // =====================================================
    // NORMAL LOGIN
    // =====================================================

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid
            @RequestBody(required = false)
            LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {

        if (request == null) {

            throw new IllegalArgumentException(
                    "Email and password are required."
            );
        }

        try {

            /*
             * Authentication business logic is now in
             * AuthService.
             */
            Authentication authentication =
                    authService.authenticate(
                            request
                    );

            if (authentication == null
                    || !authentication.isAuthenticated()) {

                SecurityContextHolder.clearContext();

                return ResponseEntity
                        .status(
                                HttpStatus.UNAUTHORIZED
                        )
                        .body(
                                "Invalid email or password."
                        );
            }

            // =================================================
            // SESSION FIXATION PROTECTION
            // =================================================

            if (httpRequest.getSession(false) != null) {

                httpRequest.changeSessionId();
            }

            // =================================================
            // SAVE SECURITY CONTEXT
            // =================================================

            SecurityContext context =
                    SecurityContextHolder
                            .createEmptyContext();

            context.setAuthentication(
                    authentication
            );

            SecurityContextHolder.setContext(
                    context
            );

            securityContextRepository.saveContext(
                    context,
                    httpRequest,
                    httpResponse
            );

            // =================================================
            // GET USER
            // =================================================

            User user =
                    authService.findByEmail(
                            authentication.getName()
                    );

            if (user == null) {

                SecurityContextHolder.clearContext();

                if (
                        httpRequest
                                .getSession(false)
                                != null
                ) {

                    httpRequest
                            .getSession(false)
                            .invalidate();
                }

                return ResponseEntity
                        .status(
                                HttpStatus.UNAUTHORIZED
                        )
                        .body(
                                "Invalid email or password."
                        );
            }

            // =================================================
            // SAFE RESPONSE
            // =================================================

            Map<String, Object> response =
                    new HashMap<>();

            response.put(
                    "message",
                    "Login successful."
            );

            response.put(
                    "id",
                    user.getId()
            );

            response.put(
                    "name",
                    user.getName()
            );

            response.put(
                    "email",
                    user.getEmail()
            );

            response.put(
                    "role",
                    user.getRole()
            );

            return ResponseEntity.ok(
                    response
            );

        } catch (BadCredentialsException e) {

            /*
             * Keep generic authentication response.
             *
             * Never reveal whether the email exists.
             */
            SecurityContextHolder.clearContext();

            return ResponseEntity
                    .status(
                            HttpStatus.UNAUTHORIZED
                    )
                    .body(
                            "Invalid email or password."
                    );
        }
    }

    // =====================================================
    // GOOGLE LOGIN START
    // =====================================================

    @GetMapping("/google")
    public void startGoogleLogin(
            @RequestParam(
                    name = "redirect",
                    defaultValue = "index.html"
            )
            String redirect,
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        /*
         * NEVER accept arbitrary redirect URLs.
         */

        String safeRedirect;

        if ("checkout.html".equals(redirect)) {

            safeRedirect =
                    "checkout.html";

        } else {

            safeRedirect =
                    "index.html";
        }

        request.getSession(true)
                .setAttribute(
                        "GOOGLE_LOGIN_REDIRECT",
                        safeRedirect
                );

        response.sendRedirect(
                "/oauth2/authorization/google"
        );
    }

    // =====================================================
    // CURRENT LOGGED-IN USER
    // =====================================================

    @GetMapping("/me")
    public ResponseEntity<?> currentUser(
            Authentication authentication) {

        // -------------------------------------------------
        // NO AUTHENTICATION
        // -------------------------------------------------

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication
                        .getPrincipal()
                        .equals("anonymousUser")) {

            return ResponseEntity
                    .status(
                            HttpStatus.UNAUTHORIZED
                    )
                    .body(
                            "Not logged in."
                    );
        }

        // -------------------------------------------------
        // FIND USER FROM AUTHENTICATION
        // -------------------------------------------------

        User user =
                authService.getCurrentUser(
                        authentication
                );

        if (user == null) {

            return ResponseEntity
                    .status(
                            HttpStatus.UNAUTHORIZED
                    )
                    .body(
                            "Session is no longer valid."
                    );
        }

        // -------------------------------------------------
        // SAFE RESPONSE
        // -------------------------------------------------

        Map<String, Object> response =
                new HashMap<>();

        response.put(
                "id",
                user.getId()
        );

        response.put(
                "name",
                user.getName()
        );

        response.put(
                "email",
                user.getEmail()
        );

        response.put(
                "role",
                user.getRole()
        );

        /*
         * Password is NEVER returned.
         */

        return ResponseEntity.ok(
                response
        );
    }

    // =====================================================
    // LOGOUT
    // =====================================================

    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            HttpServletRequest request) {

        /*
         * Safe even if there is no session.
         */

        SecurityContextHolder.clearContext();

        var session =
                request.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "Logged out successfully."
                )
        );
    }
}
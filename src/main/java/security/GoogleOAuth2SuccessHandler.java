package security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import model.User;
import repository.UserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;

import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;

import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class GoogleOAuth2SuccessHandler
        extends SimpleUrlAuthenticationSuccessHandler {

    private final UserRepository userRepository;


    public GoogleOAuth2SuccessHandler(
            UserRepository userRepository) {

        this.userRepository = userRepository;
    }


    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication)
            throws IOException, ServletException {

        // =================================================
        // GOOGLE PRINCIPAL
        // =================================================

        if (!(authentication.getPrincipal()
                instanceof OAuth2User googleUser)) {

            clearGoogleRedirect(request);

            response.sendRedirect(
                    request.getContextPath()
                            + "/login.html?googleLogin=failed"
            );

            return;
        }


        // =================================================
        // EMAIL
        // =================================================

        String email =
                googleUser.getAttribute("email");


        if (email == null
                || email.trim().isEmpty()) {

            clearGoogleRedirect(request);

            response.sendRedirect(
                    request.getContextPath()
                            + "/login.html?googleLogin=failed"
            );

            return;
        }


        email =
                email.trim()
                        .toLowerCase();


        // =================================================
        // NAME
        // =================================================

        String name =
                googleUser.getAttribute("name");


        if (name == null
                || name.trim().isEmpty()) {

            name = "Google User";

        } else {

            name = name.trim();
        }


        // =================================================
        // FIND EXISTING USER
        // =================================================

        User user =
                userRepository
                        .findByEmail(email)
                        .orElse(null);


        // =================================================
        // EXISTING ACCOUNT
        // =================================================

        if (user != null) {

            /*
             * Existing Google account.
             *
             * The current project identifies Google-created
             * accounts through the existing GOOGLE_AUTH marker.
             */

            if (!"GOOGLE_AUTH".equals(
                    user.getPassword()
            )) {

                /*
                 * This is a normal password account.
                 *
                 * Do NOT silently merge the Google identity
                 * into it.
                 */

                clearGoogleRedirect(request);

                response.sendRedirect(
                        request.getContextPath()
                                + "/login.html?googleLogin=account-conflict"
                );

                return;
            }

        } else {

            // =================================================
            // NEW GOOGLE USER
            // =================================================

            user = new User();

            user.setName(name);

            user.setEmail(email);

            /*
             * This value is intentionally not a real password.
             *
             * Local email/password login will not be able
             * to authenticate using this marker.
             */
            user.setPassword(
                    "GOOGLE_AUTH"
            );

            user.setRole(
                    "CUSTOMER"
            );

            userRepository.save(user);
        }


        // =================================================
        // REDIRECT
        // =================================================

        String redirect =
                getSafeRedirect(request);


        clearGoogleRedirect(request);


        /*
         * IMPORTANT:
         *
         * Only ONE redirect.
         *
         * The old implementation sent one redirect and then
         * attempted another redirect after the response had
         * already been committed.
         */

        response.sendRedirect(
                request.getContextPath()
                        + "/"
                        + redirect
                        + "?googleLogin=success"
        );
    }


    // =====================================================
    // SAFE REDIRECT
    // =====================================================

    private String getSafeRedirect(
            HttpServletRequest request) {

        if (request.getSession(false) == null) {
            return "index.html";
        }


        Object value =
                request.getSession(false)
                        .getAttribute(
                                "GOOGLE_LOGIN_REDIRECT"
                        );


        if (!(value instanceof String redirect)) {
            return "index.html";
        }


        if ("checkout.html".equals(redirect)) {
            return "checkout.html";
        }


        if ("index.html".equals(redirect)) {
            return "index.html";
        }


        return "index.html";
    }


    // =====================================================
    // CLEAN SESSION
    // =====================================================

    private void clearGoogleRedirect(
            HttpServletRequest request) {

        if (request.getSession(false) != null) {

            request.getSession(false)
                    .removeAttribute(
                            "GOOGLE_LOGIN_REDIRECT"
                    );
        }
    }
}
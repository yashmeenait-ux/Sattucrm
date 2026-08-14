package security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;

import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class GoogleOAuth2FailureHandler
        extends SimpleUrlAuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception)
            throws IOException, ServletException {

        /*
         * Do not expose Google's internal exception,
         * provider details, stack traces, etc.
         */

        String redirect = "login.html";

        /*
         * We intentionally don't trust an arbitrary
         * redirect URL here.
         */

        if (request.getSession(false) != null) {

            request.getSession(false)
                    .removeAttribute(
                            "GOOGLE_LOGIN_REDIRECT"
                    );
        }


        response.sendRedirect(
                request.getContextPath()
                        + "/"
                        + redirect
                        + "?googleLogin=failed"
        );
    }
}
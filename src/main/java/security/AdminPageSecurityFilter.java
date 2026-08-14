package security;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.web.filter.OncePerRequestFilter;


public class AdminPageSecurityFilter
        extends OncePerRequestFilter {


    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {


        // =====================================================
        // CONTEXT-PATH SAFE URI
        // =====================================================

        String uri =
                request.getRequestURI();

        String contextPath =
                request.getContextPath();

        if (uri.startsWith(contextPath)) {

            uri =
                    uri.substring(
                            contextPath.length()
                    );
        }


        // =====================================================
        // ONLY PROTECT ADMIN.HTML
        // =====================================================

        if (!"/admin.html".equals(uri)) {

            filterChain.doFilter(
                    request,
                    response
            );

            return;
        }


        // =====================================================
        // GET CURRENT AUTHENTICATION
        // =====================================================

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();


        // =====================================================
        // NOT LOGGED IN
        // =====================================================

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {

            response.sendRedirect(
                    request.getContextPath()
                            + "/login.html"
            );

            return;
        }


        // =====================================================
        // CHECK ADMIN ROLE
        // =====================================================

        boolean isAdmin =
                authentication
                        .getAuthorities()
                        .stream()
                        .map(
                                GrantedAuthority::getAuthority
                        )
                        .anyMatch(
                                authority ->
                                        "ROLE_ADMIN".equals(
                                                authority
                                        )
                        );


        // =====================================================
        // NON-ADMIN
        // =====================================================

        if (!isAdmin) {

            response.sendRedirect(
                    request.getContextPath()
                            + "/index.html"
            );

            return;
        }


        // =====================================================
        // ADMIN
        // =====================================================

        filterChain.doFilter(
                request,
                response
        );
    }
}
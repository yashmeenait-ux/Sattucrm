package security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;

import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final GoogleOAuth2SuccessHandler googleOAuth2SuccessHandler;

    private final GoogleOAuth2FailureHandler googleOAuth2FailureHandler;


    public SecurityConfig(
            GoogleOAuth2SuccessHandler googleOAuth2SuccessHandler,
            GoogleOAuth2FailureHandler googleOAuth2FailureHandler) {

        this.googleOAuth2SuccessHandler =
                googleOAuth2SuccessHandler;

        this.googleOAuth2FailureHandler =
                googleOAuth2FailureHandler;
    }


    // =====================================================
    // ADMIN PAGE FILTER
    // =====================================================

    @Bean
    public AdminPageSecurityFilter adminPageSecurityFilter() {

        return new AdminPageSecurityFilter();
    }


    // =====================================================
    // PASSWORD ENCODER
    // =====================================================

    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }


    // =====================================================
    // AUTHENTICATION MANAGER
    // =====================================================

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration)
            throws Exception {

        return configuration.getAuthenticationManager();
    }


    // =====================================================
    // SECURITY FILTER CHAIN
    // =====================================================

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http)
            throws Exception {

        http

                // =================================================
                // CSRF
                // =================================================

                .csrf(csrf -> csrf.disable())

             // =====================================================
             // AUTHORIZATION
             // =====================================================

             .authorizeHttpRequests(auth -> auth

                     // -------------------------------------------------
                     // ADMIN PAGE
                     // -------------------------------------------------

                     .requestMatchers(
                             "/admin.html"
                     ).hasRole("ADMIN")


                     // -------------------------------------------------
                     // PUBLIC PAGES
                     // -------------------------------------------------

                     .requestMatchers(
                             "/",
                             "/index.html",
                             "/login.html",
                             "/register.html",
                             "/product.html",
                             "/cart.html",
                             "/checkout.html",
                             "/order-success.html",
                             "/track-order.html"
                     ).permitAll()


                     // -------------------------------------------------
                     // STATIC FILES
                     // -------------------------------------------------

                     .requestMatchers(
                             "/css/**",
                             "/js/**",
                             "/images/**",
                             "/assets/**",
                             "/favicon.ico"
                     ).permitAll()


                     // -------------------------------------------------
                     // AUTH APIs
                     // -------------------------------------------------

                     .requestMatchers(
                             "/api/auth/register",
                             "/api/auth/login",
                             "/api/auth/logout",
                             "/api/auth/google"
                     ).permitAll()


                     // -------------------------------------------------
                     // GOOGLE OAUTH
                     // -------------------------------------------------

                     .requestMatchers(
                             "/oauth2/**",
                             "/login/oauth2/**"
                     ).permitAll()


                     // -------------------------------------------------
                     // CURRENT USER
                     // -------------------------------------------------

                     .requestMatchers(
                             "/api/auth/me"
                     ).authenticated()


                     // -------------------------------------------------
                     // PRODUCT APIs
                     // -------------------------------------------------

                     .requestMatchers(
                             "/api/products",
                             "/api/products/**"
                     ).permitAll()


                     // -------------------------------------------------
                     // PUBLIC REVIEWS
                     // -------------------------------------------------

                     .requestMatchers(
                             "/api/reviews",
                             "/api/reviews/product/**"
                     ).permitAll()


                     // -------------------------------------------------
                     // ADMIN REVIEWS
                     // -------------------------------------------------

                     .requestMatchers(
                             "/api/reviews/admin/**"
                     ).hasRole("ADMIN")


                     // -------------------------------------------------
                     // ORDER STATUS - ADMIN
                     // -------------------------------------------------

                     .requestMatchers(
                             "/api/orders/*/status"
                     ).hasRole("ADMIN")


                     // -------------------------------------------------
                     // CUSTOMER ORDER CREATION
                     // -------------------------------------------------

                     .requestMatchers(
                             "/api/orders"
                     ).authenticated()


                     // -------------------------------------------------
                     // OTHER ORDER APIs
                     // -------------------------------------------------

                     .requestMatchers(
                             "/api/orders/**"
                     ).authenticated()


                     // -------------------------------------------------
                     // EVERYTHING ELSE
                     // -------------------------------------------------

                     .anyRequest().permitAll()
             )


        // =================================================
        // ADMIN PAGE FILTER
        // =================================================

        .addFilterBefore(
                adminPageSecurityFilter(),
                UsernamePasswordAuthenticationFilter.class
        )


        // =================================================
        // FORM LOGIN DISABLED
        // =================================================

        .formLogin(
                form -> form.disable()
        )


        // =================================================
        // GOOGLE LOGIN
        // =================================================

        .oauth2Login(
                oauth -> oauth
                        .successHandler(
                                googleOAuth2SuccessHandler
                        )
                        .failureHandler(
                                googleOAuth2FailureHandler
                        )
        )


        // =================================================
        // LOGOUT
        // =================================================

        .logout(
                logout -> logout

                        .logoutUrl(
                                "/api/auth/logout"
                        )

                        .logoutSuccessHandler(
                                (request, response, authentication) -> {

                                    response.setStatus(200);

                                    response.setContentType(
                                            "application/json"
                                    );

                                    response.getWriter().write(
                                            "{\"message\":\"Logged out successfully.\"}"
                                    );
                                }
                        )

                        .invalidateHttpSession(true)

                        .clearAuthentication(true)
        );


        return http.build();
    }
}	
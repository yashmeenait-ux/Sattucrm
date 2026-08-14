package security;

import model.User;
import repository.UserRepository;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService
        implements UserDetailsService {

    private final UserRepository userRepository;


    public CustomUserDetailsService(
            UserRepository userRepository) {

        this.userRepository = userRepository;
    }


    @Override
    public UserDetails loadUserByUsername(
            String email)
            throws UsernameNotFoundException {

        if (email == null
                || email.trim().isEmpty()) {

            throw new UsernameNotFoundException(
                    "Invalid credentials"
            );
        }


        String normalizedEmail =
                email.trim().toLowerCase();


        User user =
                userRepository
                        .findByEmail(normalizedEmail)
                        .orElseThrow(() ->
                                new UsernameNotFoundException(
                                        "Invalid credentials"
                                )
                        );


        /*
         * Current User entity has no enabled/locked fields.
         *
         * Therefore disabled-account support is not part of
         * the current database model.
         *
         * All four account flags are currently enabled.
         */

        return org.springframework.security.core.userdetails.User
                .withUsername(
                        user.getEmail()
                )
                .password(
                        user.getPassword()
                )
                .roles(
                        user.getRole()
                )
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(false)
                .build();
    }
}
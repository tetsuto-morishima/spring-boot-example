package ch.vkaelin.music.configuration;

import ch.vkaelin.music.domain.user.Role;
import ch.vkaelin.music.domain.user.UserStorage;
import ch.vkaelin.music.persistence.user.UserEntity;
import ch.vkaelin.music.persistence.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class ApplicationConfiguration {
    private final UserStorage userStorage;

    @Value("${config.admin.username:admin}")
    private String adminUsername;

    @Value("${config.admin.password:}")
    private String adminPassword;

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> userStorage.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService());
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    CommandLineRunner initDatabase(UserRepository userRepository) {
        return args -> {
            if (adminPassword == null || adminPassword.isBlank()) {
                return;
            }

            String username = adminUsername.isBlank() ? "admin" : adminUsername;
            if (userRepository.findByUsername(username).isPresent()) {
                return;
            }

            userRepository.save(
                    new UserEntity(
                            username,
                            passwordEncoder().encode(adminPassword),
                            Role.ADMIN,
                            null
                    )
            );
        };
    }
}

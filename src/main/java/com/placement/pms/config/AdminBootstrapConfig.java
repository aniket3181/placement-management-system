package com.placement.pms.config;

import com.placement.pms.entity.UserAccount;
import com.placement.pms.entity.UserRole;
import com.placement.pms.repository.UserAccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminBootstrapConfig {
    @Bean
    CommandLineRunner createInitialAdmin(UserAccountRepository repository, PasswordEncoder encoder,
            @Value("${app.admin.username:}") String username,
            @Value("${app.admin.password:}") String password) {
        return args -> {
            if (!username.isBlank() && !password.isBlank() &&
                    !repository.existsByUsernameIgnoreCase(username)) {
                repository.save(UserAccount.builder().username(username.trim())
                        .password(encoder.encode(password)).role(UserRole.ADMIN).build());
            }
        };
    }
}

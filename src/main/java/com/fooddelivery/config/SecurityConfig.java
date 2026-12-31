package com.fooddelivery.config;
import com.fooddelivery.repository.UserRepository;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
@Configuration
public class SecurityConfig {
    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
    @Bean UserDetailsService userDetailsService(UserRepository users) {
        return name -> users.findByUsername(name)
            .map(u -> User.withUsername(u.getUsername()).password(u.getPassword()).roles(u.getRole().name()).build())
            .orElseThrow(() -> new UsernameNotFoundException(name));
    }
    @Bean SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(a -> a
                .requestMatchers("/", "/restaurants", "/restaurants/*", "/login", "/register", "/css/**", "/error").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .formLogin(f -> f.loginPage("/login").defaultSuccessUrl("/").permitAll())
            .logout(l -> l.logoutSuccessUrl("/"));
        return http.build();
    }
}

package ma.ens.security.config;

import ma.ens.security.jwt.JwtAuthorizationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.*;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Configuration de sécurité pour une API REST stateless avec JWT.
 *
 * Différences clés avec une app Thymeleaf classique :
 *  - Pas de formulaire de login (formLogin désactivé)
 *  - Pas de session HTTP (STATELESS)
 *  - CSRF désactivé (inutile sans session)
 *  - Le filtre JWT remplace la session pour identifier l'utilisateur
 */
@Configuration
public class SecurityConfig {

    private final JwtAuthorizationFilter jwtFilter;

    public SecurityConfig(JwtAuthorizationFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Expose l'AuthenticationManager comme Bean Spring.
     * Utilisé dans AuthController pour authentifier les utilisateurs.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Désactive CSRF : inutile pour une API REST stateless
            .csrf(csrf -> csrf.disable())
            // Politique stateless : aucune session HTTP ne sera créée
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Routes publiques : login et register sans token
                .requestMatchers("/api/auth/**").permitAll()
                // Routes admin uniquement
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                // Routes user + admin
                .requestMatchers("/api/user/**").hasAnyRole("USER", "ADMIN")
                // Toutes les autres routes nécessitent une authentification
                .anyRequest().authenticated()
            )
            // Ajoute le filtre JWT AVANT le filtre d'authentification standard
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}

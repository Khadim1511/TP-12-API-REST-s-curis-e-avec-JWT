package ma.ens.security.jwt;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtre JWT : intercepte chaque requête HTTP pour vérifier le token.
 *
 * Flux :
 *  1. Lit le header "Authorization: Bearer <token>"
 *  2. Extrait et valide le token
 *  3. Charge l'utilisateur depuis la BDD
 *  4. Injecte l'authentification dans le SecurityContext
 *
 * Si le token est absent ou invalide → la requête continue sans authentification
 * (Spring Security la bloquera si la route est protégée).
 */
@Component
public class JwtAuthorizationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    public JwtAuthorizationFilter(JwtUtil jwtUtil, UserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // 1. Récupère le header Authorization
        String header = request.getHeader("Authorization");

        // 2. Vérifie que le header contient bien un Bearer token
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7); // Supprime "Bearer "
            String username = jwtUtil.extractUsername(token);

            // 3. Si le username est valide, le token est valide, et aucune auth déjà présente
            if (username != null
                    && jwtUtil.validateToken(token)
                    && SecurityContextHolder.getContext().getAuthentication() == null) {

                // 4. Charge les détails de l'utilisateur
                UserDetails user = userDetailsService.loadUserByUsername(username);

                // 5. Crée l'objet Authentication et l'injecte dans le SecurityContext
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        // 6. Continue la chaîne de filtres
        filterChain.doFilter(request, response);
    }
}

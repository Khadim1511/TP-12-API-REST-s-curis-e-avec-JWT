package ma.ens.security.web;

import ma.ens.security.jwt.JwtUtil;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.*;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Contrôleur REST d'authentification.
 *
 * Endpoint : POST /api/auth/login
 * Body JSON : { "username": "admin", "password": "1234" }
 * Réponse   : { "token": "eyJ...", "username": "admin", "type": "Bearer" }
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;

    public AuthController(AuthenticationManager authenticationManager,
                          UserDetailsService userDetailsService,
                          JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtUtil = jwtUtil;
    }

    /**
     * Authentifie l'utilisateur et retourne un token JWT.
     *
     * 1. authenticationManager.authenticate() vérifie les identifiants via
     *    CustomUserDetailsService + BCrypt
     * 2. Si valide → charge l'utilisateur → génère le token
     * 3. Retourne le token au client (qui devra le stocker côté client)
     */
    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");

        // Lance l'authentification — lève une exception si échec
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password));

        // Charge l'utilisateur depuis la BDD
        UserDetails user = userDetailsService.loadUserByUsername(username);

        // Génère le token JWT
        String token = jwtUtil.generateToken(user.getUsername());

        return Map.of(
                "token", token,
                "username", username,
                "type", "Bearer"
        );
    }
}

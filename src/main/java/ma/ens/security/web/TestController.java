package ma.ens.security.web;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Contrôleur de test pour vérifier la protection des routes JWT.
 *
 * Pour accéder à ces endpoints, le client doit envoyer :
 *   Header : Authorization: Bearer <token>
 */
@RestController
@RequestMapping("/api")
public class TestController {

    /**
     * Route accessible à tous les utilisateurs authentifiés (USER + ADMIN).
     * GET /api/user/profile
     */
    @GetMapping("/user/profile")
    public Map<String, Object> userProfile(@AuthenticationPrincipal UserDetails user) {
        return Map.of(
                "message", "Accès autorisé - profil utilisateur",
                "username", user.getUsername(),
                "roles", user.getAuthorities()
        );
    }

    /**
     * Route accessible uniquement aux ADMIN.
     * GET /api/admin/dashboard
     */
    @GetMapping("/admin/dashboard")
    public Map<String, String> adminDashboard(@AuthenticationPrincipal UserDetails user) {
        return Map.of(
                "message", "Bienvenue dans le dashboard admin",
                "username", user.getUsername()
        );
    }

    /**
     * Route publique (définie dans SecurityConfig comme /api/auth/**).
     * GET /api/auth/status
     */
    @GetMapping("/auth/status")
    public Map<String, String> status() {
        return Map.of("status", "API opérationnelle 🟢");
    }
}

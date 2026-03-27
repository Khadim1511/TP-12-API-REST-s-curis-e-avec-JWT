package ma.ens.security.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

/**
 * Utilitaire JWT : génération, extraction et validation des tokens.
 *
 * Structure d'un JWT :
 *   Header  : algorithme de signature (HS256)
 *   Payload : données (username, dates d'émission/expiration)
 *   Signature : HMAC-SHA256 avec la clé secrète
 */
@Component
public class JwtUtil {

    // Clé secrète : doit être longue et complexe (en prod → variable d'env)
    private final String secret = "MySuper$ecretKeyForJwtAuthentication123456";

    // Expiration : 1 heure en millisecondes
    private final long expiration = 3600000;

    // Clé cryptographique dérivée du secret
    private final Key key = Keys.hmacShaKeyFor(secret.getBytes());

    /**
     * Génère un token JWT signé pour un utilisateur donné.
     * Le token contient : username (subject), iat (émission), exp (expiration).
     */
    public String generateToken(String username) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Extrait le nom d'utilisateur (subject) depuis un token.
     */
    public String extractUsername(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    /**
     * Vérifie si un token est valide (signature correcte + non expiré).
     * Retourne false si le token est invalide ou expiré.
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (JwtException e) {
            System.out.println("JWT invalide : " + e.getMessage());
            return false;
        }
    }
}

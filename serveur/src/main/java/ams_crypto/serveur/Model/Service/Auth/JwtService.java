package ams_crypto.serveur.Model.Service.Auth;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import ams_crypto.serveur.Model.Entity.Utilisateur;

import java.security.Key;
import java.util.Date;

@Service
public class JwtService {

    private final Key key;

    public JwtService(Key key) {
        this.key = key;
    }

    @Value("${jwt.expiration}")
    private long accessExpirationMs;

    @Value("${jwt.refreshExpiration}")
    private long refreshExpirationMs;

    // Modifiez generateToken pour accepter une expiration
    public String generateToken(Utilisateur utilisateur) {
        return buildToken(utilisateur, accessExpirationMs);
    }

    public String generateRefreshToken(Utilisateur utilisateur) {
        return buildToken(utilisateur, refreshExpirationMs);
    }

    private String buildToken(Utilisateur utilisateur, long expiration) {
        return Jwts.builder()
                .setSubject(utilisateur.getNomUtilisateur())
                .claim("role", utilisateur.getRole())
                .claim("userId", utilisateur.getId())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(key)
                .compact();
    }

    public String validateTokenAndGetUsername(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}


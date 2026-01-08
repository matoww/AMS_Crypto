package ams_crypto.serveur.Model.Service.Auth;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.stereotype.Service;

import ams_crypto.serveur.Model.Entity.Utilisateur;

import java.security.Key;
import java.util.Date;

@Service
public class JwtService {

    private final Key key;

    private final long expirationMs=3600000;

    public JwtService(Key key) {
        this.key = key;
    }

    public String generateToken(Utilisateur utilisateur) {
        return Jwts.builder()
                .setSubject(utilisateur.getNomUtilisateur())
                .claim("role", utilisateur.getRole())
                .claim("userId", utilisateur.getId())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationMs))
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


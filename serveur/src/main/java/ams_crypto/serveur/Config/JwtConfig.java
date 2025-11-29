package ams_crypto.serveur.Config;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import java.security.Key;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JwtConfig {

    @Value("${JWT_SECRET}")
    private String secret;

    @Bean
    public Key jwtKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }
}

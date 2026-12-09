package br.com.elasantecipam.api.security;

import br.com.elasantecipam.api.model.Usuario;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;

@Service
public class TokenService {

    private static final Logger log = LoggerFactory.getLogger(TokenService.class);
    private static final String ISSUER = "elas-antecipam-api";

    private final Algorithm algorithm;
    private final long expirationHours;

    public TokenService(
            @Value("${api.security.token.secret:}") String secret,
            @Value("${api.security.token.expiration-hours:8}") long expirationHours) {
        String segredoEfetivo = resolverSegredo(secret);
        this.algorithm = Algorithm.HMAC256(segredoEfetivo);
        this.expirationHours = expirationHours;
    }

    public String gerarToken(Usuario usuario) {
        Instant expiracao = Instant.now().plus(expirationHours, ChronoUnit.HOURS);

        return JWT.create()
                .withIssuer(ISSUER)
                .withSubject(usuario.getEmail())
                .withClaim("id", usuario.getId())
                .withClaim("perfil", usuario.getPerfil().name())
                .withExpiresAt(expiracao)
                .sign(algorithm);
    }

    public String validarToken(String token) throws JWTVerificationException {
        return JWT.require(algorithm)
                .withIssuer(ISSUER)
                .build()
                .verify(token)
                .getSubject();
    }

    private String resolverSegredo(String secret) {
        if (secret != null && !secret.isBlank()) {
            return secret;
        }
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        log.warn("Variável de ambiente JWT_SECRET não definida; utilizando chave aleatória temporária em memória para esta execução.");
        return Base64.getEncoder().encodeToString(bytes);
    }
}

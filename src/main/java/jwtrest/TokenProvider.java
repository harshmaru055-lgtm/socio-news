package jwtrest;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import jakarta.enterprise.context.ApplicationScoped;

import jakarta.annotation.PostConstruct;
import jakarta.inject.Named;

import java.io.Serializable;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

import java.util.Base64;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

@Named
@ApplicationScoped
public class TokenProvider implements Serializable {

    private static final Logger LOGGER = Logger.getLogger(TokenProvider.class.getName());
    private static final String AUTHORITIES_KEY = "auth";

    private PrivateKey privateKey;
    private PublicKey publicKey;

    private long tokenValidity;
    private long tokenValidityForRememberMe;

    @PostConstruct
    public void init() {

        String privatePem = "MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQDLBfO4wHuzobhT6dt28OeiAMaKwsVlsvvaQ8VSMf1w7Je0WvYOHZYl2elVd5fHX1q7z8wQnu+CVw2eqzXSrykM9a4nm17RzzeS84QUrLw7Zflq5zAtOcppDzZqSHCJtYmVP/q25bNqhZv6bxYSCivAYyn3eugjGu7+rTejvRJsU39GX0AfRIOP0LPLCCMfiaa7FCV7GXK/r2cz51QT1BuHh2WF2hYzFeTA5LzBS9oX/SZpcVJlftNi1wRuu/jw3lmcSV9sALkQsfU7b/vhiNz3ejyEcIMVQDGgw5uO7yWPmA74an3iTPBA0akF+T5SekL012m2QJuqeQrCTe4rXwE3AgMBAAECggEANxOXSbCWHmYp7kHL8tlpzU4ujmhGSs+ieVTXS/QZ0C+u/BONGsk1+XDDVxdJiqG4qKi3sG6dhRt+q2PBBzXTihuAMmh48awoZGpBk6ZErkx8vF6ZeDtsSNICrhSWyxT/jQi9SC7KXISAixDlyOEPe3KraOLj5Noiqd5t8LKTM+V7Kg6+MrmzR2VP/JoErj8/Y60DmrNHMQUwA4nEAlh5nmw9yHyohD9SYctIqLW0hj9Sinj1bbB4CevWC6fw+2rRMRp0BSWFWgvwgTuuFdjbNcXrcqwjWSxTLy9oGbXzmI7+5IZO6lhSibiG1uLHqPcGGbM6x89zuozhwq6yIVh+aQKBgQDrD3SxcFiiRc0qiiKJNJr+h8ebGTYfhZJ50BmEqRq8EPEJioMOSW0UFqhJfWyqcDn4kuUfif0HxGR6KxEQYgXgy/hLLMV/5O312fwMEliYP3+aTq6+Oow+6KsPeGTVwC7PGUqpzf1qPhd0PHEaw8BrxE72k4rGYvSTk58aPhAEfQKBgQDdG+QAiz37rl3MS+l8IwDGtoaX5IvaSRFvuCCyi5cPgcqyXYjsZcf+id85e2Of9+F2lbdTO0MMZPuXIUTArpV6nWDNEGXhYuyNOQvtmUPdWn+xE10XPa+5XEsvNnZOn0RH3rQwgvau6ukU0MP8203u92Dq5D540sLwOgmD9/vOwwKBgHvRxmx5e5bvIeXYodyYg1S0fWar3yC3obLc9bQ1x8ltOysFdYefEgBU9wzPLuCRAVh5OIxmiYz/3NWlvfVdTS9fAknHKbn3A4pP6z8IovZ/7F2COPYnrRyuPv2FM8iM1Ztt/TB5O5YtYvltpT6uArxByj6E9cMO+TqLtnGCY7mZAoGBAKsDxHCLQfCk55V47Wj/Jb2MNUPMGENIGn1fW6LdBoSO7bjRUXMOMgZ0mru57M8wiSkQGU/92RkADfvRVnz1S1Yf3VweH76Ypb+A7PHjhjLxqSvLf0fXhU+Hy/sDU7PxyX0RCisvUB7wQEDCS6QJ9xgqK8LhsFQBJ5doPC3fItrDAoGAch/C3EwPJ8U2lv0SJYoFNx8ObeRyOXWbU/3ns8qq0lJmwmKYVaqlR7UFBQrXM7iAl+MbKF6hc02WoxjRa81OC0xlZoST85AlI8mW5XxPqbUdzvNfRPVkb3J5bUeuxGh5DKmARtjzFq6aUxXivg/VqVxhSpgzM417mwFwNa4wrhg=";

        String publicPem
                = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAywXzuMB7s6G4U+nbdvDnogDGisLFZbL72kPFUjH9cOyXtFr2Dh2WJdnpVXeXx19au8/MEJ7vglcNnqs10q8pDPWuJ5te0c83kvOEFKy8O2X5aucwLTnKaQ82akhwibWJlT/6tuWzaoWb+m8WEgorwGMp93roIxru/q03o70SbFN/Rl9AH0SDj9CzywgjH4mmuxQlexlyv69nM+dUE9Qbh4dlhdoWMxXkwOS8wUvaF/0maXFSZX7TYtcEbrv48N5ZnElfbAC5ELH1O2/74Yjc93o8hHCDFUAxoMObju8lj5gO+Gp94kzwQNGpBfk+UnpC9NdptkCbqnkKwk3uK18BNwIDAQAB";

        try {
            privateKey = generatePrivateKey(privatePem);
            publicKey = generatePublicKey(publicPem);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Key Load Error", e);
        }

        tokenValidity = TimeUnit.HOURS.toMillis(8);
        tokenValidityForRememberMe = TimeUnit.HOURS.toMillis(24);
    }

    private PrivateKey generatePrivateKey(String pem) throws Exception {
        pem = cleanPem(pem);
        byte[] bytes = Base64.getDecoder().decode(pem);
        return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(bytes));
    }

    private PublicKey generatePublicKey(String pem) throws Exception {
        pem = cleanPem(pem);
        byte[] bytes = Base64.getDecoder().decode(pem);
        return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(bytes));
    }

    private String cleanPem(String pem) {
        return pem.replaceAll("-----.*?-----", "")
                .replace("\n", "")
                .replace("\r", "")
                .trim();
    }

    public String createToken(String username, Set<String> roles, boolean rememberMe) {

        long now = System.currentTimeMillis();

        return Jwts.builder()
                .setSubject(username)
                .setIssuer("nixo")
                .claim(AUTHORITIES_KEY, String.join(",", roles))
                .setExpiration(new Date(now + (rememberMe ? tokenValidityForRememberMe : tokenValidity)))
                .signWith(SignatureAlgorithm.RS256, privateKey)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .setSigningKey(publicKey)
                    .parseClaimsJws(token);
            return true;
        } catch (JwtException e) {
            LOGGER.info("Invalid JWT: " + e.getMessage());
            return false;
        }
    }

    public JWTCredential getCredential(String token) {

        Jws<Claims> jws = Jwts.parser()
                .setSigningKey(publicKey)
                .parseClaimsJws(token);

        Claims claims = jws.getBody();

        String rolesStr = claims.get(AUTHORITIES_KEY, String.class);
        Set<String> roles = Set.of(rolesStr.split(","));
        return new JWTCredential(claims.getSubject(), roles);

    }

    public Set<String> getRoles(String token) {
        try {
            Claims claims = Jwts.parser()
                    .setSigningKey(publicKey) // or publicKey depending on your validation code
                    .parseClaimsJws(token)
                    .getBody();

            return new HashSet<>(
                    (List<String>) claims.get("roles")
            );

        } catch (Exception e) {
            return Set.of();
        }
    }

}

package com.laura.habit_tracker.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import javax.crypto.SecretKey;
import java.util.Date;
import java.util.function.Function;

@Service
public class JwtService {
  @Value("${jwt.secret}")
  private String secretKey;

  @Value("${jwt.expiration}")
  private long expirationMs;
  //Создаёт JWT для пользователя.
  public String generateToken(String email) {
    return Jwts.builder()
        .subject(email)
        .issuedAt(new Date())
        .expiration(
            new Date(System.currentTimeMillis() + expirationMs)
        )
        .signWith(getSigningKey())
        .compact();
  }

  //Извлекает email из поля subject токена.
  public String extractEmail(String token) {
    return extractClaim(token, Claims::getSubject);
  }

  public boolean isTokenValid(String token, UserDetails userDetails) {
    String email = extractEmail(token);

    return email.equals(userDetails.getUsername())
        && !isTokenExpired(token);
  }

  //Проверяет, истёк ли срок действия токена.
  private boolean isTokenExpired(String token) {
    Date expiration = extractClaim(token, Claims::getExpiration);

    return expiration.before(new Date());
  }

  //Извлекает нужное поле из payload JWT.
  private <T> T extractClaim(
      String token,
      Function<Claims, T> claimsResolver
  ) {
    Claims claims = Jwts.parser()
        .verifyWith(getSigningKey())
        .build()
        .parseSignedClaims(token)
        .getPayload();

    return claimsResolver.apply(claims);
  }

  //Преобразует строку SECRET_KEY в криптографический ключ.
  private SecretKey getSigningKey() {
    byte[] keyBytes = Decoders.BASE64.decode(secretKey);

    return Keys.hmacShaKeyFor(keyBytes);
  }
}
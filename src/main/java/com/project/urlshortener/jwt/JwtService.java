package com.project.urlshortener.jwt;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Component
public class JwtService {
    @Value("${app.jwt.secret}")
    private String jwtSecret;
   @Value("${app.jwt.expiration}")
    private long jwtExpirationMs;


   public String generateToken(UserDetails userDetails){
       String role = userDetails.getAuthorities().iterator().next().getAuthority();
       return Jwts.builder()
               .subject(userDetails.getUsername())
               .claim("role", role)
               .issuedAt(new Date())
               .expiration(new Date(new Date().getTime() + jwtExpirationMs))
               .signWith(key())
               .compact();
   }

    private Key key() {
       return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    public String extractUserNamefromJwt(String token){
       return Jwts.parser()
               .verifyWith((SecretKey) key())
               .build().parseSignedClaims(token)
               .getPayload().getSubject();
    }

    public boolean validateJwtToken(String token){
       try {
           Jwts.parser()
                   .verifyWith((SecretKey) key())
                   .build()
                   .parseSignedClaims(token);
           return true;
       }
       catch (MalformedJwtException exception){
           System.out.println("Invalid JWT token : {}" + exception.getMessage());
       }
       catch (ExpiredJwtException exception){
           System.out.println("JWT token is expired : {}" + exception.getMessage());
       }
       catch (UnsupportedJwtException exception){
           System.out.println("JWT token is unsupported: {}" + exception.getMessage());
       }
       catch (IllegalArgumentException exception){
           System.out.println("JWT claims string is empty : {}" + exception.getMessage());
       }
       return false;
    }


}

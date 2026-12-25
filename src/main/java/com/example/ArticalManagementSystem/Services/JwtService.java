package com.example.ArticalManagementSystem.Services;

import com.example.ArticalManagementSystem.entities.Roles;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;

@Service
public class JwtService {

    public static final String secret = "MySecretketisthis904963166615032005";

    public String generateToken(String username, String role) {
        return Jwts.builder()
                .subject(username)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 1000*60*30))
                .signWith(getSecretKey())
                .claim("roles", role)
                .compact();
    }

    private SecretKey getSecretKey(){
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    public Claims verifyTokenAndExtractAllClaim(String token){
            return Jwts
                    .parser()
                    .verifyWith(getSecretKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
    }

    public String userNameFromToken(String token){
        return verifyTokenAndExtractAllClaim(token).getSubject();
    }

    public Boolean isTokenExpired(String token){
        return verifyTokenAndExtractAllClaim(token).getExpiration().before(new Date());
    }
}

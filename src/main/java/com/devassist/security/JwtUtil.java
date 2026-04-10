package com.devassist.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component  // ← Now a Spring bean so @Value works
public class JwtUtil {

    private final Key key;
    private final long expiration;

    // ✅ Secret loaded from application.properties, NOT hardcoded
    public JwtUtil(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration}") long expiration
    ) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
        this.expiration = expiration;
    }

    public String generateToken(String email) {
        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public String extractUsername(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public String extractEmail(String token) {
        return extractUsername(token);
    }
}

















//package com.aiassistant.security;
//
//import io.jsonwebtoken.*;
//import io.jsonwebtoken.security.Keys;
//import org.springframework.stereotype.Component;
//
//import java.security.Key;
//import java.util.Date;
//@Component
//public class JwtUtil {
//
//    // Keep this in environment variable / application.properties in production
//    private static final String SECRET = "mysecretkeymysecretkeymysecretkey"; // 32+ chars
//
//    private static final Key key = Keys.hmacShaKeyFor(SECRET.getBytes());
//
//    public static String generateToken(String email) {
//        return Jwts.builder()
//                .setSubject(email)
//                .setIssuedAt(new Date())
//                .setExpiration(new Date(System.currentTimeMillis() + 1000L * 60 * 60 * 8)) // 8 hours
//                .signWith(key, SignatureAlgorithm.HS256)
//                .compact();
//    }
//
//    public static String extractUsername(String token) {
//        return Jwts.parserBuilder()
//                .setSigningKey(key)
//                .build()
//                .parseClaimsJws(token)
//                .getBody()
//                .getSubject();
//    }
//    public static String extractEmail(String token) {
//        return extractUsername(token);
//    }
//}
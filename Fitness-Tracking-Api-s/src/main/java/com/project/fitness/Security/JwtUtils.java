package com.project.fitness.Security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Base64;
import java.util.Date;
import java.util.List;

@Component
public class JwtUtils {

    private String JwtSecreat="bhdvcuyvcydcwjvcyuvcudcyycuvwcyvycvdtwtvdvcy";
    private int jwtExpirationMs=17280000;

    public String getJwtFromHeader(HttpServletRequest request){
        String token=request.getHeader("Authorization");
        if(token!=null && token.startsWith("Bearer "))
            return token.substring(7);
        return null;
    }

    public String generateToken(String UserId ,String role){
        return Jwts.builder()
                .subject(UserId)
                .issuedAt(new Date())
                .expiration(new Date(new Date().getTime()+jwtExpirationMs))
                .claim("roles", List.of(role))
                .signWith(Key())
                .compact();
    }

    public boolean validToken(String token){
         try{
             Jwts.parser().verifyWith((SecretKey) Key()).build()
                     .parseSignedClaims(token);
         }catch(Exception e){
             e.printStackTrace();
         }
         return true;
    }

    public String getUserIdFromToken(String token){
        return Jwts.parser().verifyWith((SecretKey) Key()).build()
                    .parseSignedClaims(token).getPayload().getSubject();
    }
    public Claims getClaim(String token){
            return Jwts.parser().verifyWith((SecretKey) Key()).build()
                    .parseSignedClaims(token).getPayload();
    }

    private Key Key() {
        return Keys.hmacShaKeyFor(Base64.getDecoder().decode(JwtSecreat));
    }
}

package com.vis.Nio_Core_ChatServer.jwt;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.Signature;
import java.util.Date;

@Service
public class JwtService {

    private final String _secretKey ="mysecretkeymysecretkeymysecretkey123";

    // Token validation for 5 hour
    private static final long _jwtTokenValidity=5 * 60 * 60 * 1000;

    private Key getSignKey(){
       return Keys.hmacShaKeyFor(_secretKey.getBytes(StandardCharsets.UTF_8));
    }
    // generate Token
    public String generateToken(String username){
        String jwtToken = Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + _jwtTokenValidity))
                .signWith(getSignKey(), SignatureAlgorithm.HS256)
                .compact();
        return jwtToken;
    }

    // Extract userName from Token
    public String ExtractuserName(String token){
        String userName = Jwts.parserBuilder()
                .setSigningKey(getSignKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
        return userName;
    }

    // validate Token Expire or not
    private boolean isTokenExpire(String token){
        Date expirtoken = Jwts.parserBuilder()
                .setSigningKey(getSignKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getExpiration();
        return expirtoken.before(new Date(System.currentTimeMillis()));
    }
// Validate The Token
    public boolean validateToken(String token,String username){
        try{
            String userName = ExtractuserName(token);
            boolean isValid = userName.equals(username);

            return isValid;
        } catch (Exception e) {
            return false;
        }
    }


}

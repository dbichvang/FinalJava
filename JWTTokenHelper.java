package com.tanlinh.shopease.auth.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

// Thêm import cho các exception của JWT
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.security.SignatureException;

@Component
public class JWTTokenHelper {
    @Value("${jwt.auth.app}")
    private String appName;

    @Value("${jwt.auth.secret_key}")
    private String secretKey;

    @Value("${jwt.auth.expires_in}")
    private int expiresIn;


    public String generateToken(String userName){
        return Jwts.builder()
                .issuer(appName)
                .subject(userName)
                .issuedAt(new Date())
                .expiration(generateExpirationDate())
                .signWith(getSigningKey(), SignatureAlgorithm.HS384)
                .compact();
    }

  private Key getSigningKey() {
    // PHẢI CÓ .trim() Ở ĐÂY
    byte[] keysBytes = Decoders.BASE64.decode(secretKey.trim());
    return Keys.hmacShaKeyFor(keysBytes);
}


    private Date generateExpirationDate() {
        return new Date(new Date().getTime() + expiresIn * 1000L);
    }

    public String getToken( HttpServletRequest request ) {

        String authHeader = getAuthHeaderFromHeader( request );
        if ( authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }

        return authHeader;
    }

    public Boolean validateToken(String token, UserDetails userDetails) {
        // Dùng khối try-catch để bắt lỗi JWT tại đây, nếu có lỗi thì coi như Token không hợp lệ
        try {
            final String username = getUserNameFromToken(token);
            return (
                    username != null &&
                            username.equals(userDetails.getUsername()) &&
                            !isTokenExpired(token)
            );
        } catch (JwtException e) {
            // Nếu có lỗi JwtException (SignatureException, ExpiredJwtException), Token không hợp lệ
            return false;
        }
    }

    // Giữ nguyên logic này
    private boolean isTokenExpired(String token) {
        Date expireDate = getExpirationDate(token);
        return expireDate != null && expireDate.before(new Date());
    }

    // Giữ nguyên logic này
    private Date getExpirationDate(String token) {
        Date expireDate;
        try {
            final Claims claims = this.getAllClaimsFromToken(token);
            expireDate = claims.getExpiration();
        } catch (Exception e) {
            expireDate = null;
        }
        return expireDate;
    }


    private String getAuthHeaderFromHeader(HttpServletRequest request) {
        return request.getHeader("Authorization");
    }

    public String getUserNameFromToken(String authToken) {
        // Hàm này KHÔNG cần try-catch, vì getAllClaimsFromToken đã ném lỗi (throws) nếu Token không hợp lệ
        final Claims claims = this.getAllClaimsFromToken(authToken);
        if (claims == null) return null; // Dành cho trường hợp claims bị null do exception
        return claims.getSubject();
    }

    // THAY ĐỔI RẤT QUAN TRỌNG: BỎ KHỐI TRY-CATCH và cho phép Exception được ném ra (throws)
    private Claims getAllClaimsFromToken(String token) throws JwtException {
        return Jwts.parser()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
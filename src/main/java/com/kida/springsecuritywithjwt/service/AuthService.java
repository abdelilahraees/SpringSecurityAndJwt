package com.kida.springsecuritywithjwt.service;

import com.kida.springsecuritywithjwt.config.SecurityConfig;
import com.kida.springsecuritywithjwt.dao.UserAccountRepo;
import com.kida.springsecuritywithjwt.entity.UserAccount;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.beans.Encoder;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AuthService {
    @Value("${jwt.secret}")
    private String JWT_SECRET;
    private UserAccountRepo userAccountRepo;


    private JwtEncoder jwtEncoder;

    private SecurityConfig securityConfig;
    private AuthenticationManager authenticationManager;


    public AuthService(UserAccountRepo userAccountRepo, JwtEncoder jwtEncoder, SecurityConfig securityConfig, AuthenticationManager authenticationManager) {
        this.userAccountRepo = userAccountRepo;
        this.jwtEncoder = jwtEncoder;
        this.securityConfig = securityConfig;
        this.authenticationManager = authenticationManager;
    }

    public void registerUser(String username, String password) {
        UserAccount userAccount = UserAccount.builder()
                .username(username)
                .password(securityConfig.passwordEncoder().encode(password))
                .build();
        this.userAccountRepo.save(userAccount);
    }

    public Map<String, String> login(String username, String password) {
        return generateToken(this.authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password)));
    }


    public Map<String, String> generateToken(Authentication authentication) {
        Instant now = Instant.now();
        long expiryMinutes = 60;
        System.out.println(authentication.toString());
        String scope = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(" "));
        JwtClaimsSet claimsSet = JwtClaimsSet.builder()
                 .issuedAt(now)
                .expiresAt(now.plus(expiryMinutes, ChronoUnit.MINUTES))
                .subject(authentication.getName())
                .claim("scope", scope)
                .build();
        String jwt = this.jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                claimsSet
        )).getTokenValue();
        return Map.of("access_token", jwt);
    }


}

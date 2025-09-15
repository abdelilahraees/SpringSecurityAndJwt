package com.kida.springsecuritywithjwt.web;

import com.kida.springsecuritywithjwt.service.AuthService;
import com.kida.springsecuritywithjwt.service.UserDetailsServiceImp;
import lombok.Getter;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private AuthService authService;
    private UserDetailsServiceImp userDetailsService;
    private AuthenticationManager authenticationManager;

    public AuthController(AuthService authService, UserDetailsServiceImp userDetailsService) {
        this.authService = authService;
        this.userDetailsService = userDetailsService;
    }

    @PostMapping("/signup")
    public ResponseEntity<String> signup(@RequestParam String username, @RequestParam String password) {
        this.authService.registerUser(username, password);
        return ResponseEntity.accepted().body("User registered successfully");
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestParam String username, @RequestParam String password) {
        return ResponseEntity.ok().body(this.authService.login(username, password));
    }

    @GetMapping("/login-test")
    public ResponseEntity<Authentication> loginTest(Authentication authentication) {
        return ResponseEntity.ok().body(authentication);
    }

}

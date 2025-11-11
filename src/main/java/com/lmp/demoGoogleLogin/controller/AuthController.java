package com.lmp.demoGoogleLogin.controller;

import com.lmp.demoGoogleLogin.entity.OauthToken;
import com.lmp.demoGoogleLogin.repository.OauthTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    @Autowired
    private OauthTokenRepository tokenRepository;

    @PostMapping("/api/auth/logout")
    public ResponseEntity<?> logout(@RequestHeader("Authorization") String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            OauthToken oauthToken = tokenRepository.findByAccessToken(token);
            if (oauthToken != null) {
                tokenRepository.delete(oauthToken);
            }
        }

        return ResponseEntity.ok(Map.of("message", "Sesión cerrada exitosamente"));
    }
}
package com.lmp.demoGoogleLogin.controller;

import com.lmp.demoGoogleLogin.entity.OauthToken;
import com.lmp.demoGoogleLogin.entity.User;
import com.lmp.demoGoogleLogin.repository.OauthTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "http://localhost:5173")
public class UserController {

    @Autowired
    private OauthTokenRepository tokenRepository;

    @GetMapping("/profile")
    public ResponseEntity<User> getUserProfile(@RequestHeader("Authorization") String authHeader) {
        try {
            // Extraer el token del header
            String token = authHeader.replace("Bearer ", "");

            // Buscar el token en la base de datos
            OauthToken oauthToken = tokenRepository.findByAccessToken(token);

            if (oauthToken == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
            }

            // Verificar si el token ha expirado
            if (oauthToken.getExpirationTime().isBefore(LocalDateTime.now())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
            }

            // Retornar el usuario asociado al token
            User user = oauthToken.getUser();
            return ResponseEntity.ok(user);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
}
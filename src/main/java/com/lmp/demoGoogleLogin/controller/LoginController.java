package com.lmp.demoGoogleLogin.controller;

import com.lmp.demoGoogleLogin.helper.LoginHelper;
import com.lmp.demoGoogleLogin.model.LoginRequestDTO;
import com.lmp.demoGoogleLogin.model.LoginResponseDTO;
import com.lmp.demoGoogleLogin.model.RegisterRequestDTO;
import com.lmp.demoGoogleLogin.repository.UserRepository;
import com.lmp.demoGoogleLogin.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
public class LoginController {
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private UserRepository userRepository;
    @Autowired
    LoginHelper loginHelper;

    @PostMapping("/register")
    public ResponseEntity<LoginResponseDTO> register(@RequestBody RegisterRequestDTO registerRequest) {
        // Verificar si el correo ya existe
        if (userRepository.findByEmail(registerRequest.getEmail()) != null) {
            return ResponseEntity.status(409).build(); // Conflict - email ya existe
        }

        // Crear nuevo usuario
        User user = new User();
        user.setEmail(registerRequest.getEmail());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setFirstName(registerRequest.getFirstName());
        user.setLastName(registerRequest.getLastName());
        user.setRole("USER");
        user.setEnabled(true);

        // Guardar usuario
        user = userRepository.save(user);

        // Generar token y respuesta
        LoginResponseDTO loginResponse = loginHelper.generateLoginResponse(user);
        return ResponseEntity.ok(loginResponse);
    }

    @GetMapping("/test")
    public String test() {
        return "¡Hola mundo!";
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginRequestDTO loginRequest) {
        // findByEmail returns User or null in this project
        User user = userRepository.findByEmail(loginRequest.getEmail());
        if (user == null) {
            System.out.println("❌ Usuario no encontrado: " + loginRequest.getEmail());
            return ResponseEntity.status(404).build();
        }

        System.out.println("✅ Usuario encontrado: " + user.getEmail());
        System.out.println("📝 Password enviado: " + loginRequest.getPassword());
        System.out.println("🔐 Password en BD: " + user.getPassword());
        System.out.println("🔍 ¿Empieza con $2a? " + user.getPassword().startsWith("$2a"));

        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            System.out.println("❌ Password no coincide");
            return ResponseEntity.status(401).build();
        }

        System.out.println("✅ Password correcto");
        LoginResponseDTO loginResponse = loginHelper.generateLoginResponse(user);
        return ResponseEntity.ok(loginResponse);
    }

    @GetMapping("/grant-code")
    public RedirectView grantCode(
            @RequestParam("code") String code,
            @RequestParam(value = "scope", required = false) String scope,
            @RequestParam(value = "authuser", required = false) String authUser,
            @RequestParam(value = "prompt", required = false) String prompt) {

        // Procesar el código y obtener el token con datos del usuario
        LoginResponseDTO loginResponse = loginHelper.processGrantCode(code);

        try {
            // IMPORTANTE: Codificar todos los parámetros que pueden tener espacios o caracteres especiales
            String encodedFirstName = URLEncoder.encode(
                    loginResponse.getFirstName() != null ? loginResponse.getFirstName() : "",
                    StandardCharsets.UTF_8
            );
            String encodedLastName = URLEncoder.encode(
                    loginResponse.getLastName() != null ? loginResponse.getLastName() : "",
                    StandardCharsets.UTF_8
            );
            String encodedEmail = URLEncoder.encode(
                    loginResponse.getEmail(),
                    StandardCharsets.UTF_8
            );
            String encodedRole = URLEncoder.encode(
                    loginResponse.getRole(),
                    StandardCharsets.UTF_8
            );

            // Crear URL de redirección con datos codificados
            String redirectUrl = String.format(
                    "http://localhost:5173/grant-code?userId=%s&firstName=%s&lastName=%s&email=%s&role=%s&accessToken=%s&refreshToken=%s&expirationTime=%s",
                    loginResponse.getUserId(),
                    encodedFirstName,
                    encodedLastName,
                    encodedEmail,
                    encodedRole,
                    loginResponse.getAccessToken(),
                    loginResponse.getRefreshToken(),
                    loginResponse.getExpirationTime()
            );

            System.out.println("✅ Redirigiendo a: " + redirectUrl);
            return new RedirectView(redirectUrl);

        } catch (Exception e) {
            System.err.println("❌ Error al codificar parámetros: " + e.getMessage());
            // En caso de error, redirigir al login
            return new RedirectView("http://localhost:5173/LoginAdminPage?error=encoding");
        }
    }
}
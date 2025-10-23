package com.example.User.controller;

import com.example.User.dto.AuthDTO;
import com.example.User.model.AppUser;
import com.example.User.securityConfig.JwtUtil;
import com.example.User.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

//@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
@CrossOrigin(origins = "http://my-user-front.localhost", allowCredentials = "true")
@RestController
@RequestMapping("/auth")
public class AuthController {
    private final UserService userService;
    private final JwtUtil jwtUtil;

    public AuthController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthDTO authDTO) {
        AppUser user = userService.findByNameAndPassword(authDTO.getName(), authDTO.getPassword());
        if (user != null) {
            String token = jwtUtil.generateToken(user.getName(), user.getRole().name());
            return ResponseEntity.ok(Map.of(
                    "token", token,
                    "user", user
            ));
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid username or password");
        }
    }
}

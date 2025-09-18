package com.example.demo.controller;

import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.LoginResponse;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.JwtUtil;
import com.example.demo.service.TokenBlacklistService;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {

    @Autowired private AuthenticationManager authenticationManager;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private UserRepository userRepository;
    @Autowired private TokenBlacklistService tokenBlacklistService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );

            Optional<User> optionalUser = userRepository.findByUsername(request.getUsername());
            if (optionalUser.isEmpty()) {
                return ResponseEntity.badRequest().body("Username không hợp lệ");
            }

            User user = optionalUser.get();
            String token = jwtUtil.generateToken(user);

            return ResponseEntity.ok(new LoginResponse(
                    user.getId(), user.getUsername(), user.getEmail(), token
            ));
        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(401).body("Username or password không hợp lệ");
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        String authHeader = request.getHeader("Quyền");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.badRequest().body("Tiêu đề quyền bị thiếu hoặc không hợp lệ");
        }

        String token = authHeader.substring(7);
        tokenBlacklistService.blacklist(token);
        return ResponseEntity.ok("Đăng xuất thành công");
    }

    @GetMapping("/check-role")
    public ResponseEntity<?> checkRole() {
        return ResponseEntity.ok("Bạn có quyền truy cập!");
    }

    @GetMapping("/api/test")
    public ResponseEntity<?> test(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        System.out.println("Authorization: " + authHeader);
        return ResponseEntity.ok("Header received");
    }
}




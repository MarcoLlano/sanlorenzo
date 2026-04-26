package com.sanlorenzo.sausages.server.api;

import com.sanlorenzo.sausages.server.api.dto.LoginRequest;
import com.sanlorenzo.sausages.server.api.dto.LoginResponse;
import com.sanlorenzo.sausages.server.repo.AppUserRepository;
import com.sanlorenzo.sausages.server.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AppUserRepository users;

    @Value("${sanlorenzo.security.jwt.expiration-ms}")
    private long jwtExpirationMs;

    public AuthController(
            AuthenticationManager authenticationManager, JwtService jwtService, AppUserRepository users) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.users = users;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        var user = users
                .findByUsername(request.username())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        String token = jwtService.generateToken(user.getUsername());
        long expiresSec = Math.max(1L, jwtExpirationMs / 1000L);
        return new LoginResponse(
                token, user.getUsername(), user.getRole(), user.getFullName(), expiresSec);
    }
}

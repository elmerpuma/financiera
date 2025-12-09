package com.financiera.auth.web;

import com.financiera.auth.dto.LoginRequest;
import com.financiera.auth.dto.TokenResponse;
import com.financiera.auth.service.TokenService;
import com.financiera.auth.dto.RegisterRequest;
import com.financiera.auth.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@Tag(name = "Auth")
public class AuthController {
  private final TokenService tokens;
  private final UserService users;

  public AuthController(TokenService tokens, UserService users) { this.tokens = tokens; this.users = users; }

  @PostMapping("/login")
  @Operation(summary = "Autenticación y emisión de JWT")
  public ResponseEntity<TokenResponse> login(@RequestBody @Valid LoginRequest req) {
    try {
      var user = users.load(req.getUsername());
      if (!users.matches(req.getPassword(), user.getPasswordHash())) return ResponseEntity.status(401).build();
      return ResponseEntity.ok(new TokenResponse(tokens.createToken(user.getUsername())));
    } catch (Exception ex) {
      return ResponseEntity.status(401).build();
    }
  }
  @PostMapping("/register")
  @Operation(summary = "Registro de usuario")
  public ResponseEntity<Void> register(@RequestBody @Valid RegisterRequest req) {
    try {
      users.register(req.getUsername(), req.getPassword());
      return ResponseEntity.status(201).build();
    } catch (RuntimeException ex) {
      if (ex.getMessage() != null && ex.getMessage().toLowerCase().contains("ya existe")) {
        return ResponseEntity.status(409).build();
      }
      return ResponseEntity.status(500).build();
    }
  }
}
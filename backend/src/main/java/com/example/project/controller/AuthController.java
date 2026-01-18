package com.example.project.controller;

import com.example.project.dto.AuthResponse;
import com.example.project.dto.LoginRequest;
import com.example.project.dto.RefreshRequest;
import com.example.project.dto.RegisterRequest;
import com.example.project.dto.UserResponse;
import com.example.project.model.AppUser;
import com.example.project.security.JwtService;
import com.example.project.service.AuthService;
import com.example.project.service.RefreshTokenService;
import com.example.project.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final UserService userService;
  private final AuthService authService;
  private final JwtService jwtService;
  private final RefreshTokenService refreshTokenService;

  public AuthController(
      UserService userService,
      AuthService authService,
      JwtService jwtService,
      RefreshTokenService refreshTokenService) {
    this.userService = userService;
    this.authService = authService;
    this.jwtService = jwtService;
    this.refreshTokenService = refreshTokenService;
  }

  @PostMapping("/register")
  public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
    AppUser user = userService.register(request.getEmail(), request.getPassword());
    String token = jwtService.generateToken(user.getEmail());
    String refreshToken = refreshTokenService.issue(user);
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(new AuthResponse(
            token,
            refreshToken,
            new UserResponse(user.getId(), user.getEmail(), user.getRole() == null ? null : user.getRole().name())
        ));
  }

  @PostMapping("/login")
  public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
    AppUser user = authService.authenticate(request.getEmail(), request.getPassword());
    String token = jwtService.generateToken(user.getEmail());
    String refreshToken = refreshTokenService.issue(user);
    return ResponseEntity.ok(new AuthResponse(
        token,
        refreshToken,
        new UserResponse(user.getId(), user.getEmail(), user.getRole() == null ? null : user.getRole().name())
    ));
  }

  @PostMapping("/refresh")
  public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshRequest request) {
    RefreshTokenService.RotationResult rotation = refreshTokenService.rotate(request.getRefreshToken());
    AppUser user = rotation.user();
    String token = jwtService.generateToken(user.getEmail());

    return ResponseEntity.ok(new AuthResponse(
        token,
        rotation.refreshToken(),
        new UserResponse(user.getId(), user.getEmail(), user.getRole() == null ? null : user.getRole().name())
    ));
  }

  @PostMapping("/logout")
  public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequest request) {
    refreshTokenService.revoke(request.getRefreshToken());
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/me")
  public ResponseEntity<UserResponse> me(Authentication authentication) {
    Object principal = authentication.getPrincipal();
    if (principal instanceof UserDetails userDetails) {
      String email = userDetails.getUsername();
      return userService.findByEmail(email)
          .map(u -> ResponseEntity.ok(new UserResponse(
              u.getId(),
              u.getEmail(),
              u.getRole() == null ? null : u.getRole().name()
          )))
          .orElseGet(() -> ResponseEntity.ok(new UserResponse(null, email, null)));
    }
    return ResponseEntity.ok(new UserResponse(null, String.valueOf(principal), null));
  }
}

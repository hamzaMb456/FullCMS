package com.example.project.service;

import com.example.project.dto.UserResponse;
import com.example.project.model.AppUser;
import com.example.project.model.Role;
import com.example.project.repository.UserRepository;
import java.util.Optional;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Transactional
  public AppUser register(String email, String password) {
    if (userRepository.existsByEmail(email)) {
      throw new IllegalArgumentException("Email already in use");
    }

    String hash = passwordEncoder.encode(password);
    AppUser user = new AppUser(email, hash);
    if (userRepository.count() == 0) {
      user.setRole(Role.ADMIN);
    } else {
      user.setRole(Role.USER);
    }
    return userRepository.save(user);
  }

  public List<UserResponse> listUsers() {
    return userRepository.findAll().stream()
        .map(u -> new UserResponse(u.getId(), u.getEmail(), u.getRole() == null ? null : u.getRole().name()))
        .collect(Collectors.toList());
  }

  public Optional<AppUser> findByEmail(String email) {
    return userRepository.findByEmail(email);
  }
}

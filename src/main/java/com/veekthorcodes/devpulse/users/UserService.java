package com.veekthorcodes.devpulse.users;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.veekthorcodes.devpulse.users.dto.UserCreateDto;

@Service
public class UserService {

  private final Logger log = LoggerFactory.getLogger(UserService.class);

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Transactional
  public User createUser(UserCreateDto dto) {
    log.info("creating new  user");

    if (userRepository.existsByUsername(dto.username())) {
      throw new IllegalArgumentException("Username not available");
    }

    if (userRepository.existsByEmail(dto.email())) {
      throw new IllegalArgumentException("Email already exists");
    }

    User user = User.builder()
        .email(dto.email())
        .username(dto.username())
        .password(passwordEncoder.encode(dto.password()))
        .build();

    User savedUser = userRepository.save(user);
    log.info("User '" + savedUser.getUsername() + "' created successfully");
    return savedUser;

  }

  Optional<User> findByEmail(String email) {
    return userRepository.findByEmail(email);
  }

  Optional<User> findByUsername(String username) {
    return userRepository.findByUsername(username);
  }
}

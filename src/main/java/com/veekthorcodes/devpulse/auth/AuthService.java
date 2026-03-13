package com.veekthorcodes.devpulse.auth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.veekthorcodes.devpulse.auth.dto.AuthResponseDto;
import com.veekthorcodes.devpulse.auth.dto.LoginRequestDto;
import com.veekthorcodes.devpulse.auth.dto.RegisterRequestDto;
import com.veekthorcodes.devpulse.users.User;
import com.veekthorcodes.devpulse.users.UserRepository;
import com.veekthorcodes.devpulse.users.UserService;
import com.veekthorcodes.devpulse.users.dto.UserCreateDto;

@Service
public class AuthService {

  private static final Logger log = LoggerFactory.getLogger(AuthService.class);

  private final UserService userService;
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;

  public AuthService(UserService userService, UserRepository userRepository,
      PasswordEncoder passwordEncoder, JwtService jwtService) {
    this.userService = userService;
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
  }

  @Transactional
  public AuthResponseDto register(RegisterRequestDto dto) {
    UserCreateDto userCreateDto = new UserCreateDto(dto.username(), dto.email(), dto.password());
    User user = userService.createUser(userCreateDto);

    String token = jwtService.generateToken(user);
    log.info("Registered and issued token for user: {}", user.getUsername());
    return new AuthResponseDto(token, user.getId(), user.getEmail(), user.getUsername());
  }

  public AuthResponseDto login(LoginRequestDto dto) {
    User user = userRepository.findByEmail(dto.email())
        .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

    if (!passwordEncoder.matches(dto.password(), user.getPassword())) {
      throw new IllegalArgumentException("Invalid email or password");
    }

    String token = jwtService.generateToken(user);
    log.info("Issued token for user: {}", user.getUsername());
    return new AuthResponseDto(token, user.getId(), user.getEmail(), user.getUsername());
  }
}

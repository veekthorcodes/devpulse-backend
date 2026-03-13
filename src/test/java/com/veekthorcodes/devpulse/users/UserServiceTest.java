package com.veekthorcodes.devpulse.users;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import com.veekthorcodes.devpulse.users.dto.UserCreateDto;

@SpringBootTest
@Transactional
public class UserServiceTest {

  @Autowired
  private UserService userService;

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private PasswordEncoder passwordEncoder;

  @BeforeEach
  void setUp() {
    userRepository.deleteAll();
  }

  @Test
  @DisplayName("Should create user with hashed password")
  void shouldCreateUserWithHashedPassword() {
    var dto = new UserCreateDto("veekthorcodes", "veekthorcodes@gmail.com", "addminpass");

    User user = userService.createUser(dto);

    assertThat(user).isNotNull();
    assertThat(user.getId()).isNotNull();
    assertThat(user.getUsername()).isEqualTo(dto.username());
    assertThat(user.getEmail()).isEqualTo(dto.email());

    assertThat(passwordEncoder.matches(dto.password(), user.getPassword()));
  }

}

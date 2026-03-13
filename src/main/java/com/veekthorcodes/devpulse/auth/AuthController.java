package com.veekthorcodes.devpulse.auth;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.veekthorcodes.devpulse.auth.dto.AuthResponseDto;
import com.veekthorcodes.devpulse.auth.dto.LoginRequestDto;
import com.veekthorcodes.devpulse.auth.dto.RegisterRequestDto;
import com.veekthorcodes.devpulse.utils.ApiRoutes;

import jakarta.validation.Valid;

@RestController
@RequestMapping(path = ApiRoutes.AUTH)
public class AuthController {

  private final AuthService authService;

  public AuthController(AuthService authService) {
    this.authService = authService;
  }

  @PostMapping("/register")
  ResponseEntity<AuthResponseDto> register(@Valid @RequestBody RegisterRequestDto dto) {
    var response = authService.register(dto);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @PostMapping("/login")
  ResponseEntity<AuthResponseDto> login(@Valid @RequestBody LoginRequestDto dto) {
    var response = authService.login(dto);
    return ResponseEntity.ok(response);
  }
}

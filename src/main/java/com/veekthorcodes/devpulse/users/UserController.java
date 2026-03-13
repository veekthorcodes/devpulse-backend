package com.veekthorcodes.devpulse.users;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.veekthorcodes.devpulse.users.dto.UserCreateDto;
import com.veekthorcodes.devpulse.utils.ApiRoutes;

import jakarta.validation.Valid;

@RestController
@RequestMapping(path = ApiRoutes.USERS)
public class UserController {

  private final UserService userService;

  public UserController(UserService userService) {
    this.userService = userService;
  }

  @PostMapping
  ResponseEntity<User> create(@Valid @RequestBody UserCreateDto dto) {
    var res = userService.createUser(dto);
    return ResponseEntity.status(HttpStatus.CREATED).body(res);
  }

}

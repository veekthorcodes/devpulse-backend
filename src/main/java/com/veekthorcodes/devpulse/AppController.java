package com.veekthorcodes.devpulse;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class AppController {

  @GetMapping("/")
  ResponseEntity<String> index() {
    return ResponseEntity.ok("App running");
  }

}

package com.veekthorcodes.devpulse.auth.dto;

import java.util.UUID;

public record AuthResponseDto(
    String token,
    UUID userId,
    String email,
    String username) {
}

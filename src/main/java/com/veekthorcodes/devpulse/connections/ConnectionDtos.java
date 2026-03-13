package com.veekthorcodes.devpulse.connections;

import com.veekthorcodes.devpulse.connections.common.Provider;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public class ConnectionDtos {

  public record ConnectionResponseDto(
      UUID id,
      Provider provider,
      String providerUsername,
      String accessToken,
      Instant connectedAt,
      Object providerDetails // Will be GitHubDetails
  ) {
  }

  public record ConnectionCreateDto(
      @NotBlank String accessToken,
      @NotNull Provider provider) {
  }

  public record GitHubConnectionDetails(
      String repoScope,
      Boolean gistScope,
      java.util.List<String> organizations,
      Instant tokenExpiresAt) {
  }

  public record ConnectionFilters(
      UUID userId,
      Provider provider,
      String sortBy,
      String sortDir) {
    public ConnectionFilters {
      if (sortBy == null || sortBy.isBlank())
        sortBy = "createdAt";
      if (sortDir == null || sortDir.isBlank())
        sortDir = "desc";
    }
  }
}

record GitHubConnectRequest(@NotBlank String accessToken) {
}

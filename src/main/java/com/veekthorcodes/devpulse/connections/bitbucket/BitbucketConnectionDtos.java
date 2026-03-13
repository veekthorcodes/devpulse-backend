package com.veekthorcodes.devpulse.connections.bitbucket;

import jakarta.validation.constraints.NotBlank;

public class BitbucketConnectionDtos {

  public record BitbucketConnectionDetails(
      String workspace) {
  }

  public record BitbucketConnectRequest(
      @NotBlank String email,
      @NotBlank String apiToken,
      @NotBlank String workspace) {
  }
}

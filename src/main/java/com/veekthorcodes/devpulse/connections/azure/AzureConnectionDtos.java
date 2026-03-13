package com.veekthorcodes.devpulse.connections.azure;

import java.util.List;
import jakarta.validation.constraints.NotBlank;

public class AzureConnectionDtos {

  public record AzureConnectionDetails(
      String organization,
      String project,
      Boolean allProjects,
      List<String> repositories,
      String instance) {
  }

  public record AzureConnectRequest(
      @NotBlank String accessToken,
      @NotBlank String organization,
      String project,
      Boolean allProjects) {
  }
}

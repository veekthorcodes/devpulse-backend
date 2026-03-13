package com.veekthorcodes.devpulse.connections.azure;

import com.veekthorcodes.devpulse.connections.ConnectionService;
import com.veekthorcodes.devpulse.connections.common.Provider;
import com.veekthorcodes.devpulse.connections.ConnectionDtos;
import com.veekthorcodes.devpulse.utils.ApiRoutes;
import com.veekthorcodes.devpulse.utils.Auth;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.Year;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping(path = ApiRoutes.AZURE)
public class AzureController {

  private final AzureService azureService;
  private final ConnectionService connectionService;

  public AzureController(AzureService azureService, ConnectionService connectionService) {
    this.azureService = azureService;
    this.connectionService = connectionService;
  }

  @GetMapping("/activity")
  ResponseEntity<AzureActivityDto> getActivity(@RequestParam(required = false) Integer year) {
    UUID userId = Auth.getAuthenticatedUserId();
    int resolvedYear = year != null ? year : Year.now().getValue();

    ConnectionDtos.ConnectionResponseDto connection = connectionService.getConnection(userId, Provider.AZURE_DEVOPS);
    AzureConnectionDtos.AzureConnectionDetails details = (AzureConnectionDtos.AzureConnectionDetails) connection
        .providerDetails();

    Map<LocalDate, Integer> activity = azureService.fetchCommitActivity(
        connection.accessToken(),
        details.organization(),
        details.project(),
        connection.providerUsername(),
        resolvedYear);

    var response = new AzureActivityDto(
        connection.providerUsername(),
        details.organization(),
        details.project(),
        activity);
    return ResponseEntity.ok(response);
  }

  record AzureActivityDto(
      String email,
      String organization,
      String project,
      Map<LocalDate, Integer> activity) {
  }
}

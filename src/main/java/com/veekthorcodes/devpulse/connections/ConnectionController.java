package com.veekthorcodes.devpulse.connections;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.veekthorcodes.devpulse.connections.azure.AzureConnectionDtos.AzureConnectRequest;
import com.veekthorcodes.devpulse.connections.bitbucket.BitbucketConnectionDtos.BitbucketConnectRequest;
import com.veekthorcodes.devpulse.connections.common.Provider;
import com.veekthorcodes.devpulse.utils.ApiRoutes;
import com.veekthorcodes.devpulse.utils.Auth;

import jakarta.validation.Valid;

@RestController
@RequestMapping(path = ApiRoutes.CONNECTIONS)
public class ConnectionController {

  private final ConnectionService connectionService;

  public ConnectionController(ConnectionService connectionService) {
    this.connectionService = connectionService;
  }

  @PostMapping("/github")
  ResponseEntity<ConnectionDtos.ConnectionResponseDto> connectGitHub(
      @Valid @RequestBody GitHubConnectRequest request) {
    UUID userId = Auth.getAuthenticatedUserId();
    var response = connectionService.connectGitHub(userId, request.accessToken());
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @GetMapping
  ResponseEntity<List<ConnectionDtos.ConnectionResponseDto>> list(
      @ModelAttribute ConnectionDtos.ConnectionFilters filters) {
    UUID userId = Auth.getAuthenticatedUserId();
    var filtersWithUser = new ConnectionDtos.ConnectionFilters(
        userId,
        filters.provider(),
        filters.sortBy(),
        filters.sortDir());
    var connections = connectionService.listConnections(filtersWithUser);
    return ResponseEntity.ok(connections);
  }

  @DeleteMapping("/{provider}")
  ResponseEntity<Void> disconnect(@PathVariable Provider provider) {
    UUID userId = Auth.getAuthenticatedUserId();
    connectionService.disconnect(userId, provider);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/azure")
  ResponseEntity<ConnectionDtos.ConnectionResponseDto> connectAzure(
      @Valid @RequestBody AzureConnectRequest request) {
    UUID userId = Auth.getAuthenticatedUserId();
    var response = connectionService.connectAzure(
        userId,
        request.accessToken(),
        request.organization(),
        request.project(),
        request.allProjects());
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @PostMapping("/bitbucket")
  ResponseEntity<ConnectionDtos.ConnectionResponseDto> connectBitbucket(
      @Valid @RequestBody BitbucketConnectRequest request) {
    UUID userId = Auth.getAuthenticatedUserId();
    var response = connectionService.connectBitbucket(
        userId,
        request.email(),
        request.apiToken(),
        request.workspace());
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }
}

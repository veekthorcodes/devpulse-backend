package com.veekthorcodes.devpulse.connections.github;

import com.veekthorcodes.devpulse.connections.ConnectionService;
import com.veekthorcodes.devpulse.connections.common.Provider;
import com.veekthorcodes.devpulse.connections.ConnectionDtos;
import com.veekthorcodes.devpulse.utils.ApiRoutes;
import com.veekthorcodes.devpulse.utils.Auth;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.Year;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping(path = ApiRoutes.GITHUB)
public class GitHubController {

  private final GitHubService gitHubService;
  private final ConnectionService connectionService;

  public GitHubController(GitHubService gitHubService, ConnectionService connectionService) {
    this.gitHubService = gitHubService;
    this.connectionService = connectionService;
  }

  @GetMapping("/activity")
  ResponseEntity<GitHubConnectionDtos.CommitActivityResponseDto> getActivity(
      @RequestParam(required = false) Integer year) {
    UUID userId = Auth.getAuthenticatedUserId();
    int resolvedYear = year != null ? year : Year.now().getValue();

    ConnectionDtos.ConnectionResponseDto connection = connectionService.getConnection(userId, Provider.GITHUB);

    Map<LocalDate, Integer> activity = gitHubService.fetchContributionHeatMap(
        connection.accessToken(),
        connection.providerUsername(),
        resolvedYear);

    var response = new GitHubConnectionDtos.CommitActivityResponseDto(
        connection.providerUsername(),
        activity);
    return ResponseEntity.ok(response);
  }
}

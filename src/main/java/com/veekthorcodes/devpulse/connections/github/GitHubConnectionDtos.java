package com.veekthorcodes.devpulse.connections.github;

import java.time.LocalDate;
import java.util.Map;

public class GitHubConnectionDtos {
  public record CommitActivityResponseDto(
      String githubUsername,
      Map<LocalDate, Integer> activity) {
  }
}

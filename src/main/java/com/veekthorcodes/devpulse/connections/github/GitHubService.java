package com.veekthorcodes.devpulse.connections.github;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class GitHubService {

  private static final Logger log = LoggerFactory.getLogger(GitHubService.class);
  private static final String GITHUB_API_BASE = "https://api.github.com";

  private final RestClient restClient;

  public GitHubService(RestClient.Builder restClientBuilder) {
    this.restClient = restClientBuilder
        .baseUrl(GITHUB_API_BASE)
        .defaultHeader("Accept", "application/vnd.github+json")
        .build();
  }

  public String validateTokenAndGetUsername(String pat) {
    Map<String, Object> response = restClient.get()
        .uri("/user")
        .header("Authorization", "Bearer " + pat)
        .retrieve()
        .onStatus(HttpStatusCode::isError, (req, res) -> {
          throw new IllegalArgumentException("Invalid GitHub token");
        })
        .body(new ParameterizedTypeReference<>() {
        });

    if (response == null || !response.containsKey("login")) {
      throw new IllegalArgumentException("Invalid GitHub token response");
    }

    String username = (String) response.get("login");
    log.info("Validated GitHub token for user: {}", username);
    return username;
  }

  @SuppressWarnings("unchecked")
  public Map<LocalDate, Integer> fetchContributionHeatMap(String pat, String username, int year) {
    // Use `viewer` instead of `user(login:)` to include private contributions
    String query = """
        query($from: DateTime!, $to: DateTime!) {
          viewer {
            contributionsCollection(from: $from, to: $to) {
              contributionCalendar {
                weeks {
                  contributionDays {
                    contributionCount
                    date
                  }
                }
              }
            }
          }
        }
        """;

    String from = year + "-01-01T00:00:00Z";
    String to = year + "-12-31T23:59:59Z";

    Map<String, Object> requestBody = new HashMap<>();
    requestBody.put("query", query);
    requestBody.put("variables", Map.of("from", from, "to", to));

    Map<String, Object> response = restClient.post()
        .uri("https://api.github.com/graphql")
        .header("Authorization", "Bearer " + pat)
        .header("Content-Type", "application/json")
        .body(requestBody)
        .retrieve()
        .body(new ParameterizedTypeReference<>() {
        });

    Map<LocalDate, Integer> activity = new TreeMap<>();

    try {
      Map<String, Object> data = (Map<String, Object>) response.get("data");
      if (data == null)
        return activity;

      Map<String, Object> viewer = (Map<String, Object>) data.get("viewer");
      if (viewer == null)
        return activity;

      Map<String, Object> contributions = (Map<String, Object>) viewer.get("contributionsCollection");
      if (contributions == null)
        return activity;

      Map<String, Object> calendar = (Map<String, Object>) contributions.get("contributionCalendar");
      if (calendar == null)
        return activity;

      List<Map<String, Object>> weeks = (List<Map<String, Object>>) calendar.get("weeks");

      for (Map<String, Object> week : weeks) {
        List<Map<String, Object>> days = (List<Map<String, Object>>) week.get("contributionDays");
        for (Map<String, Object> day : days) {
          String dateStr = (String) day.get("date");
          Integer count = (Integer) day.get("contributionCount");
          LocalDate date = LocalDate.parse(dateStr);
          if (count > 0) {
            activity.put(date, count);
          }
        }
      }
    } catch (Exception e) {
      log.error("Failed to parse GraphQL response: {}", e.getMessage(), e);
    }

    return activity;
  }
}

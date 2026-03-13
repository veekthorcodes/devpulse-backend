package com.veekthorcodes.devpulse.connections.azure;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Base64;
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
public class AzureService {

  private static final Logger log = LoggerFactory.getLogger(AzureService.class);
  private static final String AZURE_DEVOPS_API_BASE = "https://dev.azure.com/{organization}/{project}/_apis";

  private final RestClient.Builder restClientBuilder;

  public AzureService(RestClient.Builder restClientBuilder) {
    this.restClientBuilder = restClientBuilder;
  }

  public String validateTokenAndGetUsername(String pat, String organization) {
    try {
      String auth = ":" + pat;
      String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());

      RestClient client = restClientBuilder
          .baseUrl("https://vssps.dev.azure.com/" + organization + "/_apis")
          .defaultHeader("Authorization", "Basic " + encodedAuth)
          .defaultHeader("Accept", "application/json")
          .build();

      Map<String, Object> response = client.get()
          .uri("/profile/profiles/me?api-version=7.0")
          .retrieve()
          .onStatus(HttpStatusCode::isError, (req, res) -> {
            throw new IllegalArgumentException("Invalid Azure DevOps token");
          })
          .body(new ParameterizedTypeReference<Map<String, Object>>() {
          });

      if (response == null || !response.containsKey("emailAddress")) {
        throw new IllegalArgumentException("Invalid Azure DevOps token response");
      }

      String email = (String) response.get("emailAddress");
      log.info("Validated Azure DevOps token for user: {}", email);
      return email;
    } catch (Exception e) {
      log.error("Failed to validate Azure DevOps token", e);
      throw new IllegalArgumentException("Invalid Azure DevOps token");
    }
  }

  public Map<LocalDate, Integer> fetchCommitActivity(String pat, String organization, String project,
      String userEmail, int year) {
    Map<LocalDate, Integer> activity = new TreeMap<>();

    try {
      String encodedAuth = Base64.getEncoder().encodeToString((":" + pat).getBytes());
      String fromDate = year + "-01-01T00:00:00Z";
      String toDate = year + "-12-31T23:59:59Z";

      // List repos, then fetch commits per repo
      List<Map<String, Object>> repos = listRepositories(encodedAuth, organization, project);

      for (Map<String, Object> repo : repos) {
        String repoId = (String) repo.get("id");
        String repoProject = "";
        Object projectObj = repo.get("project");
        if (projectObj instanceof Map<?, ?> projMap) {
          repoProject = (String) projMap.get("name");
        }

        fetchCommitsForRepo(encodedAuth, organization, repoProject, repoId, userEmail, fromDate, toDate, activity);
      }
    } catch (Exception e) {
      log.error("Failed to fetch Azure commit activity", e);
    }

    return activity;
  }

  @SuppressWarnings("unchecked")
  private List<Map<String, Object>> listRepositories(String encodedAuth, String organization, String project) {
    String baseUrl = project != null && !project.isBlank()
        ? "https://dev.azure.com/" + organization + "/" + project + "/_apis"
        : "https://dev.azure.com/" + organization + "/_apis";

    RestClient client = restClientBuilder
        .baseUrl(baseUrl)
        .defaultHeader("Authorization", "Basic " + encodedAuth)
        .defaultHeader("Accept", "application/json")
        .build();

    Map<String, Object> response = client.get()
        .uri("/git/repositories?api-version=7.1")
        .retrieve()
        .body(new ParameterizedTypeReference<Map<String, Object>>() {
        });

    if (response != null && response.containsKey("value")) {
      return (List<Map<String, Object>>) response.get("value");
    }
    return List.of();
  }

  @SuppressWarnings("unchecked")
  private void fetchCommitsForRepo(String encodedAuth, String organization, String project,
      String repoId, String userEmail, String fromDate, String toDate, Map<LocalDate, Integer> activity) {
    String baseUrl = "https://dev.azure.com/" + organization + "/" + project + "/_apis";

    RestClient client = restClientBuilder
        .baseUrl(baseUrl)
        .defaultHeader("Authorization", "Basic " + encodedAuth)
        .defaultHeader("Accept", "application/json")
        .build();

    try {
      Map<String, Object> response = client.get()
          .uri(
              "/git/repositories/{repoId}/commits?searchCriteria.author={email}&searchCriteria.fromDate={from}&searchCriteria.toDate={to}&$top=1000&api-version=7.1",
              repoId, userEmail, fromDate, toDate)
          .retrieve()
          .body(new ParameterizedTypeReference<Map<String, Object>>() {
          });

      if (response != null && response.containsKey("value")) {
        List<Map<String, Object>> commits = (List<Map<String, Object>>) response.get("value");
        for (Map<String, Object> commit : commits) {
          Object authorObj = commit.get("author");
          if (authorObj instanceof Map<?, ?> author) {
            String dateStr = (String) author.get("date");
            if (dateStr != null) {
              LocalDate date = Instant.parse(dateStr).atZone(ZoneOffset.UTC).toLocalDate();
              activity.merge(date, 1, Integer::sum);
            }
          }
        }
      }
    } catch (Exception e) {
      log.warn("Failed to fetch commits for repo {}: {}", repoId, e.getMessage());
    }
  }
}

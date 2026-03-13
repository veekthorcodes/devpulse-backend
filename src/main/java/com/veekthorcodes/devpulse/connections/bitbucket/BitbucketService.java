package com.veekthorcodes.devpulse.connections.bitbucket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
public class BitbucketService {

  private static final Logger log = LoggerFactory.getLogger(BitbucketService.class);
  private static final String BITBUCKET_API_BASE = "https://api.bitbucket.org/2.0";

  public BitbucketService() {
  }

  public String validateTokenAndGetUsername(String email, String apiToken) {
    try {
      RestClient client = buildClient(email, apiToken);

      Map<String, Object> response = client.get()
          .uri("/user")
          .retrieve()
          .onStatus(HttpStatusCode::isError, (req, res) -> {
            throw new IllegalArgumentException("Invalid Bitbucket credentials");
          })
          .body(new ParameterizedTypeReference<Map<String, Object>>() {
          });

      if (response == null || !response.containsKey("username")) {
        throw new IllegalArgumentException("Invalid Bitbucket credentials response");
      }

      String validatedUsername = (String) response.get("username");
      log.info("Validated Bitbucket credentials for user: {}", validatedUsername);
      return validatedUsername;
    } catch (IllegalArgumentException e) {
      throw e;
    } catch (Exception e) {
      log.error("Failed to validate Bitbucket credentials", e);
      throw new IllegalArgumentException("Invalid Bitbucket credentials");
    }
  }

  public Map<LocalDate, Integer> fetchCommitActivity(String username, String email,
      String apiToken, String workspace, int year) {
    Map<LocalDate, Integer> activity = new TreeMap<>();
    LocalDate fromDate = LocalDate.of(year, 1, 1);
    LocalDate toDate = LocalDate.of(year, 12, 31);

    try {
      RestClient client = buildClient(email, apiToken);

      List<Map<String, Object>> repos = listRepositories(client, workspace);

      for (Map<String, Object> repo : repos) {
        String repoSlug = (String) repo.get("slug");
        if (repoSlug == null) continue;
        fetchCommitsForRepo(client, workspace, repoSlug, username, fromDate, toDate, activity);
      }
    } catch (Exception e) {
      log.error("Failed to fetch Bitbucket commit activity", e);
    }

    return activity;
  }

  private RestClient buildClient(String email, String apiToken) {
    String encodedAuth = Base64.getEncoder()
        .encodeToString((email + ":" + apiToken).getBytes());

    return RestClient.builder()
        .baseUrl(BITBUCKET_API_BASE)
        .defaultHeader("Authorization", "Basic " + encodedAuth)
        .defaultHeader("Accept", "application/json")
        .build();
  }

  @SuppressWarnings("unchecked")
  private List<Map<String, Object>> listRepositories(RestClient client, String workspace) {
    List<Map<String, Object>> allRepos = new java.util.ArrayList<>();
    String url = "/repositories/{workspace}?pagelen=100";

    while (url != null) {
      final String currentUrl = url;
      Map<String, Object> response = client.get()
          .uri(currentUrl, workspace)
          .retrieve()
          .body(new ParameterizedTypeReference<Map<String, Object>>() {
          });

      if (response != null && response.containsKey("values")) {
        allRepos.addAll((List<Map<String, Object>>) response.get("values"));
      }

      // Follow pagination
      url = response != null ? (String) response.get("next") : null;
      if (url != null) {
        // next is a full URL, strip the base
        url = url.replace(BITBUCKET_API_BASE, "");
      }
    }

    return allRepos;
  }

  @SuppressWarnings("unchecked")
  private void fetchCommitsForRepo(RestClient client, String workspace, String repoSlug,
      String authUsername, LocalDate fromDate, LocalDate toDate,
      Map<LocalDate, Integer> activity) {
    String url = "/repositories/{workspace}/{repo}/commits?pagelen=100";

    try {
      while (url != null) {
        final String currentUrl = url;
        Map<String, Object> response = client.get()
            .uri(currentUrl, workspace, repoSlug)
            .retrieve()
            .body(new ParameterizedTypeReference<Map<String, Object>>() {
            });

        if (response == null || !response.containsKey("values")) break;

        List<Map<String, Object>> commits = (List<Map<String, Object>>) response.get("values");
        boolean reachedBeforeRange = false;

        for (Map<String, Object> commit : commits) {
          String dateStr = (String) commit.get("date");
          if (dateStr == null) continue;

          LocalDate commitDate = Instant.parse(dateStr).atZone(ZoneOffset.UTC).toLocalDate();

          // Commits are newest-first — stop if we've passed the year start
          if (commitDate.isBefore(fromDate)) {
            reachedBeforeRange = true;
            break;
          }

          if (commitDate.isAfter(toDate)) continue;

          // Check author
          if (isAuthor(commit, authUsername)) {
            activity.merge(commitDate, 1, Integer::sum);
          }
        }

        if (reachedBeforeRange) break;

        url = response.get("next") != null ? (String) response.get("next") : null;
        if (url != null) {
          url = url.replace(BITBUCKET_API_BASE, "");
        }
      }
    } catch (Exception e) {
      log.warn("Failed to fetch Bitbucket commits for {}/{}: {}", workspace, repoSlug, e.getMessage());
    }
  }

  @SuppressWarnings("unchecked")
  private boolean isAuthor(Map<String, Object> commit, String username) {
    Object authorObj = commit.get("author");
    if (authorObj instanceof Map<?, ?> author) {
      // Check nested user object
      Object userObj = author.get("user");
      if (userObj instanceof Map<?, ?> user) {
        String authorUsername = (String) user.get("username");
        if (username.equalsIgnoreCase(authorUsername)) return true;
      }
      // Fall back to raw string (e.g. "John Doe <john@example.com>")
      String raw = (String) author.get("raw");
      if (raw != null && raw.toLowerCase().contains(username.toLowerCase())) return true;
    }
    return false;
  }
}

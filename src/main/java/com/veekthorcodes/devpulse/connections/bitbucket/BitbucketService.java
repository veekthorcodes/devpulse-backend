package com.veekthorcodes.devpulse.connections.bitbucket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Service
public class BitbucketService {

  private static final Logger log = LoggerFactory.getLogger(BitbucketService.class);
  private static final String API_BASE = "https://api.bitbucket.org/2.0";
  private static final ParameterizedTypeReference<Map<String, Object>> MAP_TYPE = new ParameterizedTypeReference<>() {
  };

  // ── Public API ───────────────────────────────────────────────────────

  public String validateTokenAndGetUsername(String email, String apiToken) {
    try {
      Map<String, Object> response = buildClient(email, apiToken).get()
          .uri("/user")
          .retrieve()
          .onStatus(HttpStatusCode::isError, (req, res) -> {
            throw new IllegalArgumentException("Invalid Bitbucket credentials");
          })
          .body(MAP_TYPE);

      if (response == null || !response.containsKey("username")) {
        throw new IllegalArgumentException("Invalid Bitbucket credentials response");
      }

      String username = (String) response.get("username");
      log.info("Validated Bitbucket credentials for user: {}", username);
      return username;
    } catch (IllegalArgumentException e) {
      throw e;
    } catch (Exception e) {
      log.error("Failed to validate Bitbucket credentials", e);
      throw new IllegalArgumentException("Invalid Bitbucket credentials");
    }
  }

  /**
   * Fetches commit activity for a user across all repos in a workspace.
   * Repos are fetched in parallel using virtual threads.
   */
  public Map<LocalDate, Integer> fetchCommitActivity(
      String username, String email, String apiToken, String workspace, int year) {

    LocalDate from = LocalDate.of(year, 1, 1);
    LocalDate to = LocalDate.of(year, 12, 31);

    log.info("Fetching Bitbucket commits for {} in workspace {} for year {}", username, workspace, year);

    try {
      RestClient client = buildClient(email, apiToken);
      List<String> repoSlugs = listRepoSlugs(client, workspace);
      log.info("Found {} repositories in workspace {}", repoSlugs.size(), workspace);

      Map<LocalDate, Integer> activity = fetchAllReposInParallel(client, workspace, repoSlugs, username, from, to);

      int total = activity.values().stream().mapToInt(Integer::intValue).sum();
      log.info("Total commits found for year {}: {}", year, total);
      return activity;
    } catch (Exception e) {
      log.error("Failed to fetch Bitbucket commit activity", e);
      return Map.of();
    }
  }

  // ── Parallel repo fetching ───────────────────────────────────────────

  private Map<LocalDate, Integer> fetchAllReposInParallel(
      RestClient client, String workspace, List<String> repoSlugs,
      String username, LocalDate from, LocalDate to) throws InterruptedException {

    Map<LocalDate, Integer> activity = new ConcurrentHashMap<>();

    try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
      for (String slug : repoSlugs) {
        executor.submit(() -> fetchCommitsForRepo(client, workspace, slug, username, from, to, activity));
      }
      executor.shutdown();
      executor.awaitTermination(2, TimeUnit.MINUTES);
    }

    return new TreeMap<>(activity);
  }

  // ── List repositories (paginated) ────────────────────────────────────

  @SuppressWarnings("unchecked")
  private List<String> listRepoSlugs(RestClient client, String workspace) {
    List<String> slugs = new ArrayList<>();
    String url = API_BASE + "/repositories/" + workspace + "?pagelen=100";

    while (url != null) {
      Map<String, Object> response = client.get()
          .uri(url)
          .retrieve()
          .body(MAP_TYPE);

      if (response == null)
        break;

      if (response.containsKey("values")) {
        List<Map<String, Object>> repos = (List<Map<String, Object>>) response.get("values");
        for (Map<String, Object> repo : repos) {
          String slug = (String) repo.get("slug");
          if (slug != null)
            slugs.add(slug);
        }
      }

      url = (String) response.get("next");
    }

    return slugs;
  }

  // ── Fetch commits for a single repo (paginated) ──────────────────────

  @SuppressWarnings("unchecked")
  private void fetchCommitsForRepo(
      RestClient client, String workspace, String repoSlug,
      String username, LocalDate from, LocalDate to,
      Map<LocalDate, Integer> activity) {

    String url = API_BASE + "/repositories/" + workspace + "/" + repoSlug + "/commits?pagelen=100";

    try {
      while (url != null) {
        Map<String, Object> response = client.get()
            .uri(url)
            .retrieve()
            .body(MAP_TYPE);

        if (response == null || !response.containsKey("values"))
          break;

        List<Map<String, Object>> commits = (List<Map<String, Object>>) response.get("values");

        boolean reachedBeforeRange = false;

        for (Map<String, Object> commit : commits) {
          LocalDate date = parseCommitDate(commit);
          if (date == null)
            continue;

          // Commits are newest-first — stop once we pass the year boundary
          if (date.isBefore(from)) {
            reachedBeforeRange = true;
            break;
          }

          if (date.isAfter(to))
            continue;

          if (isAuthor(commit, username)) {
            activity.merge(date, 1, Integer::sum);
          }
        }

        if (reachedBeforeRange)
          break;

        url = (String) response.get("next");
      }
    } catch (Exception e) {
      log.warn("Failed to fetch commits for {}/{}: {}", workspace, repoSlug, e.getMessage());
    }
  }

  // ── Helpers ──────────────────────────────────────────────────────────

  private RestClient buildClient(String email, String apiToken) {
    String encodedAuth = Base64.getEncoder()
        .encodeToString((email + ":" + apiToken).getBytes());

    return RestClient.builder()
        .baseUrl(API_BASE)
        .defaultHeader("Authorization", "Basic " + encodedAuth)
        .defaultHeader("Accept", "application/json")
        .build();
  }

  private LocalDate parseCommitDate(Map<String, Object> commit) {
    String dateStr = (String) commit.get("date");
    if (dateStr == null)
      return null;
    try {
      return OffsetDateTime.parse(dateStr).toLocalDate();
    } catch (Exception e) {
      log.warn("Failed to parse date: {}", dateStr);
      return null;
    }
  }

  private boolean isAuthor(Map<String, Object> commit, String username) {
    Object authorObj = commit.get("author");
    if (!(authorObj instanceof Map<?, ?> author))
      return false;

    // Best: check the linked user account
    Object userObj = author.get("user");
    if (userObj instanceof Map<?, ?> user) {
      String authorUsername = (String) user.get("username");
      if (username.equalsIgnoreCase(authorUsername))
        return true;
    }

    // Fallback: check the raw "Name <email>" string
    String raw = (String) author.get("raw");
    if (raw != null && raw.toLowerCase().contains(username.toLowerCase()))
      return true;

    return false;
  }
}

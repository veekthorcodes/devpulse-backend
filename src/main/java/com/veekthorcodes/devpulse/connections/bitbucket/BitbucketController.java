package com.veekthorcodes.devpulse.connections.bitbucket;

import com.veekthorcodes.devpulse.utils.ApiRoutes;
import com.veekthorcodes.devpulse.utils.Auth;
import jakarta.persistence.EntityNotFoundException;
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
@RequestMapping(path = ApiRoutes.BITBUCKET)
public class BitbucketController {

  private final BitbucketService bitbucketService;
  private final BitbucketConnectionRepository bitbucketConnectionRepository;

  public BitbucketController(BitbucketService bitbucketService,
      BitbucketConnectionRepository bitbucketConnectionRepository) {
    this.bitbucketService = bitbucketService;
    this.bitbucketConnectionRepository = bitbucketConnectionRepository;
  }

  @GetMapping("/activity")
  ResponseEntity<BitbucketActivityDto> getActivity(@RequestParam(required = false) Integer year) {
    UUID userId = Auth.getAuthenticatedUserId();
    int resolvedYear = year != null ? year : Year.now().getValue();

    BitbucketConnection conn = bitbucketConnectionRepository.findByUserId(userId)
        .orElseThrow(() -> new EntityNotFoundException("Bitbucket connection not found"));

    Map<LocalDate, Integer> activity = bitbucketService.fetchCommitActivity(
        conn.getProviderUsername(),
        conn.getEmail(),
        conn.getAccessToken(),
        conn.getWorkspace(),
        resolvedYear);

    var response = new BitbucketActivityDto(
        conn.getProviderUsername(),
        conn.getWorkspace(),
        activity);
    return ResponseEntity.ok(response);
  }

  record BitbucketActivityDto(
      String username,
      String workspace,
      Map<LocalDate, Integer> activity) {
  }
}

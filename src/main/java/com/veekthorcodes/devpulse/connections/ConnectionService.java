package com.veekthorcodes.devpulse.connections;

import com.veekthorcodes.devpulse.connections.azure.AzureConnection;
import com.veekthorcodes.devpulse.connections.azure.AzureConnectionRepository;
import com.veekthorcodes.devpulse.connections.azure.AzureService;
import com.veekthorcodes.devpulse.connections.bitbucket.BitbucketConnection;
import com.veekthorcodes.devpulse.connections.bitbucket.BitbucketConnectionRepository;
import com.veekthorcodes.devpulse.connections.bitbucket.BitbucketService;
import com.veekthorcodes.devpulse.connections.common.Provider;
import com.veekthorcodes.devpulse.connections.github.GitHubConnection;
import com.veekthorcodes.devpulse.connections.github.GitHubConnectionRepository;
import com.veekthorcodes.devpulse.connections.github.GitHubService;
import com.veekthorcodes.devpulse.users.User;
import com.veekthorcodes.devpulse.users.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class ConnectionService {

  private final UserRepository userRepository;
  private final GitHubConnectionRepository gitHubConnectionRepository;
  private final GitHubService gitHubService;
  private final ConnectionMapper connectionMapper;
  private final AzureConnectionRepository azureConnectionRepository;
  private final AzureService azureService;
  private final BitbucketConnectionRepository bitbucketConnectionRepository;
  private final BitbucketService bitbucketService;

  public ConnectionService(
      UserRepository userRepository,
      GitHubConnectionRepository gitHubConnectionRepository,
      GitHubService gitHubService,
      ConnectionMapper connectionMapper,
      AzureConnectionRepository azureConnectionRepository,
      AzureService azureService,
      BitbucketConnectionRepository bitbucketConnectionRepository,
      BitbucketService bitbucketService) {
    this.userRepository = userRepository;
    this.gitHubConnectionRepository = gitHubConnectionRepository;
    this.gitHubService = gitHubService;
    this.connectionMapper = connectionMapper;
    this.azureConnectionRepository = azureConnectionRepository;
    this.azureService = azureService;
    this.bitbucketConnectionRepository = bitbucketConnectionRepository;
    this.bitbucketService = bitbucketService;
  }

  @Transactional
  public ConnectionDtos.ConnectionResponseDto connectGitHub(UUID userId, String accessToken) {
    User user = userRepository.findById(userId)
        .orElseThrow(() -> new EntityNotFoundException("User not found"));

    if (gitHubConnectionRepository.existsByUserId(userId)) {
      throw new IllegalArgumentException("GitHub connection already exists");
    }

    String username = gitHubService.validateTokenAndGetUsername(accessToken);

    GitHubConnection connection = new GitHubConnection(user, accessToken, username);
    GitHubConnection saved = gitHubConnectionRepository.save(connection);

    return connectionMapper.toDto(saved);
  }

  @Transactional
  public ConnectionDtos.ConnectionResponseDto connectAzure(
      UUID userId,
      String accessToken,
      String organization,
      String project,
      Boolean allProjects) {

    User user = userRepository.findById(userId)
        .orElseThrow(() -> new EntityNotFoundException("User not found"));

    if (azureConnectionRepository.existsByUserId(userId)) {
      throw new IllegalArgumentException("Azure DevOps connection already exists");
    }

    String email = azureService.validateTokenAndGetUsername(accessToken, organization);

    AzureConnection connection = new AzureConnection(
        user,
        accessToken,
        email,
        organization,
        project,
        allProjects);

    AzureConnection saved = azureConnectionRepository.save(connection);
    return connectionMapper.toDto(saved);
  }

  @Transactional
  public ConnectionDtos.ConnectionResponseDto connectBitbucket(
      UUID userId, String email, String apiToken, String workspace) {

    User user = userRepository.findById(userId)
        .orElseThrow(() -> new EntityNotFoundException("User not found"));

    if (bitbucketConnectionRepository.existsByUserId(userId)) {
      throw new IllegalArgumentException("Bitbucket connection already exists");
    }

    String validatedUsername = bitbucketService.validateTokenAndGetUsername(email, apiToken);

    BitbucketConnection connection = new BitbucketConnection(user, apiToken, email, validatedUsername, workspace);
    BitbucketConnection saved = bitbucketConnectionRepository.save(connection);
    return connectionMapper.toDto(saved);
  }

  // Update disconnect method
  @Transactional
  public void disconnect(UUID userId, Provider provider) {
    switch (provider) {
      case GITHUB -> {
        GitHubConnection connection = gitHubConnectionRepository.findByUserId(userId)
            .orElseThrow(() -> new EntityNotFoundException("GitHub connection not found"));
        gitHubConnectionRepository.delete(connection);
      }
      case AZURE_DEVOPS -> {
        AzureConnection connection = azureConnectionRepository.findByUserId(userId)
            .orElseThrow(() -> new EntityNotFoundException("Azure DevOps connection not found"));
        azureConnectionRepository.delete(connection);
      }
      case BITBUCKET -> {
        BitbucketConnection connection = bitbucketConnectionRepository.findByUserId(userId)
            .orElseThrow(() -> new EntityNotFoundException("Bitbucket connection not found"));
        bitbucketConnectionRepository.delete(connection);
      }
    }
  }

  // Update listConnections
  public List<ConnectionDtos.ConnectionResponseDto> listConnections(ConnectionDtos.ConnectionFilters filters) {
    List<ConnectionDtos.ConnectionResponseDto> connections = new ArrayList<>();

    if (filters.provider() == null || filters.provider() == Provider.GITHUB) {
      gitHubConnectionRepository.findByUserId(filters.userId())
          .ifPresent(conn -> connections.add(connectionMapper.toDto(conn)));
    }

    if (filters.provider() == null || filters.provider() == Provider.AZURE_DEVOPS) {
      azureConnectionRepository.findByUserId(filters.userId())
          .ifPresent(conn -> connections.add(connectionMapper.toDto(conn)));
    }

    if (filters.provider() == null || filters.provider() == Provider.BITBUCKET) {
      bitbucketConnectionRepository.findByUserId(filters.userId())
          .ifPresent(conn -> connections.add(connectionMapper.toDto(conn)));
    }

    sortConnections(connections, filters.sortBy(), filters.sortDir());
    return connections;
  }

  private void sortConnections(List<ConnectionDtos.ConnectionResponseDto> connections, String sortBy, String sortDir) {
    Comparator<ConnectionDtos.ConnectionResponseDto> comparator = switch (sortBy) {
      case "provider" -> Comparator.comparing(c -> c.provider().name());
      case "providerUsername" -> Comparator.comparing(ConnectionDtos.ConnectionResponseDto::providerUsername);
      default -> Comparator.comparing(ConnectionDtos.ConnectionResponseDto::connectedAt);
    };

    if ("asc".equalsIgnoreCase(sortDir)) {
      connections.sort(comparator);
    } else {
      connections.sort(comparator.reversed());
    }
  }

  // Update getConnection
  public ConnectionDtos.ConnectionResponseDto getConnection(UUID userId, Provider provider) {
    return switch (provider) {
      case GITHUB -> {
        GitHubConnection conn = gitHubConnectionRepository.findByUserId(userId)
            .orElseThrow(() -> new EntityNotFoundException("GitHub connection not found"));
        yield connectionMapper.toDto(conn);
      }
      case AZURE_DEVOPS -> {
        AzureConnection conn = azureConnectionRepository.findByUserId(userId)
            .orElseThrow(() -> new EntityNotFoundException("Azure DevOps connection not found"));
        yield connectionMapper.toDto(conn);
      }
      case BITBUCKET -> {
        BitbucketConnection conn = bitbucketConnectionRepository.findByUserId(userId)
            .orElseThrow(() -> new EntityNotFoundException("Bitbucket connection not found"));
        yield connectionMapper.toDto(conn);
      }
    };
  }
}

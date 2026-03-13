package com.veekthorcodes.devpulse.connections;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.veekthorcodes.devpulse.connections.ConnectionDtos.GitHubConnectionDetails;
import com.veekthorcodes.devpulse.connections.azure.AzureConnection;
import com.veekthorcodes.devpulse.connections.azure.AzureConnectionDtos.AzureConnectionDetails;
import com.veekthorcodes.devpulse.connections.bitbucket.BitbucketConnection;
import com.veekthorcodes.devpulse.connections.bitbucket.BitbucketConnectionDtos.BitbucketConnectionDetails;
import com.veekthorcodes.devpulse.connections.github.GitHubConnection;

@Mapper(componentModel = "spring")
public interface ConnectionMapper {

  @Mapping(source = "createdAt", target = "connectedAt")
  @Mapping(target = "providerDetails", expression = "java(mapGitHubDetails(connection))")
  ConnectionDtos.ConnectionResponseDto toDto(GitHubConnection connection);

  default GitHubConnectionDetails mapGitHubDetails(GitHubConnection conn) {
    if (conn == null)
      return null;
    return new ConnectionDtos.GitHubConnectionDetails(
        conn.getRepoScope(),
        conn.getGistScope(),
        conn.getOrganizations(),
        conn.getTokenExpiresAt());
  }

  @Mapping(source = "createdAt", target = "connectedAt")
  @Mapping(target = "accessToken", source = "accessToken")
  @Mapping(target = "providerDetails", expression = "java(mapAzureDetails(connection))")
  ConnectionDtos.ConnectionResponseDto toDto(AzureConnection connection);

  default AzureConnectionDetails mapAzureDetails(AzureConnection conn) {
    if (conn == null)
      return null;
    return new AzureConnectionDetails(
        conn.getOrganization(),
        conn.getProject(),
        conn.getAllProjects(),
        conn.getRepositories(),
        conn.getInstance());
  }

  @Mapping(source = "createdAt", target = "connectedAt")
  @Mapping(target = "providerDetails", expression = "java(mapBitbucketDetails(connection))")
  ConnectionDtos.ConnectionResponseDto toDto(BitbucketConnection connection);

  default BitbucketConnectionDetails mapBitbucketDetails(BitbucketConnection conn) {
    if (conn == null)
      return null;
    return new BitbucketConnectionDetails(conn.getWorkspace());
  }
}

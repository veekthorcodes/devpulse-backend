package com.veekthorcodes.devpulse.connections.github;

import com.veekthorcodes.devpulse.connections.common.BaseConnection;
import com.veekthorcodes.devpulse.connections.common.Provider;
import com.veekthorcodes.devpulse.users.User;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.List;

@Entity
@DiscriminatorValue("GITHUB")
@Table(name = "github_connections")
public class GitHubConnection extends BaseConnection {

  @Column(name = "repo_scope")
  private String repoScope;

  @Column(name = "gist_scope")
  private Boolean gistScope;

  @Column(name = "organizations", columnDefinition = "jsonb")
  private List<String> organizations;

  @Column(name = "token_expires_at")
  private Instant tokenExpiresAt;

  protected GitHubConnection() {
  }

  public GitHubConnection(User user, String accessToken, String username) {
    super(user, accessToken, username);
  }

  public GitHubConnection(User user, String accessToken, String username,
      String repoScope, List<String> organizations) {
    super(user, accessToken, username);
    this.repoScope = repoScope;
    this.organizations = organizations;
  }

  @Override
  public Provider getProvider() {
    return Provider.GITHUB;
  }

  // Getters and setters
  public String getRepoScope() {
    return repoScope;
  }

  public void setRepoScope(String repoScope) {
    this.repoScope = repoScope;
  }

  public Boolean getGistScope() {
    return gistScope;
  }

  public void setGistScope(Boolean gistScope) {
    this.gistScope = gistScope;
  }

  public List<String> getOrganizations() {
    return organizations;
  }

  public void setOrganizations(List<String> organizations) {
    this.organizations = organizations;
  }

  public Instant getTokenExpiresAt() {
    return tokenExpiresAt;
  }

  public void setTokenExpiresAt(Instant tokenExpiresAt) {
    this.tokenExpiresAt = tokenExpiresAt;
  }
}

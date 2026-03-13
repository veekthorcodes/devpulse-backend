package com.veekthorcodes.devpulse.connections.bitbucket;

import com.veekthorcodes.devpulse.connections.common.BaseConnection;
import com.veekthorcodes.devpulse.connections.common.Provider;
import com.veekthorcodes.devpulse.users.User;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@DiscriminatorValue("BITBUCKET")
@Table(name = "bitbucket_connections")
public class BitbucketConnection extends BaseConnection {

  @Column(name = "email", nullable = false)
  private String email;

  @Column(name = "workspace", nullable = false)
  private String workspace;

  protected BitbucketConnection() {
  }

  public BitbucketConnection(User user, String apiToken, String email, String username, String workspace) {
    super(user, apiToken, username);
    this.email = email;
    this.workspace = workspace;
  }

  @Override
  public Provider getProvider() {
    return Provider.BITBUCKET;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getWorkspace() {
    return workspace;
  }

  public void setWorkspace(String workspace) {
    this.workspace = workspace;
  }
}

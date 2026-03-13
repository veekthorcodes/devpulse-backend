package com.veekthorcodes.devpulse.connections.common;

import com.veekthorcodes.devpulse.users.User;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "provider_type", discriminatorType = DiscriminatorType.STRING)
@Table(name = "connections")
public abstract class BaseConnection {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  @Column(name = "access_token", nullable = false)
  private String accessToken;

  @Column(name = "provider_username", nullable = false)
  private String providerUsername;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private Instant createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  protected BaseConnection() {
  }

  public BaseConnection(User user, String accessToken, String providerUsername) {
    this.user = user;
    this.accessToken = accessToken;
    this.providerUsername = providerUsername;
  }

  // Getters and setters
  public UUID getId() {
    return id;
  }

  public void setId(UUID id) {
    this.id = id;
  }

  public User getUser() {
    return user;
  }

  public void setUser(User user) {
    this.user = user;
  }

  public String getAccessToken() {
    return accessToken;
  }

  public void setAccessToken(String accessToken) {
    this.accessToken = accessToken;
  }

  public String getProviderUsername() {
    return providerUsername;
  }

  public void setProviderUsername(String providerUsername) {
    this.providerUsername = providerUsername;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(Instant createdAt) {
    this.createdAt = createdAt;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }

  public void setUpdatedAt(Instant updatedAt) {
    this.updatedAt = updatedAt;
  }

  public abstract Provider getProvider();
}

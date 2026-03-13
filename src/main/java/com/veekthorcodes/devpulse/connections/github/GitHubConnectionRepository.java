package com.veekthorcodes.devpulse.connections.github;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface GitHubConnectionRepository extends
    JpaRepository<GitHubConnection, UUID>,
    JpaSpecificationExecutor<GitHubConnection> {

  Optional<GitHubConnection> findByUserId(UUID userId);

  boolean existsByUserId(UUID userId);
}

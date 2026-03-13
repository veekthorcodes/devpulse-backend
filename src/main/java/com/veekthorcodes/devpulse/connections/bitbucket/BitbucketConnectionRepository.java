package com.veekthorcodes.devpulse.connections.bitbucket;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface BitbucketConnectionRepository extends JpaRepository<BitbucketConnection, UUID> {

  Optional<BitbucketConnection> findByUserId(UUID userId);

  boolean existsByUserId(UUID userId);
}

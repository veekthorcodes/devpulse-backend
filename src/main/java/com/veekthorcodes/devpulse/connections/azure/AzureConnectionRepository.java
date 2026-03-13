package com.veekthorcodes.devpulse.connections.azure;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AzureConnectionRepository extends
    JpaRepository<AzureConnection, UUID>,
    JpaSpecificationExecutor<AzureConnection> {

  Optional<AzureConnection> findByUserId(UUID userId);

  boolean existsByUserId(UUID userId);
}

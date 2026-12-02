package com.lexpay.api.repository;

import com.lexpay.api.domain.ClientType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClientTypeRepository extends JpaRepository<ClientType, Long> {

    Optional<ClientType> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);
}

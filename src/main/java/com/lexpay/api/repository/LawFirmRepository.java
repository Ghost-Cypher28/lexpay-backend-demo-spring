package com.lexpay.api.repository;

import com.lexpay.api.domain.LawFirm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface LawFirmRepository extends JpaRepository<LawFirm, Long>, JpaSpecificationExecutor<LawFirm> {

    Optional<LawFirm> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}

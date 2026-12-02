package com.lexpay.api.repository;

import com.lexpay.api.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    Optional<User> findByEmailIgnoreCaseAndRememberToken(String email, String rememberToken);

    @Query("select count(u) from User u where (:firmId is null or u.lawFirm.id = :firmId)")
    long countByFirm(@Param("firmId") Long firmId);

    @Modifying
    @Query("update User u set u.lawFirm = null where u.lawFirm.id = :firmId")
    int unassignFirm(@Param("firmId") Long firmId);
}

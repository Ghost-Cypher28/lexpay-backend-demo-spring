package com.lexpay.api.domain;

import com.lexpay.api.domain.enums.UserRole;
import com.lexpay.api.domain.enums.UserStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    private String gender;

    @Column(nullable = false, unique = true, length = 191)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRole role = UserRole.STAFF;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserStatus status = UserStatus.ACTIVE;

    private String address;

    private String number;

    private String city;

    @Column(name = "ZIP", length = 20)
    private String zip;

    @Column(name = "email_verified_at")
    private Instant emailVerifiedAt;

    @Column(name = "remember_token", length = 100)
    private String rememberToken;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "law_firm_id")
    private LawFirm lawFirm;

    @Column(name = "is_super_admin", nullable = false)
    private boolean isSuperAdmin = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public boolean isActive() {
        return status == UserStatus.ACTIVE;
    }

    public boolean isAdminRole() {
        return isSuperAdmin || role == UserRole.ADMIN;
    }

    public boolean isFirmAdmin() {
        return !isSuperAdmin && role == UserRole.ADMIN;
    }

    public String fullName() {
        String first = firstName == null ? "" : firstName.trim();
        String last = lastName == null ? "" : lastName.trim();
        return (first + " " + last).trim();
    }

    public boolean canManageUsersIn(Long lawFirmId) {
        if (isSuperAdmin) {
            return true;
        }
        return isFirmAdmin() && lawFirmId != null && lawFirmId.equals(getLawFirmId());
    }

    public Long getLawFirmId() {
        return lawFirm != null ? lawFirm.getId() : null;
    }

    public boolean hasVerifiedEmail() {
        return emailVerifiedAt != null;
    }
}

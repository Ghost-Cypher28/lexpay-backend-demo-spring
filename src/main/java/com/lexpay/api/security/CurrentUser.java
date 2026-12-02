package com.lexpay.api.security;

import com.lexpay.api.common.exception.BadRequestException;
import com.lexpay.api.common.exception.ForbiddenException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class CurrentUser {

    public AuthUser actor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthUser user)) {
            throw new ForbiddenException("Authentication is required.");
        }
        return user;
    }

    public Long id() {
        return actor().id();
    }

    public boolean isSuperAdmin() {
        return actor().superAdmin();
    }

    /**
     * Firm scope for list queries: super admins see everything (null), everyone else is scoped to their firm.
     */
    public Long scopeFirmId() {
        AuthUser user = actor();
        return user.superAdmin() ? null : user.firmId();
    }

    /**
     * Firm used when creating firm-owned records. Super admins must supply an explicit firm.
     */
    public Long resolveFirmForCreate(Long requestedFirmId) {
        AuthUser user = actor();
        if (user.superAdmin()) {
            if (requestedFirmId == null) {
                throw new BadRequestException("lawFirmId is required when acting as a super admin.");
            }
            return requestedFirmId;
        }
        if (user.firmId() == null) {
            throw new BadRequestException("Your account is not assigned to a law firm.");
        }
        return user.firmId();
    }

    public void assertFirmAccess(Long firmId) {
        AuthUser user = actor();
        if (user.superAdmin()) {
            return;
        }
        if (!Objects.equals(user.firmId(), firmId)) {
            throw new ForbiddenException("You do not have permission to access this resource.");
        }
    }
}

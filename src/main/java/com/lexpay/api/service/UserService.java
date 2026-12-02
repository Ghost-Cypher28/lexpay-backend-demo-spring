package com.lexpay.api.service;

import com.lexpay.api.common.PageResponse;
import com.lexpay.api.common.Paging;
import com.lexpay.api.common.exception.BadRequestException;
import com.lexpay.api.common.exception.ConflictException;
import com.lexpay.api.common.exception.ForbiddenException;
import com.lexpay.api.common.exception.NotFoundException;
import com.lexpay.api.domain.LawFirm;
import com.lexpay.api.domain.User;
import com.lexpay.api.domain.enums.UserRole;
import com.lexpay.api.domain.enums.UserStatus;
import com.lexpay.api.dto.UserDtos.BulkUserActionRequest;
import com.lexpay.api.dto.UserDtos.BulkUserActionResponse;
import com.lexpay.api.dto.UserDtos.CreateUserRequest;
import com.lexpay.api.dto.UserDtos.UpdateUserRequest;
import com.lexpay.api.dto.UserDtos.UserResponse;
import com.lexpay.api.repository.LawFirmRepository;
import com.lexpay.api.repository.UserRepository;
import com.lexpay.api.security.AuthUser;
import com.lexpay.api.security.CurrentUser;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final LawFirmRepository lawFirmRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUser currentUser;
    private final DtoMapper mapper;

    public UserService(UserRepository userRepository,
                       LawFirmRepository lawFirmRepository,
                       PasswordEncoder passwordEncoder,
                       CurrentUser currentUser,
                       DtoMapper mapper) {
        this.userRepository = userRepository;
        this.lawFirmRepository = lawFirmRepository;
        this.passwordEncoder = passwordEncoder;
        this.currentUser = currentUser;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> list(String search, UserRole role, UserStatus status,
                                           Long lawFirmId, int page, int size) {
        AuthUser actor = currentUser.actor();

        Specification<User> specification = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (!actor.superAdmin()) {
                if (actor.firmId() == null) {
                    predicates.add(cb.isNull(root.get("lawFirm")));
                } else {
                    predicates.add(cb.equal(root.get("lawFirm").get("id"), actor.firmId()));
                }
            } else if (lawFirmId != null) {
                predicates.add(cb.equal(root.get("lawFirm").get("id"), lawFirmId));
            }
            if (search != null && !search.isBlank()) {
                String like = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("firstName")), like),
                        cb.like(cb.lower(root.get("lastName")), like),
                        cb.like(cb.lower(root.get("email")), like)));
            }
            if (role != null) {
                predicates.add(cb.equal(root.get("role"), role));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<User> result = userRepository.findAll(specification,
                Paging.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        return PageResponse.from(result, mapper::toUser);
    }

    @Transactional(readOnly = true)
    public UserResponse get(Long id) {
        User user = findUser(id);
        assertCanView(currentUser.actor(), user);
        return mapper.toUser(user);
    }

    @Transactional
    public UserResponse create(CreateUserRequest request) {
        AuthUser actor = currentUser.actor();
        if (!request.password().equals(request.passwordConfirmation())) {
            throw new BadRequestException("Password confirmation does not match.");
        }
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("This email is already registered.");
        }

        LawFirm firm = resolveFirm(actor, request.lawFirmId());

        User user = new User();
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setGender(request.gender());
        user.setEmail(request.email().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        user.setStatus(request.status());
        user.setAddress(request.address());
        user.setNumber(request.number());
        user.setCity(request.city());
        user.setZip(request.zip());
        user.setLawFirm(firm);
        user.setSuperAdmin(actor.superAdmin() && Boolean.TRUE.equals(request.isSuperAdmin()));

        userRepository.save(user);
        return mapper.toUser(user);
    }

    @Transactional
    public UserResponse update(Long id, UpdateUserRequest request) {
        AuthUser actor = currentUser.actor();
        User user = findUser(id);
        assertCanManage(actor, user);

        if (userRepository.existsByEmailIgnoreCaseAndIdNot(request.email(), id)) {
            throw new ConflictException("This email is already registered.");
        }

        boolean passwordProvided = request.password() != null && !request.password().isBlank();
        if (passwordProvided) {
            if (!request.password().equals(request.passwordConfirmation())) {
                throw new BadRequestException("Password confirmation does not match.");
            }
            user.setPassword(passwordEncoder.encode(request.password()));
        }

        Long requestedFirmId = request.lawFirmId() != null ? request.lawFirmId() : user.getLawFirmId();
        LawFirm firm = resolveFirm(actor, requestedFirmId);

        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setGender(request.gender());
        user.setEmail(request.email().trim().toLowerCase());
        user.setRole(request.role());
        user.setStatus(request.status());
        user.setAddress(request.address());
        user.setNumber(request.number());
        user.setCity(request.city());
        user.setZip(request.zip());
        user.setLawFirm(firm);

        if (actor.superAdmin()) {
            user.setSuperAdmin(Boolean.TRUE.equals(request.isSuperAdmin()));
        }

        userRepository.save(user);
        return mapper.toUser(user);
    }

    @Transactional
    public void delete(Long id) {
        AuthUser actor = currentUser.actor();
        if (Objects.equals(actor.id(), id)) {
            throw new BadRequestException("You cannot delete your own account.");
        }
        User user = findUser(id);
        assertCanManage(actor, user);
        userRepository.delete(user);
    }

    @Transactional
    public BulkUserActionResponse bulkAction(BulkUserActionRequest request) {
        AuthUser actor = currentUser.actor();
        int affected = 0;

        for (Long id : request.ids()) {
            User user = userRepository.findById(id).orElse(null);
            if (user == null) {
                continue;
            }
            if (!actor.superAdmin() && !Objects.equals(actor.firmId(), user.getLawFirmId())) {
                continue;
            }
            switch (request.action()) {
                case ACTIVATE -> {
                    user.setStatus(UserStatus.ACTIVE);
                    userRepository.save(user);
                    affected++;
                }
                case DEACTIVATE -> {
                    user.setStatus(UserStatus.INACTIVE);
                    userRepository.save(user);
                    affected++;
                }
                case DELETE -> {
                    if (Objects.equals(actor.id(), user.getId())) {
                        continue;
                    }
                    userRepository.delete(user);
                    affected++;
                }
            }
        }

        return new BulkUserActionResponse(affected,
                switch (request.action()) {
                    case ACTIVATE -> "Users activated successfully.";
                    case DEACTIVATE -> "Users deactivated successfully.";
                    case DELETE -> "Users deleted successfully.";
                });
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found."));
    }

    private LawFirm resolveFirm(AuthUser actor, Long requestedFirmId) {
        if (actor.superAdmin()) {
            if (requestedFirmId == null) {
                throw new BadRequestException("lawFirmId is required when acting as a super admin.");
            }
            return lawFirmRepository.findById(requestedFirmId)
                    .orElseThrow(() -> new NotFoundException("Law firm not found."));
        }
        if (actor.firmId() == null) {
            throw new BadRequestException("Your account is not assigned to a law firm.");
        }
        return lawFirmRepository.findById(actor.firmId())
                .orElseThrow(() -> new NotFoundException("Law firm not found."));
    }

    private void assertCanView(AuthUser actor, User target) {
        if (actor.superAdmin()) {
            return;
        }
        if (!Objects.equals(actor.firmId(), target.getLawFirmId())) {
            throw new ForbiddenException("You do not have permission to access this user.");
        }
    }

    private void assertCanManage(AuthUser actor, User target) {
        if (actor.superAdmin()) {
            return;
        }
        boolean sameFirm = Objects.equals(actor.firmId(), target.getLawFirmId());
        if (actor.role() == UserRole.ADMIN && sameFirm) {
            return;
        }
        throw new ForbiddenException("You do not have permission to manage this user.");
    }
}

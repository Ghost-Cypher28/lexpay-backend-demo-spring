package com.lexpay.api.service;

import com.lexpay.api.common.exception.NotFoundException;
import com.lexpay.api.domain.User;
import com.lexpay.api.dto.UserDtos.UpdateProfileRequest;
import com.lexpay.api.dto.UserDtos.UserResponse;
import com.lexpay.api.repository.UserRepository;
import com.lexpay.api.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {

    private final UserRepository userRepository;
    private final CurrentUser currentUser;
    private final DtoMapper mapper;

    public ProfileService(UserRepository userRepository, CurrentUser currentUser, DtoMapper mapper) {
        this.userRepository = userRepository;
        this.currentUser = currentUser;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public UserResponse getProfile() {
        return userRepository.findById(currentUser.id())
                .map(mapper::toUser)
                .orElseThrow(() -> new NotFoundException("User not found."));
    }

    @Transactional
    public UserResponse updateProfile(UpdateProfileRequest request) {
        User user = userRepository.findById(currentUser.id())
                .orElseThrow(() -> new NotFoundException("User not found."));

        if (request.firstName() != null) {
            user.setFirstName(request.firstName());
        }
        if (request.lastName() != null) {
            user.setLastName(request.lastName());
        }
        if (request.gender() != null) {
            user.setGender(request.gender());
        }
        if (request.address() != null) {
            user.setAddress(request.address());
        }
        if (request.number() != null) {
            user.setNumber(request.number());
        }
        if (request.city() != null) {
            user.setCity(request.city());
        }
        if (request.zip() != null) {
            user.setZip(request.zip());
        }

        userRepository.save(user);
        return mapper.toUser(user);
    }
}

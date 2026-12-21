package com.onlinestore.user.service;

import com.onlinestore.user.data.UserRepository;
import com.onlinestore.user.data.entity.UserProfileEntity;
import com.onlinestore.user.service.event.UserRegisteredEvent;
import com.onlinestore.user.service.exceptions.UserNotFoundException;
import com.onlinestore.user.web.dto.UpdateUserProfileRequest;
import com.onlinestore.user.web.dto.UpdateUserProfileResponse;
import com.onlinestore.user.web.dto.UserProfileResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(Long userId) {
        UserProfileEntity entity = userRepository.findById(userId)
                .orElseThrow(UserNotFoundException::new);
        return UserProfileResponse.of(entity);
    }

    @Transactional
    public UpdateUserProfileResponse updateProfile(Long userId, UpdateUserProfileRequest request) {
        UserProfileEntity entity = userRepository.findById(userId)
                .orElseThrow(UserNotFoundException::new);

        entity.setFirstName(request.firstName());
        entity.setLastName(request.lastName());
        entity.setPhone(request.phone());

        return UpdateUserProfileResponse.of(entity);
    }

    public void createProfile(UserRegisteredEvent event) {
        if (event == null) {
            log.error("Kafka event is broken: event is null");
            return;
        }
        if (userRepository.existsById(event.userId())) {
            log.warn("Profile already exists, event skipped: userId = {}", event.userId());
            return;
        }
        UserProfileEntity entity = new UserProfileEntity();
        entity.setUserId(event.userId());
        entity.setEmail(event.email());
        entity.setProvider(event.provider());
        userRepository.save(entity);
    }
}

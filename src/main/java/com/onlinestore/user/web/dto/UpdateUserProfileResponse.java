package com.onlinestore.user.web.dto;

import com.onlinestore.user.data.entity.UserProfileEntity;

public record UpdateUserProfileResponse(String firstName,
                                        String lastName,
                                        String email,
                                        String phone) {

    public static UpdateUserProfileResponse of(UserProfileEntity entity) {
        return new UpdateUserProfileResponse(
                entity.getFirstName(),
                entity.getLastName(),
                entity.getEmail(),
                entity.getPhone());
    }
}

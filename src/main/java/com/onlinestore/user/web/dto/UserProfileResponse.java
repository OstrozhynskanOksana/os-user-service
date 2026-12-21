package com.onlinestore.user.web.dto;

import com.onlinestore.user.data.entity.UserProfileEntity;

public record UserProfileResponse(String firstName,
                                  String lastName,
                                  String email,
                                  String phone) {

    public static UserProfileResponse of(UserProfileEntity entity) {
        return new UserProfileResponse(
                entity.getFirstName(),
                entity.getLastName(),
                entity.getEmail(),
                entity.getPhone());
    }
}

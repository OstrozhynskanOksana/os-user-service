package com.onlinestore.user.web.dto;

import com.onlinestore.user.web.annotation.ValidPhone;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Size;

public record UpdateUserProfileRequest(@Nullable @Size(max = 50) String firstName,
                                       @Size(max = 50) @Nullable String lastName,
                                       @ValidPhone String phone) {
}

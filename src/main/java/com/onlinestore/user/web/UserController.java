package com.onlinestore.user.web;

import com.onlinestore.user.service.UserService;
import com.onlinestore.user.web.dto.UpdateUserProfileRequest;
import com.onlinestore.user.web.dto.UpdateUserProfileResponse;
import com.onlinestore.user.web.dto.UserProfileResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/user")
public class UserController {

    public static final String USER_ID_HEADER = "X-User-Id";

    private final UserService userService;

    @GetMapping("/me")
    @ResponseStatus(HttpStatus.OK)
    public UserProfileResponse getMe(@RequestHeader(USER_ID_HEADER) Long userId) {
        return userService.getProfile(userId);
    }

    @PutMapping("/me")
    @ResponseStatus(HttpStatus.OK)
    public UpdateUserProfileResponse updateMe(
            @RequestHeader(USER_ID_HEADER) Long userId,
            @Valid @RequestBody UpdateUserProfileRequest request) {
        return userService.updateProfile(userId, request);
    }
}

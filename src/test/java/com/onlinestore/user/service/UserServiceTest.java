package com.onlinestore.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.onlinestore.user.data.UserRepository;
import com.onlinestore.user.data.entity.AuthProvider;
import com.onlinestore.user.data.entity.UserProfileEntity;
import com.onlinestore.user.service.event.UserRegisteredEvent;
import com.onlinestore.user.service.exceptions.UserNotFoundException;
import com.onlinestore.user.web.dto.UpdateUserProfileRequest;
import com.onlinestore.user.web.dto.UpdateUserProfileResponse;
import com.onlinestore.user.web.dto.UserProfileResponse;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    private static final Long USER_ID = 123L;
    private static final String FIRST_NAME = "Oksana";
    private static final String LAST_NAME = "Ostrozhynska";
    private static final String PHONE = "+380685480983";
    private static final String EMAIL = "email@gmail.com";
    private static final String FIRST_NAME2 = "name";
    private static final String LAST_NAME2 = "name";
    private static final String PHONE2 = "phone";

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void getProfile_whenUserIsRegistered_returnsUserProfileResponse() {
        UserProfileEntity user = new UserProfileEntity();
        user.setFirstName(FIRST_NAME);
        user.setLastName(LAST_NAME);
        user.setPhone(PHONE);
        user.setEmail(EMAIL);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));


        UserProfileResponse response = userService.getProfile(USER_ID);

        assertThat(response).isEqualTo(
                new UserProfileResponse(FIRST_NAME, LAST_NAME, EMAIL, PHONE)
        );

    }

    @Test
    void getProfile_whenUserIsRegistered_returnsUserProfileResponseWithoutLastName() {
        UserProfileEntity user = new UserProfileEntity();
        user.setFirstName(FIRST_NAME);
        user.setPhone(PHONE);
        user.setEmail(EMAIL);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));


        UserProfileResponse response = userService.getProfile(USER_ID);

        assertThat(response).isEqualTo(
                new UserProfileResponse(FIRST_NAME, null, EMAIL, PHONE)
        );

    }

    @Test
    void getProfile_whenUserIsNotRegistered_throwsUserNotFoundException() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getProfile(USER_ID))
                .isInstanceOf(UserNotFoundException.class);

    }

    @Test
    void updateProfile_whenUserIsRegistered_returnsUpdateUserProfileResponse() {
        UserProfileEntity current = new UserProfileEntity();
        current.setFirstName(FIRST_NAME);
        current.setLastName(LAST_NAME);
        current.setPhone(PHONE);
        current.setEmail(EMAIL);

        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(current));

        UpdateUserProfileResponse response = userService.updateProfile(USER_ID,
                new UpdateUserProfileRequest(FIRST_NAME2, LAST_NAME2, PHONE2));
        assertThat(response).isEqualTo(
                new UpdateUserProfileResponse(FIRST_NAME2, LAST_NAME2, EMAIL, PHONE2));

    }

    @Test
    void updateProfile_whenUserIsNotRegistered_throwsUserNotFoundException() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());

        UpdateUserProfileRequest request =
                new UpdateUserProfileRequest(FIRST_NAME2, LAST_NAME2, PHONE2);

        assertThatThrownBy(() -> userService.updateProfile(USER_ID, request))
                .isInstanceOf(UserNotFoundException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void createProfile_whenUserRegisteredEventReceived_savesProfile() {
        UserProfileEntity expected = new UserProfileEntity();
        expected.setUserId(USER_ID);
        expected.setEmail(EMAIL);
        expected.setProvider(AuthProvider.LOCAL);

        when(userRepository.existsById(USER_ID)).thenReturn(false);

        UserRegisteredEvent event =
                new UserRegisteredEvent(USER_ID, EMAIL, AuthProvider.LOCAL, Instant.now());

        userService.createProfile(event);

        ArgumentCaptor<UserProfileEntity> captor = ArgumentCaptor.forClass(UserProfileEntity.class);
        verify(userRepository).save(captor.capture());

        UserProfileEntity saved = captor.getValue();
        assertThat(saved).usingRecursiveComparison()
                .ignoringFields("createdAt", "updatedAt")
                .isEqualTo(expected);
    }

    @Test
    void createProfile_whenProfileAlreadyExists_skipsEvent() {
        UserRegisteredEvent event =
                new UserRegisteredEvent(USER_ID, EMAIL, AuthProvider.LOCAL, Instant.now());

        when(userRepository.existsById(USER_ID)).thenReturn(true);

        assertThatCode(() -> userService.createProfile(event)).doesNotThrowAnyException();
        verify(userRepository, never()).save(any());
    }

    @Test
    void createProfile_whenEventIsNull_doesNotSaveProfile() {
        userService.createProfile(null);

        verify(userRepository, never()).save(any());
    }
}

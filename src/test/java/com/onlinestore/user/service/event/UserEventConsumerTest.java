package com.onlinestore.user.service.event;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.onlinestore.user.data.UserRepository;
import com.onlinestore.user.data.entity.AuthProvider;
import com.onlinestore.user.data.entity.UserProfileEntity;
import com.onlinestore.user.service.UserService;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserEventConsumerTest {

    private static final Long USER_ID = 123L;
    private static final String EMAIL = "email@gmail.com";
    private static final UserRegisteredEvent EVENT =
            new UserRegisteredEvent(USER_ID, EMAIL, AuthProvider.LOCAL, Instant.now());

    @Mock
    private UserRepository userRepository;

    private UserEventConsumer consumer;

    @BeforeEach
    void setUp() {
        consumer = new UserEventConsumer(new UserService(userRepository));
    }

    @Test
    void consumeUserRegistered_whenEventReceived_savesProfile() {
        when(userRepository.existsById(USER_ID)).thenReturn(false);

        consumer.consumeUserRegistered(EVENT);

        ArgumentCaptor<UserProfileEntity> captor = ArgumentCaptor.forClass(UserProfileEntity.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getUserId()).isEqualTo(USER_ID);
        assertThat(captor.getValue().getEmail()).isEqualTo(EMAIL);
        assertThat(captor.getValue().getProvider()).isEqualTo(AuthProvider.LOCAL);
    }

    @Test
    void consumeUserRegistered_whenSameEventReceivedTwice_savesProfileOnce() {
        when(userRepository.existsById(USER_ID)).thenReturn(false, true);

        consumer.consumeUserRegistered(EVENT);
        consumer.consumeUserRegistered(EVENT);

        verify(userRepository, times(2)).existsById(USER_ID);
        verify(userRepository).save(any());
    }
}

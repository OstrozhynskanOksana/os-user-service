package com.onlinestore.user.service.event;

import com.onlinestore.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserEventConsumer {

    private final UserService userService;

    @KafkaListener(topics = "user-registered")
    public void consumeUserRegistered(UserRegisteredEvent event) {
        userService.createProfile(event);
    }
}

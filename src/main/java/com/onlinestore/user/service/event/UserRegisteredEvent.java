package com.onlinestore.user.service.event;

import com.onlinestore.user.data.entity.AuthProvider;
import java.time.Instant;

public record UserRegisteredEvent(Long userId, String email,
                                  AuthProvider provider,
                                  Instant createdAt) {

}

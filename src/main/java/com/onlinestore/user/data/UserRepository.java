package com.onlinestore.user.data;

import com.onlinestore.user.data.entity.UserProfileEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<UserProfileEntity, Long> {
}

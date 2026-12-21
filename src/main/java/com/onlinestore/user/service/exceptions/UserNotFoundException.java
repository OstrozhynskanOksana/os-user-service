package com.onlinestore.user.service.exceptions;

import org.springframework.http.HttpStatus;

public class UserNotFoundException extends BaseException {

    public UserNotFoundException() {
        super("User does not exist", HttpStatus.NOT_FOUND);
    }
}

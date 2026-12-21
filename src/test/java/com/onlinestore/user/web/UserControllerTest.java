package com.onlinestore.user.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.onlinestore.user.service.UserService;
import com.onlinestore.user.service.exceptions.UserNotFoundException;
import com.onlinestore.user.web.dto.UpdateUserProfileRequest;
import com.onlinestore.user.web.dto.UpdateUserProfileResponse;
import com.onlinestore.user.web.dto.UserProfileResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith({MockitoExtension.class, OutputCaptureExtension.class})
public class UserControllerTest {
    private static final Long USER_ID = 123L;
    private static final String FIRST_NAME = "Oksana";
    private static final String LAST_NAME = "Ostrozhynska";
    private static final String EMAIL = "email@example.com";
    private static final String PHONE = "+380685480983";
    private static final String VALID_BODY =
            "{\"firstName\": \"Oksana\","
                    + " \"lastName\": \"Ostrozhynska\","
                    + " \"phone\": \"+380685480983\"}";

    @Mock
    private UserService userService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new UserController(userService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getMe_whenUserIsRegistered_returnsOk() throws Exception {
        when(userService.getProfile(USER_ID))
                .thenReturn(new UserProfileResponse(FIRST_NAME, LAST_NAME, EMAIL, PHONE));

        mockMvc.perform(get("/user/me").header(UserController.USER_ID_HEADER, USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value(FIRST_NAME))
                .andExpect(jsonPath("$.lastName").value(LAST_NAME))
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.phone").value(PHONE));
    }

    @Test
    void getMe_whenUserIsNotRegistered_returnsNotFound() throws Exception {
        when(userService.getProfile(USER_ID)).thenThrow(new UserNotFoundException());

        mockMvc.perform(get("/user/me").header(UserController.USER_ID_HEADER, USER_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User does not exist"));
    }

    @Test
    void getMe_whenUserIdIsMissing_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/user/me"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Bad Request"));
    }

    @Test
    void getMe_whenUserIdIsNotNumber_returnsBadRequest(CapturedOutput output) throws Exception {
        mockMvc.perform(get("/user/me").header(UserController.USER_ID_HEADER, "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid request parameter"));
        assertThat(output).contains("WARN").doesNotContain("ERROR");
    }

    @Test
    void getMe_whenServiceThrowsUnexpectedException_returnsInternalServerErrorWithGenericMessage(
            CapturedOutput output) throws Exception {
        when(userService.getProfile(USER_ID)).thenThrow(new IllegalStateException("secret"));

        mockMvc.perform(get("/user/me").header(UserController.USER_ID_HEADER, USER_ID))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Internal server error"));
        assertThat(output).contains("ERROR", "IllegalStateException: secret");
    }

    @Test
    void updateMe_whenRequestIsValid_returnsOk() throws Exception {
        when(userService.updateProfile(USER_ID,
                new UpdateUserProfileRequest(FIRST_NAME, LAST_NAME, PHONE)))
                .thenReturn(new UpdateUserProfileResponse(FIRST_NAME, LAST_NAME, EMAIL, PHONE));

        send(VALID_BODY)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value(FIRST_NAME))
                .andExpect(jsonPath("$.lastName").value(LAST_NAME))
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.phone").value(PHONE));
    }

    @Test
    void updateMe_whenRequestIsNotValid_returnsBadRequest() throws Exception {
        send("{\"firstName\": \"Oksana\","
                + " \"lastName\": \"Ostrozhynska\","
                + " \"phone\": \"wrong\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("phone: Phone is not valid"));
    }

    @Test
    void updateMe_whenPhoneIsNotValid_doesNotLogPhone(CapturedOutput output) throws Exception {
        send("{\"phone\": \"+38068-private\"}")
                .andExpect(status().isBadRequest());
        assertThat(output).contains("Validation failed: phone: Phone is not valid")
                .doesNotContain("+38068-private");
    }

    @Test
    void updateMe_whenBodyContainsEmail_ignoresEmail() throws Exception {
        when(userService.updateProfile(USER_ID,
                new UpdateUserProfileRequest(FIRST_NAME, LAST_NAME, PHONE)))
                .thenReturn(new UpdateUserProfileResponse(FIRST_NAME, LAST_NAME, EMAIL, PHONE));

        send("{\"firstName\": \"Oksana\","
                + " \"lastName\": \"Ostrozhynska\","
                + " \"email\": \"new@example.com\","
                + " \"phone\": \"+380685480983\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(EMAIL));
    }

    @Test
    void updateMe_whenJsonIsMalformed_returnsBadRequest() throws Exception {
        send("{broken")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Malformed request body"));
    }

    @Test
    void updateMe_whenMethodIsDelete_returnsMethodNotAllowed(CapturedOutput output)
            throws Exception {
        mockMvc.perform(delete("/user/me"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.message").value("Method Not Allowed"));
        assertThat(output).contains("WARN", "HttpRequestMethodNotSupportedException")
                .doesNotContain("ERROR");
    }

    @Test
    void unknownEndpoint_whenRequested_returnsNotFound() throws Exception {
        mockMvc.perform(get("/user/unknown"))
                .andExpect(status().isNotFound());
    }

    private ResultActions send(String body) throws Exception {
        return mockMvc.perform(
                put("/user/me")
                        .header(UserController.USER_ID_HEADER, USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body));
    }
}

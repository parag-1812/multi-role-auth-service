package com.foodapp.auth_service.AuthController;

import com.foodapp.auth_service.UserRepository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SignupRoleTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    private ResultActions signup(String username, String roleField) throws Exception {
        return mockMvc.perform(post("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username + "\",\"password\":\"test-only\"" + roleField + "}"));
    }

    @Test
    void nobodyCanSignUpAsAdmin() throws Exception {
        signup("intruder", ",\"role\":\"ADMIN\"").andExpect(status().isForbidden());
        assertThat(userRepository.findByUsername("intruder")).isEmpty();
    }

    @Test
    void aMissingRoleIsRejected() throws Exception {
        signup("no-role", "").andExpect(status().isForbidden());
        assertThat(userRepository.findByUsername("no-role")).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"USER", "KITCHEN", "SUPPLIER"})
    void everyoneElseStillCan(String role) throws Exception {
        signup("new-" + role, ",\"role\":\"" + role + "\"").andExpect(status().isOk());
        assertThat(userRepository.findByUsername("new-" + role)).isPresent();
    }
}

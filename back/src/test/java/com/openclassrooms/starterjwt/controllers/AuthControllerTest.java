package com.openclassrooms.starterjwt.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.payload.request.LoginRequest;
import com.openclassrooms.starterjwt.payload.request.SignupRequest;
import com.openclassrooms.starterjwt.security.services.UserDetailsImpl;
import com.openclassrooms.starterjwt.security.jwt.JwtUtils;
import com.openclassrooms.starterjwt.services.AuthService;
import com.openclassrooms.starterjwt.services.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AuthService authService;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserService userService;

    private final ObjectMapper mapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        AuthController controller = new AuthController();
        ReflectionTestUtils.setField(controller, "authService", authService);
        ReflectionTestUtils.setField(controller, "jwtUtils", jwtUtils);
        ReflectionTestUtils.setField(controller, "passwordEncoder", passwordEncoder);
        ReflectionTestUtils.setField(controller, "userService", userService);

        this.mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void authenticateUser_returnsJwt() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail("a@b.com");
        req.setPassword("pwd");

        UserDetailsImpl userDetails = UserDetailsImpl.builder()
                .id(1L)
                .username("a@b.com")
                .firstName("F")
                .lastName("L")
                .password("pwd")
                .admin(false)
                .build();
        when(authService.authenticate(anyString(), anyString())).thenReturn(userDetails);
        when(jwtUtils.generateJwtToken(org.mockito.ArgumentMatchers.any())).thenReturn("tok");
        when(userService.findByEmail("a@b.com")).thenReturn(new User("a@b.com", "L", "F", "pwd", false));

        mockMvc.perform(post("/api/auth/login").contentType("application/json").content(mapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }

    @Test
    void registerUser_returnsBadRequest_whenEmailExists() throws Exception {
        SignupRequest req = new SignupRequest();
        req.setEmail("x@y.com");
        req.setFirstName("First");
        req.setLastName("Last");
        req.setPassword("password123");

        when(userService.emailExists("x@y.com")).thenReturn(true);

        mockMvc.perform(post("/api/auth/register").contentType("application/json").content(mapper.writeValueAsString(req)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void registerUser_returnsOk_whenNewEmail() throws Exception {
        SignupRequest req = new SignupRequest();
        req.setEmail("new@y.com");
        req.setFirstName("First");
        req.setLastName("Last");
        req.setPassword("password123");

        when(userService.emailExists("new@y.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("enc");

        mockMvc.perform(post("/api/auth/register").contentType("application/json").content(mapper.writeValueAsString(req)))
            .andExpect(status().isOk());
    }
}

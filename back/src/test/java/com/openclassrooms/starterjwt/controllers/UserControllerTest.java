package com.openclassrooms.starterjwt.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.openclassrooms.starterjwt.dto.UserDto;
import com.openclassrooms.starterjwt.mapper.UserMapper;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.services.AuthService;
import com.openclassrooms.starterjwt.services.SessionService;
import com.openclassrooms.starterjwt.services.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class UserControllerTest {

    private MockMvc mockMvc;

    @Mock
    private UserMapper userMapper;

    @Mock
    private UserService userService;

    @Mock
    private SessionService sessionService;

    @Mock
    private AuthService authService;

    private final ObjectMapper mapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        UserController controller = new UserController();
        ReflectionTestUtils.setField(controller, "userMapper", userMapper);
        ReflectionTestUtils.setField(controller, "userService", userService);
        ReflectionTestUtils.setField(controller, "authService", authService);
        ReflectionTestUtils.setField(controller, "sessionService", sessionService);

        this.mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void findById_returnsDto() throws Exception {
        User user = User.builder()
                .id(1L)
                .email("a@b.com")
                .firstName("First")
                .lastName("Last")
                .password("pwd")
                .admin(false)
                .build();

        UserDto dto = new UserDto(1L, "a@b.com", "Last", "First", false, null, null, null);

        when(userService.findById(1L)).thenReturn(user);
        when(userMapper.toDto(user)).thenReturn(dto);

        mockMvc.perform(get("/api/user/1")).andExpect(status().isOk())
                .andExpect(content().json(mapper.writeValueAsString(dto)));
    }

    @Test
    void delete_returnsNotFound_whenMissing() throws Exception {
        when(userService.findById(anyLong())).thenReturn(null);

        mockMvc.perform(delete("/api/user/99")).andExpect(status().isNotFound());
    }

    @Test
    void delete_deletesAndReturnsOk() throws Exception {
        User user = User.builder().id(2L).email("x@y.com").firstName("F").lastName("L").password("p").admin(false).build();
        when(userService.findById(2L)).thenReturn(user);

        mockMvc.perform(delete("/api/user/2")).andExpect(status().isOk());

        verify(authService, times(1)).checkCanDeleteUser(user.getEmail());
        verify(userService, times(1)).delete(2L);
        verify(sessionService, times(1)).noLongerParticipateByUserId(2L);
    }
}

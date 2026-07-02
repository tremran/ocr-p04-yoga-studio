package com.openclassrooms.starterjwt.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class UserServiceMoreTest {

    @Mock
    private UserRepository userRepository;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository);
    }

    @Test
    void findById_returns_user() {
        User u = new User("x@y.com","L","F","p", false);
        u.setId(1L);
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(u));

        User res = userService.findById(1L);

        assertThat(res).isEqualTo(u);
    }

    @Test
    void findByEmail_returns_user() {
        User u = new User("x@y.com","L","F","p", false);
        when(userRepository.findByEmail(any())).thenReturn(Optional.of(u));

        User res = userService.findByEmail("x@y.com");

        assertThat(res).isEqualTo(u);
    }

    @Test
    void emailExists_forwards() {
        when(userRepository.existsByEmail(any())).thenReturn(true);

        assertThat(userService.emailExists("a@a.com")).isTrue();
    }

    @Test
    void save_delegates() {
        User u = new User("a@a.com","L","F","p", false);
        when(userRepository.save(any())).thenReturn(u);

        User res = userService.save("a@a.com","L","F","p");

        assertThat(res).isEqualTo(u);
    }
}

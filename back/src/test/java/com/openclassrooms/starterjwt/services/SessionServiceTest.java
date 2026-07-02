package com.openclassrooms.starterjwt.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.openclassrooms.starterjwt.exception.BadRequestException;
import com.openclassrooms.starterjwt.exception.NotFoundException;
import com.openclassrooms.starterjwt.models.Session;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.repository.SessionRepository;
import com.openclassrooms.starterjwt.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;

@ExtendWith(MockitoExtension.class)
@DisplayName("Session Service - Unit Tests")
public class SessionServiceTest {

    @Mock
    private SessionRepository sessionRepository;

    @Mock
    private UserRepository userRepository;

    private SessionService sessionService;

    @BeforeEach
    void setUp() {
        sessionService = new SessionService(sessionRepository, userRepository);
    }

    @Test
    void create_returns_saved() {
        Session session = new Session();
        session.setName("Yoga");
        when(sessionRepository.save(session)).thenReturn(session);

        Session saved = sessionService.create(session);

        assertThat(saved).isEqualTo(session);
    }

    @Test
    void getById_throws_when_missing() {
        when(sessionRepository.findById(anyLong())).thenReturn(java.util.Optional.empty());

        assertThatThrownBy(() -> sessionService.getById(1L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void participate_adds_user() {
        Session session = new Session();
        session.setId(1L);
        session.setUsers(new ArrayList<>());

        User user = new User("a@a.com", "Last", "First", "pwd", false);
        user.setId(2L);

        when(sessionRepository.findById(1L)).thenReturn(java.util.Optional.of(session));
        when(userRepository.findById(2L)).thenReturn(java.util.Optional.of(user));

        sessionService.participate(1L, 2L);

        verify(sessionRepository).save(session);
        assertThat(session.getUsers()).contains(user);
    }

    @Test
    void participate_throws_if_already() {
        Session session = new Session();
        session.setId(1L);
        User user = new User("a@a.com", "Last", "First", "pwd", false);
        user.setId(2L);
        session.setUsers(new ArrayList<>(Collections.singletonList(user)));

        when(sessionRepository.findById(1L)).thenReturn(java.util.Optional.of(session));
        when(userRepository.findById(2L)).thenReturn(java.util.Optional.of(user));

        assertThatThrownBy(() -> sessionService.participate(1L, 2L)).isInstanceOf(BadRequestException.class);
    }

    @Test
    void noLongerParticipate_throws_if_not_participating() {
        Session session = new Session();
        session.setId(1L);
        session.setUsers(new ArrayList<>());

        when(sessionRepository.findById(1L)).thenReturn(java.util.Optional.of(session));

        assertThatThrownBy(() -> sessionService.noLongerParticipate(1L, 2L)).isInstanceOf(BadRequestException.class);
    }
}

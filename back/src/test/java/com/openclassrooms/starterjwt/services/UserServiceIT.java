package com.openclassrooms.starterjwt.services;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import com.openclassrooms.starterjwt.AbstractIT;
import com.openclassrooms.starterjwt.exception.NotFoundException;

@ExtendWith(MockitoExtension.class)
@DisplayName("Service - IT")
public class UserServiceIT extends AbstractIT{

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository);
    }

    @Test
    @DisplayName("service.delete calls repository.deleteById")
    public void checkDelete_calls_repository() {
        doNothing().when(userRepository).deleteById(anyLong());

        userService.delete(1L);

        verify(userRepository).deleteById(1L);
    }
  
    // findById
    @Test
    @DisplayName("service.findById throws exception if user does not exists")
    public void checkFindById_throwsException() {
        when(userRepository.findById(anyLong())).thenReturn(null);

        assertThatThrownBy(() -> userService.findById(100L)).isInstanceOf(NotFoundException.class);
    }
  
    // findByEmail
    @Test
    @DisplayName("service.findByEmail throws exception if user does not exists")
    public void checkFindByEmail_throwsException() {
        when(userRepository.findByEmail(anyString())).thenReturn(null);

        assertThatThrownBy(() -> userService.findByEmail("test@yoga.com")).isInstanceOf(NotFoundException.class);
    }
  
}

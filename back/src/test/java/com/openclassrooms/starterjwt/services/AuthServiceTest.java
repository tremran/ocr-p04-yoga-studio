package com.openclassrooms.starterjwt.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import com.openclassrooms.starterjwt.security.services.UserDetailsImpl;

public class AuthServiceTest {

    @Test
    void checkCanDeleteUser_allows_when_same() {
        AuthService authService = new AuthService();

        UserDetailsImpl ud = UserDetailsImpl.builder().id(1L).username("a@a.com").password("p").firstName("F").lastName("L").admin(false).build();
        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(ud);

        SecurityContext ctx = mock(SecurityContext.class);
        when(ctx.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(ctx);

        assertThat(authService.checkCanDeleteUser("a@a.com")).isTrue();
    }

    @Test
    void checkCanDeleteUser_denies_when_different() {
        AuthService authService = new AuthService();

        UserDetailsImpl ud = UserDetailsImpl.builder().id(1L).username("x@x.com").password("p").firstName("F").lastName("L").admin(false).build();
        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(ud);

        SecurityContext ctx = mock(SecurityContext.class);
        when(ctx.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(ctx);

        assertThatThrownBy(() -> authService.checkCanDeleteUser("a@a.com")).isInstanceOf(AuthorizationDeniedException.class);
    }
}

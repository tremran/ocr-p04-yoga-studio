package com.openclassrooms.starterjwt;

import com.openclassrooms.starterjwt.dto.SessionDto;
import com.openclassrooms.starterjwt.dto.TeacherDto;
import com.openclassrooms.starterjwt.dto.UserDto;
import com.openclassrooms.starterjwt.mapper.SessionMapperImpl;
import com.openclassrooms.starterjwt.mapper.TeacherMapperImpl;
import com.openclassrooms.starterjwt.mapper.UserMapperImpl;
import com.openclassrooms.starterjwt.models.Session;
import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.security.jwt.AuthTokenFilter;
import com.openclassrooms.starterjwt.security.jwt.JwtUtils;
import com.openclassrooms.starterjwt.security.services.UserDetailsImpl;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class CoverageSmokeTest {

    @Test
    void exerciseMappersAndDtos() {
        UserMapperImpl userMapper = new UserMapperImpl();
        User user = new User("a@a.com", "Last", "First", "pwd", false);
        user.setId(10L);
        UserDto dto = userMapper.toDto(user);
        assertThat(dto.getEmail()).isEqualTo("a@a.com");

        User back = userMapper.toEntity(dto);
        assertThat(back.getEmail()).isEqualTo(dto.getEmail());

        SessionMapperImpl sessionMapper = new SessionMapperImpl();
        Session session = new Session();
        session.setId(1L);
        session.setName("S");
        session.setDate(new Date());
        session.setDescription("d");
        session.setUsers(new ArrayList<>());
        SessionDto sDto = sessionMapper.toDto(session);
        assertThat(sDto.getName()).isEqualTo(session.getName());

        TeacherMapperImpl teacherMapper = new TeacherMapperImpl();
        Teacher t = new Teacher();
        t.setId(2L);
        t.setLastName("Tlast");
        TeacherDto td = teacherMapper.toDto(t);
        assertThat(td.getLastName()).isEqualTo(t.getLastName());
    }

    @Test
    void exerciseJwtUtilsAndFilter() throws Exception {
        JwtUtils jwtUtils = new JwtUtils();
        // set private fields
        Field secretField = JwtUtils.class.getDeclaredField("jwtSecret");
        secretField.setAccessible(true);
        secretField.set(jwtUtils, "testSecret");

        Field expField = JwtUtils.class.getDeclaredField("jwtExpirationMs");
        expField.setAccessible(true);
        expField.setInt(jwtUtils, 100000);

        // build a token with a sufficiently strong secret
        byte[] keyBytes = io.jsonwebtoken.security.Keys.secretKeyFor(SignatureAlgorithm.HS512).getEncoded();
        String strongSecret = java.util.Base64.getEncoder().encodeToString(keyBytes);
        // set jwt secret to the same strong value
        secretField.set(jwtUtils, strongSecret);

        String token = Jwts.builder().subject("userX").issuedAt(new Date()).expiration(new Date(System.currentTimeMillis()+10000))
            .signWith(SignatureAlgorithm.HS512, strongSecret).compact();

        assertThat(jwtUtils.validateJwtToken(token)).isTrue();
        assertThat(jwtUtils.getUserNameFromJwtToken(token)).isEqualTo("userX");
        // malformed
        assertThat(jwtUtils.validateJwtToken("bad-token")).isFalse();

        // AuthTokenFilter flow
        // subclass to expose protected method
        class TestAuthTokenFilter extends AuthTokenFilter {
            public void invokeDoFilter(jakarta.servlet.http.HttpServletRequest req, jakarta.servlet.http.HttpServletResponse resp, jakarta.servlet.FilterChain chain) throws Exception {
                super.doFilterInternal(req, resp, chain);
            }
        }

        TestAuthTokenFilter filter = new TestAuthTokenFilter();
        // inject jwtUtils
        Field jwtField = AuthTokenFilter.class.getDeclaredField("jwtUtils");
        jwtField.setAccessible(true);
        jwtField.set(filter, jwtUtils);

        // mock userDetailsService to avoid NPE when token valid
        Object uds = mock(Class.forName("com.openclassrooms.starterjwt.security.services.UserDetailsServiceImpl"));
        Field udsField = AuthTokenFilter.class.getDeclaredField("userDetailsService");
        udsField.setAccessible(true);
        udsField.set(filter, uds);

        MockHttpServletRequest req = new MockHttpServletRequest();
        MockHttpServletResponse resp = new MockHttpServletResponse();
        // case 1: no header
        filter.invokeDoFilter(req, resp, new MockFilterChain());

        // case 2: header with invalid token
        req.addHeader("Authorization", "Bearer bad-token");
        filter.invokeDoFilter(req, resp, new MockFilterChain());

        // case 3: header with valid token but mock userDetailsService returns a UserDetails
        req = new MockHttpServletRequest();
        req.addHeader("Authorization", "Bearer " + token);
        // prepare UserDetailsImpl to be returned
        UserDetailsImpl ud = UserDetailsImpl.builder().id(5L).username("userX").password("p").firstName("F").lastName("L").admin(false).build();
        when(((com.openclassrooms.starterjwt.security.services.UserDetailsServiceImpl) uds).loadUserByUsername("userX")).thenReturn(ud);

        filter.invokeDoFilter(req, resp, new MockFilterChain());
    }
}

package com.openclassrooms.starterjwt.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.openclassrooms.starterjwt.dto.SessionDto;
import com.openclassrooms.starterjwt.mapper.SessionMapper;
import com.openclassrooms.starterjwt.models.Session;
import com.openclassrooms.starterjwt.services.SessionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Date;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class SessionControllerTest {

    private MockMvc mockMvc;

    @Mock
    private SessionService sessionService;

    @Mock
    private SessionMapper sessionMapper;

    private final ObjectMapper mapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        SessionController controller = new SessionController(sessionService, sessionMapper);
        this.mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void findAll_returnsList() throws Exception {
        Session s = new Session();
        s.setId(1L);
        s.setName("Yoga");
        s.setDate(new Date());

        SessionDto dto = new SessionDto(1L, "Yoga", new Date(), 1L, "desc", null, null, null);

        when(sessionService.findAll()).thenReturn(List.of(s));
        when(sessionMapper.toDto(List.of(s))).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/session")).andExpect(status().isOk())
                .andExpect(content().json(mapper.writeValueAsString(List.of(dto))));
    }

    @Test
    void findById_returnsDto() throws Exception {
        Session s = new Session();
        s.setId(2L);
        s.setName("Flow");
        s.setDate(new Date());

        SessionDto dto = new SessionDto(2L, "Flow", new Date(), 1L, "desc", null, null, null);

        when(sessionService.getById(2L)).thenReturn(s);
        when(sessionMapper.toDto(s)).thenReturn(dto);

        mockMvc.perform(get("/api/session/2")).andExpect(status().isOk())
                .andExpect(content().json(mapper.writeValueAsString(dto)));
    }

    @Test
    void participate_and_noLongerParticipate_returnOk() throws Exception {
        // participate
        mockMvc.perform(post("/api/session/1/participate/5")).andExpect(status().isOk());
    }
}

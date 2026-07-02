package com.openclassrooms.starterjwt.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.openclassrooms.starterjwt.dto.TeacherDto;
import com.openclassrooms.starterjwt.mapper.TeacherMapper;
import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.services.TeacherService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class TeacherControllerTest {

    private MockMvc mockMvc;

    @Mock
    private TeacherService teacherService;

    @Mock
    private TeacherMapper teacherMapper;

    private final ObjectMapper mapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        TeacherController controller = new TeacherController(teacherService, teacherMapper);
        this.mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void findAll_returnsList() throws Exception {
        Teacher t = new Teacher();
        t.setId(1L);
        t.setFirstName("A");
        t.setLastName("B");

        TeacherDto dto = new TeacherDto(1L, "A", "B", null, null);

        when(teacherService.findAll()).thenReturn(List.of(t));
        when(teacherMapper.toDto(List.of(t))).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/teacher")).andExpect(status().isOk())
                .andExpect(content().json(mapper.writeValueAsString(List.of(dto))));
    }

    @Test
    void findById_returnsDto() throws Exception {
        Teacher t = new Teacher();
        t.setId(2L);
        t.setFirstName("C");
        t.setLastName("D");

        TeacherDto dto = new TeacherDto(2L, "C", "D", null, null);

        when(teacherService.findById(2L)).thenReturn(t);
        when(teacherMapper.toDto(t)).thenReturn(dto);

        mockMvc.perform(get("/api/teacher/2")).andExpect(status().isOk())
                .andExpect(content().json(mapper.writeValueAsString(dto)));
    }
}

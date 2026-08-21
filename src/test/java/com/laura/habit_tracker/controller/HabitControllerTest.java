package com.laura.habit_tracker.controller;

import com.laura.habit_tracker.dto.HabitRequest;
import com.laura.habit_tracker.dto.HabitResponse;
import com.laura.habit_tracker.exception.HabitNotFoundException;
import com.laura.habit_tracker.service.HabitService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration;
import java.time.LocalDateTime;
import com.laura.habit_tracker.security.JwtService;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.security.core.userdetails.UserDetailsService;

@WebMvcTest(
    controllers = HabitController.class,
    excludeAutoConfiguration = SecurityAutoConfiguration.class
)
@AutoConfigureMockMvc(addFilters = false)
class HabitControllerTest {
  @Autowired
  MockMvc mockMvc;

  @MockitoBean
  HabitService habitService;

  @MockitoBean
  private JwtService jwtService;

  @MockitoBean
  private UserDetailsService userDetailsService;

  @Test
  void getById_whenExists_returns200() throws Exception {
    HabitResponse response = new HabitResponse(1L, "Water", "Drink 2L", 30,
        LocalDateTime.now());

    when(habitService.findUserHabitById(1L)).thenReturn(response);

    mockMvc.perform(get("/api/habits/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value( "Water"));
  }
  @Test
  void getById_whenNotExists_returns404() throws Exception {
    when(habitService.findUserHabitById(99L)).thenThrow(new HabitNotFoundException(99L));

    mockMvc.perform(get("/api/habits/99"))
        .andExpect(status().isNotFound());
  }

  @Test
  void create_withValidBody_returns201() throws Exception {
    HabitResponse response = new HabitResponse(
        1L,
        "Water",
        "Drink 2L",
        30,
        LocalDateTime.now()
    );

    when(habitService.create(any(HabitRequest.class)))
        .thenReturn(response);

    mockMvc.perform(post("/api/habits")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "name": "Water",
                  "description": "Drink 2L",
                  "target": 30
                }
                """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.name").value("Water"));
  }
}

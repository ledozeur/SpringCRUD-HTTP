package com.aston.userservice.controller;

import com.aston.userservice.assembler.UserModelAssembler;
import com.aston.userservice.dto.UserRequestDto;
import com.aston.userservice.dto.UserResponseDto;
import com.aston.userservice.exception.GlobalExceptionHandler;
import com.aston.userservice.exception.UserNotFoundException;
import com.aston.userservice.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = UserController.class)
@Import({GlobalExceptionHandler.class, UserModelAssembler.class})
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    private UserResponseDto sampleResponse() {
        return new UserResponseDto(1L, "Иван", "ivan@example.com", 25,
                LocalDateTime.of(2024, 1, 1, 12, 0));
    }

    @Test
    void findAllReturnsUsers() throws Exception {
        when(userService.findAll()).thenReturn(List.of(sampleResponse()));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.users[0].id").value(1))
                .andExpect(jsonPath("$._embedded.users[0].name").value("Иван"))
                .andExpect(jsonPath("$._embedded.users[0].email").value("ivan@example.com"))
                .andExpect(jsonPath("$._embedded.users[0]._links.self.href").value(endsWith("/api/users/1")))
                .andExpect(jsonPath("$._links.self.href").value(endsWith("/api/users")));
    }

    @Test
    void findByIdReturnsUser() throws Exception {
        when(userService.findById(1L)).thenReturn(sampleResponse());

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Иван"))
                .andExpect(jsonPath("$._links.self.href").value(endsWith("/api/users/1")))
                .andExpect(jsonPath("$._links.users.href").value(endsWith("/api/users")))
                .andExpect(jsonPath("$._links.update.href").value(endsWith("/api/users/1")))
                .andExpect(jsonPath("$._links.delete.href").value(endsWith("/api/users/1")));
    }

    @Test
    void findByIdNotFound() throws Exception {
        when(userService.findById(99L)).thenThrow(new UserNotFoundException(99L));

        mockMvc.perform(get("/api/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void createUserReturns201() throws Exception {
        UserRequestDto request = new UserRequestDto();
        request.setName("Иван");
        request.setEmail("ivan@example.com");
        request.setAge(25);

        when(userService.create(any(UserRequestDto.class))).thenReturn(sampleResponse());

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$._links.self.href").value(endsWith("/api/users/1")));

        verify(userService).create(any(UserRequestDto.class));
    }

    @Test
    void createUserValidationFails() throws Exception {
        UserRequestDto request = new UserRequestDto();
        request.setName("");
        request.setEmail("bad");
        request.setAge(-1);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateUser() throws Exception {
        UserRequestDto request = new UserRequestDto();
        request.setName("Новое");
        request.setEmail("new@example.com");
        request.setAge(30);

        UserResponseDto updated = new UserResponseDto(1L, "Новое", "new@example.com", 30,
                LocalDateTime.of(2024, 1, 1, 12, 0));
        when(userService.update(eq(1L), any(UserRequestDto.class))).thenReturn(updated);

        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Новое"))
                .andExpect(jsonPath("$._links.self.href").value(endsWith("/api/users/1")));
    }

    @Test
    void deleteUser() throws Exception {
        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNoContent());

        verify(userService).delete(1L);
    }

    @Test
    void deleteUserNotFound() throws Exception {
        doThrow(new UserNotFoundException(1L)).when(userService).delete(1L);

        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNotFound());
    }
}
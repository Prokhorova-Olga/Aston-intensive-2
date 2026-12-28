package aston_intensiv.user_service.controller;

import aston_intensiv.user_service.dto.UserCreateRequest;
import aston_intensiv.user_service.dto.UserCreateResponse;
import aston_intensiv.user_service.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private UserService userService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("POST /api/users - создаёт пользователя и возвращает 201")
    void shouldCreateUser_whenValidRequest() throws Exception {
        UserCreateRequest request = new UserCreateRequest();
        request.setName("Ivan");
        request.setEmail("ivan@mail.ru");
        request.setAge(20);

        UserCreateResponse response = new UserCreateResponse();
        response.setId(1L);
        response.setName("Ivan");
        response.setEmail("ivan@mail.ru");
        response.setAge(20);
        response.setCreatedAt(LocalDateTime.of(2026, 12, 20, 12, 0));

        when(userService.createUser(any(UserCreateRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Ivan"))
                .andExpect(jsonPath("$.email").value("ivan@mail.ru"))
                .andExpect(jsonPath("$.age").value(20));

        verify(userService).createUser(any(UserCreateRequest.class));
    }

    @Test
    @DisplayName("GET /api/users/{id} - возвращает пользователя, если найден по id")
    void shouldReturnUser_whenFoundById() throws Exception {
        UserCreateResponse response = new UserCreateResponse();
        response.setId(1L);
        response.setName("Ivan");
        response.setEmail("ivan@mail.ru");
        response.setAge(20);
        response.setCreatedAt(LocalDateTime.of(2026, 12, 20, 12, 0));

        when(userService.getUserById(1L)).thenReturn(Optional.of(response));

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Ivan"));

        verify(userService).getUserById(1L);
    }

    @Test
    @DisplayName("GET /api/users/{id} - возвращает 400, если пользователь не найден")
    void shouldReturnBadRequest_whenUserNotFound() throws Exception {
        when(userService.getUserById(111L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/users/111"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());

        verify(userService).getUserById(111L);
    }

    @Test
    @DisplayName("GET /api/users - возвращает список всех пользователей")
    void shouldReturnAllUsers() throws Exception {
        UserCreateResponse user1 = new UserCreateResponse();
        user1.setId(1L);
        user1.setName("Ivan");
        user1.setEmail("ivan@mail.ru");
        user1.setAge(20);

        UserCreateResponse user2 = new UserCreateResponse();
        user2.setId(2L);
        user2.setName("Petr");
        user2.setEmail("petr@mail.ru");
        user2.setAge(25);

        when(userService.getAllUsers()).thenReturn(List.of(user1, user2));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Ivan"))
                .andExpect(jsonPath("$[1].name").value("Petr"));

        verify(userService).getAllUsers();
    }

    @Test
    @DisplayName("PUT /api/users/{id} - обновляет пользователя  по id")
    void shouldUpdateUser_whenValidRequest() throws Exception {
        UserCreateRequest request = new UserCreateRequest();
        request.setName("Ivan Updated");
        request.setEmail("ivan.new@mail.ru");
        request.setAge(21);

        UserCreateResponse updated = new UserCreateResponse();
        updated.setId(1L);
        updated.setName("Ivan Updated");
        updated.setEmail("ivan.new@mail.ru");
        updated.setAge(21);
        updated.setCreatedAt(LocalDateTime.of(2026, 12, 20, 12, 0));

        when(userService.updateUser(eq(1L), any(UserCreateRequest.class))).thenReturn(updated);

        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ivan Updated"))
                .andExpect(jsonPath("$.age").value(21));

        verify(userService).updateUser(eq(1L), any(UserCreateRequest.class));
    }

    @Test
    @DisplayName("DELETE /api/users/{id} - удаляет пользователя и возвращает 204")
    void shouldDeleteUser() throws Exception {
        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNoContent());

        verify(userService).deleteUser(1L);
    }
}

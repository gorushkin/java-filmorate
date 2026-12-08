package ru.yandex.practicum.filmorate.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import ru.yandex.practicum.filmorate.dto.UserDTO;
import ru.yandex.practicum.filmorate.dto.UserUpdateDTO;
import ru.yandex.practicum.filmorate.model.User;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class UserControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateUser() throws Exception {
        UserDTO dto = new UserDTO(
                "qwe@rty.com",
                "qwerty",
                "Ivan",
                LocalDate.of(2014, 11, 7)
        );

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(dto.name()))
                .andExpect(jsonPath("$.email").value(dto.email()))
                .andExpect(jsonPath("$.login").value(dto.login()))
                .andExpect(jsonPath("$.birthday").value(dto.birthday().toString()))
                .andExpect(jsonPath("$.id").isNumber());
    }

    @Test
    void shouldRejectCreateWithEmptyBody() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid request body"));
    }

    @Test
    void shouldRejectUpdateWithEmptyBody() throws Exception {
        mockMvc.perform(put("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid request body"));
    }

    @Test
    void shouldThrowValidationErrorWhenEmailIsEmpty() throws Exception {
        UserDTO dto = new UserDTO("", "qwerty", "Ivan", LocalDate.of(2014, 11, 7));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldThrowValidationErrorWhenLoginIsEmpty() throws Exception {
        UserDTO dto = new UserDTO("qwe@rty.com", "", "Ivan", LocalDate.of(2014, 11, 7));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldThrowValidationErrorWhenBirthdayIsInFuture() throws Exception {
        UserDTO dto = new UserDTO("qwe@rty.com", "qwerty", "Ivan", LocalDate.now().plusDays(1));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldThrowValidationErrorWhenEmailIsInvalid() throws Exception {
        UserDTO dto = new UserDTO("qwerty.com", "qwerty", "Ivan", LocalDate.of(2014, 11, 7));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldUpdateUser() throws Exception {
        UserDTO original = new UserDTO("qwe@rty.com", "qwerty", "Ivan", LocalDate.of(2014, 11, 7));
        User created = createUser(original);
        UserUpdateDTO updated = new UserUpdateDTO(created.getId(), "new@example.com", "newlogin", "Petr", LocalDate.of(2000, 1, 1));

        mockMvc.perform(put("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(created.getId()))
                .andExpect(jsonPath("$.email").value(updated.email()))
                .andExpect(jsonPath("$.login").value(updated.login()))
                .andExpect(jsonPath("$.name").value(updated.name()))
                .andExpect(jsonPath("$.birthday").value(updated.birthday().toString()));
    }

    @Test
    void shouldRejectUpdateWithSpacesInLogin() throws Exception {
        User created = createUser(new UserDTO("user@example.com", "login", "Name", LocalDate.of(2000, 1, 1)));
        UserUpdateDTO update = new UserUpdateDTO(created.getId(), "user@example.com", "invalid login",
                "Changed", LocalDate.of(2000, 1, 1));

        mockMvc.perform(put("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0].field").value("login"));

        mockMvc.perform(get("/users"))
                .andExpect(jsonPath("$[0].login").value("login"));
    }

    @Test
    void shouldRejectUpdateWithUnknownId() throws Exception {
        UserUpdateDTO dto = new UserUpdateDTO(9999L, "user@example.com", "login", "Name", LocalDate.of(2000, 1, 1));

        mockMvc.perform(put("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectUpdateWithoutId() throws Exception {
        UserUpdateDTO dto = new UserUpdateDTO(null, "user@example.com", "login", "Name", LocalDate.of(2000, 1, 1));

        mockMvc.perform(put("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0].field").value("id"));
    }

    @Test
    void shouldGetUsers() throws Exception {
        UserDTO dto = new UserDTO("qwe@rty.com", "qwerty", "Ivan", LocalDate.of(2014, 11, 7));
        User created = createUser(dto);

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(created.getId()))
                .andExpect(jsonPath("$[0].email").value(dto.email()))
                .andExpect(jsonPath("$[0].login").value(dto.login()));
    }

    private User createUser(UserDTO dto) throws Exception {
        MvcResult result = mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andReturn();

        return objectMapper.readValue(result.getResponse().getContentAsString(), User.class);
    }
}

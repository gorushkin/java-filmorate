package ru.yandex.practicum.filmorate.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import ru.yandex.practicum.filmorate.dto.FilmDTO;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import com.fasterxml.jackson.databind.ObjectMapper;
import ru.yandex.practicum.filmorate.model.Film;

@WebMvcTest(FilmController.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class FilmControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateFilm() throws Exception {
        FilmDTO dto = new FilmDTO(
                "Interstellar",
                "Science fiction",
                LocalDate.of(2014, 11, 7),
                169
        );

        mockMvc.perform(post("/films")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(dto.name()))
                .andExpect(jsonPath("$.duration").value(dto.duration()))
                .andExpect(jsonPath("$.id").isNumber());
    }

    @Test
    void shouldThrowValidationErrorWhenNameIsEmpty() throws Exception {
        FilmDTO dto = new FilmDTO(
                "",
                "Science fiction",
                LocalDate.of(2014, 11, 7),
                169
        );

        mockMvc.perform(post("/films")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldThrowValidationErrorWhenDurationIsNegative() throws Exception {
        FilmDTO dto = new FilmDTO(
                "Interstellar",
                "Science fiction",
                LocalDate.of(2014, 11, 7),
                -169
        );

        mockMvc.perform(post("/films")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldThrowValidationErrorWhenDescriptionIsTooLong() throws Exception {
        String longDescription = "x".repeat(201);

        FilmDTO dto = new FilmDTO(
                "Interstellar",
                longDescription,
                LocalDate.of(2014, 11, 7),
                169
        );

        mockMvc.perform(post("/films")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldUpdateFilm() throws Exception {
        FilmDTO original = new FilmDTO(
                "Interstellar",
                "Science fiction",
                LocalDate.of(2014, 11, 7),
                169
        );

        Film created = createFilm(original);

        FilmDTO updated = new FilmDTO(
                "Interstellar Updated",
                "Updated description",
                LocalDate.of(2014, 11, 7),
                180
        );

        mockMvc.perform(put("/films/{id}", created.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(updated.name()))
                .andExpect(jsonPath("$.duration").value(updated.duration()));
    }

    @Test
    void shouldGetFilms() throws Exception {
        FilmDTO dto = new FilmDTO(
                "Interstellar",
                "Science fiction",
                LocalDate.of(2014, 11, 7),
                169
        );

        Film film = createFilm(dto);

        mockMvc.perform(get("/films"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(film.getId()))
                .andExpect(jsonPath("$[0].name").value(dto.name()));
    }

    private Film createFilm(FilmDTO dto) throws Exception {
        MvcResult result = mockMvc.perform(post("/films")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andReturn();

       return objectMapper.readValue(
                result.getResponse().getContentAsString(),
                Film.class
        );
    }
}
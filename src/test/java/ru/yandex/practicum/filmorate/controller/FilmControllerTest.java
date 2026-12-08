package ru.yandex.practicum.filmorate.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import ru.yandex.practicum.filmorate.dto.FilmDTO;
import ru.yandex.practicum.filmorate.dto.FilmUpdateDTO;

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
    void shouldRejectCreateWithEmptyBody() throws Exception {
        mockMvc.perform(post("/films")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid request body"));
    }

    @Test
    void shouldRejectUpdateWithEmptyBody() throws Exception {
        mockMvc.perform(put("/films")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid request body"));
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

        FilmUpdateDTO updated = new FilmUpdateDTO(
                created.getId(),
                "Interstellar Updated",
                "Updated description",
                LocalDate.of(2014, 11, 7),
                180
        );

        mockMvc.perform(put("/films")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(created.getId()))
                .andExpect(jsonPath("$.name").value(updated.name()))
                .andExpect(jsonPath("$.duration").value(updated.duration()));
    }

    @Test
    void shouldRejectUpdateWithReleaseDateBeforeCinemaExisted() throws Exception {
        Film created = createFilm(new FilmDTO("Film", "Description", LocalDate.of(2000, 1, 1), 100));
        FilmUpdateDTO update = new FilmUpdateDTO(created.getId(), "Changed", "Description",
                LocalDate.of(1895, 12, 27), 100);

        mockMvc.perform(put("/films")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0].field").value("releaseDate"));

        mockMvc.perform(get("/films"))
                .andExpect(jsonPath("$[0].name").value("Film"));
    }

    @Test
    void shouldRejectUpdateWithUnknownId() throws Exception {
        FilmUpdateDTO dto = new FilmUpdateDTO(9999L, "Film", "Description", LocalDate.of(2000, 1, 1), 100);

        mockMvc.perform(put("/films")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectUpdateWithoutId() throws Exception {
        FilmUpdateDTO dto = new FilmUpdateDTO(null, "Film", "Description", LocalDate.of(2000, 1, 1), 100);

        mockMvc.perform(put("/films")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0].field").value("id"));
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

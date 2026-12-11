package ru.yandex.practicum.filmorate.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import ru.yandex.practicum.filmorate.dto.FilmDTO;
import ru.yandex.practicum.filmorate.dto.FilmUpdateDTO;
import ru.yandex.practicum.filmorate.dto.UserDTO;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.User;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class FilmControllerTest {
    private final FilmDTO dto = new FilmDTO(
            "Interstellar",
            "Science fiction",
            LocalDate.of(2014, 11, 7),
            169
    );

    UserDTO user1DTO = new UserDTO("1e@we.ru",
            "1login",
            "name",
            LocalDate.now()
    );

    UserDTO user2DTO = new UserDTO("2e@we.ru",
            "2login",
            "name",
            LocalDate.now()
    );

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateFilm() throws Exception {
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
        Film film = createFilm(dto);

        mockMvc.perform(get("/films"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(film.getId()))
                .andExpect(jsonPath("$[0].name").value(dto.name()));
    }

    @Test
    void shouldAddAndRemoveLike() throws Exception {
        Film film = createFilm(dto);
        User user1 = createUser(user1DTO);
        User user2 = createUser(user2DTO);

        mockMvc.perform(put("/films/{filmId}/like/{userId}", film.getId(), user1.getId()))
                .andExpect(status().isOk());

        mockMvc.perform(put("/films/{filmId}/like/{userId}", film.getId(), user2.getId()))
                .andExpect(status().isOk());

        var result1 = mockMvc.perform(get("/films/{filmId}", film.getId())).andExpect(status().isOk()).andReturn();

        var parsedResult1 = objectMapper.readValue(result1.getResponse().getContentAsString(), Film.class);

        Assertions.assertTrue(parsedResult1.isLiked(user1.getId()));
        Assertions.assertTrue(parsedResult1.isLiked(user2.getId()));

        mockMvc.perform(delete("/films/{filmId}/like/{userId}", film.getId(), user1.getId()))
                .andExpect(status().isOk());

        var result2 = mockMvc.perform(get("/films/{filmId}", film.getId())).andExpect(status().isOk()).andReturn();

        var parsedResult2 = objectMapper.readValue(result2.getResponse().getContentAsString(), Film.class);

        Assertions.assertFalse(parsedResult2.isLiked(user1.getId()));
        Assertions.assertTrue(parsedResult2.isLiked(user2.getId()));
    }

    @Test
    void shouldReturnTheMostPopularFilmsWithQuery() throws Exception {
        int size = 15;
        int limit = 5;

        for (int i = 0; i < size; i++) {
            createFilm(dto);
        }

        mockMvc.perform(get("/films/popular?count={count}", limit))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(limit));
    }

    @Test
    void shouldReturnTheMostPopularFilmsWithoutQuery() throws Exception {
        int size = 15;
        int limit = 10;

        for (int i = 0; i < size; i++) {
            createFilm(dto);
        }

        mockMvc.perform(get("/films/popular"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(limit));
    }

    @Test
    void shouldOrderPopularFilmsByLikes() throws Exception {
        Film film1 = createFilm(dto);
        Film film2 = createFilm(dto);
        Film film3 = createFilm(dto);

        User user1 = createUser(user1DTO);
        User user2 = createUser(user2DTO);

        mockMvc.perform(put("/films/{filmId}/like/{userId}", film1.getId(), user1.getId()))
                .andExpect(status().isOk());

        mockMvc.perform(put("/films/{filmId}/like/{userId}", film2.getId(), user1.getId()))
                .andExpect(status().isOk());

        mockMvc.perform(put("/films/{filmId}/like/{userId}", film2.getId(), user2.getId()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/films/popular?count=1000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(film2.getId()))
                .andExpect(jsonPath("$[1].id").value(film1.getId()))
                .andExpect(jsonPath("$[2].id").value(film3.getId()));
    }

    @Test
    void shouldHandleNegativeCountProperly() throws Exception {
        mockMvc.perform(get("/films/popular?count=-1000"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid request parameter: count"))
                .andExpect(jsonPath("$.details[0].field").value("count"));
    }

    @Test
    void shouldRejectNonNumericCount() throws Exception {
        mockMvc.perform(get("/films/popular?count=abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid request parameter: count"))
                .andExpect(jsonPath("$.details[0].field").value("count"));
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

    private User createUser(UserDTO dto) throws Exception {
        MvcResult result = mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andReturn();

        return objectMapper.readValue(
                result.getResponse().getContentAsString(),
                User.class
        );
    }
}

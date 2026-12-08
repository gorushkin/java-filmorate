package ru.yandex.practicum.filmorate.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.dto.FilmDTO;
import ru.yandex.practicum.filmorate.dto.FilmUpdateDTO;
import ru.yandex.practicum.filmorate.exception.EntityType;
import ru.yandex.practicum.filmorate.exception.NotFoundEntityException;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.validator.FilmValidator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/films")
public class FilmController {
    private final Map<Long, Film> films = new HashMap<>();

    private Film getFilm(Long id) {
        if  (!films.containsKey(id)) {
            throw new NotFoundEntityException(EntityType.FILM, id);
        }

        return films.get(id);
    }

    private long getNextId() {
        long currentMaxId = films.keySet()
                .stream()
                .mapToLong(id -> id)
                .max()
                .orElse(0);
        return ++currentMaxId;
    }

    @PostMapping
    public Film addFilm(@Valid @RequestBody FilmDTO dto) {
        FilmValidator.validate(dto.name(), dto.description(), dto.releaseDate(), dto.duration());
        Film film = Film.of(getNextId(),
                dto.name(),
                dto.description(),
                dto.releaseDate(),
                dto.duration());

        films.put(film.getId(), film);

        log.info("Film added: {}", film);

        return film;
    }

    @PutMapping
    public Film updateFilm(@Valid @RequestBody FilmUpdateDTO dto) {
        Film film = getFilm(dto.id());

        FilmValidator.validate(dto.name(), dto.description(), dto.releaseDate(), dto.duration());
        film.updateFilm(dto.name(), dto.description(), dto.releaseDate(), dto.duration());

        log.info("Film updated: {}", film);

        return film;
    }

    @GetMapping
    public List<Film> getFilms() {
        log.info("Getting all films");
        return new ArrayList<>(films.values());
    }
}

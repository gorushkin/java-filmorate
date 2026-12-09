package ru.yandex.practicum.filmorate.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.dto.FilmDTO;
import ru.yandex.practicum.filmorate.dto.FilmUpdateDTO;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.storage.InMemoryFilmStorage;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/films")
@RequiredArgsConstructor
public class FilmController {
    final InMemoryFilmStorage filmStorage;

    @GetMapping("/{filmId}")
    public Film getFilm(@PathVariable Long filmId) {
        log.info("Getting film with id: {}", filmId);
        return filmStorage.getFilm(filmId);
    }

    @PostMapping
    public Film addFilm(@Valid @RequestBody FilmDTO dto) {
        Film film = filmStorage.addFilm(dto);
        log.info("Film added: {}", film);
        return film;
    }

    @PutMapping
    public Film updateFilm(@Valid @RequestBody FilmUpdateDTO dto) {
        Film film = filmStorage.updateFilm(dto);
        log.info("Film updated: {}", film);
        return film;
    }

    @GetMapping
    public List<Film> getFilms() {
        log.info("Getting all films");
        return filmStorage.getFilms();
    }
}

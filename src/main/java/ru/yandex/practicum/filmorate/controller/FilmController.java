package ru.yandex.practicum.filmorate.controller;

import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.dto.CreateFilmDTO;
import ru.yandex.practicum.filmorate.dto.UpdateFilmDTO;
import ru.yandex.practicum.filmorate.exception.NotFoundEntityException;
import ru.yandex.practicum.filmorate.model.Film;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/films")
public class FilmController {
    private final Map<Long, Film> films = new HashMap<>();

    private Film getFilm(Long id) {
        if  (!films.containsKey(id)) {
            throw new NotFoundEntityException("Film not found");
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
    public Film addFilm(@RequestBody CreateFilmDTO dto) {
        Film film = Film.of(getNextId(),
                dto.name(),
                dto.description(),
                dto.releaseDate(),
                dto.duration());

        films.put(film.getId(), film);

        return film;
    }

    @PutMapping
    public Film updateFilm(@RequestBody UpdateFilmDTO dto) {
        Film film = getFilm(dto.id());

        film.updateFilm(dto.name(), dto.description(), dto.releaseDate(), dto.duration());

        return films.put(film.getId(), film);
    }

    @GetMapping
    public List<Film> getFilms() {
        return new ArrayList<>(films.values());
    }
}

package ru.yandex.practicum.filmorate.storage;

import org.springframework.stereotype.Component;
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

@Component
public class InMemoryFilmStorage implements FilmStorage {
    private final Map<Long, Film> films = new HashMap<>();

    @Override
    public Film getFilm(long id) {
        if (!films.containsKey(id)) {
            throw new NotFoundEntityException(EntityType.FILM, id);
        }

        return films.get(id);
    }

    @Override
    public List<Film> getFilms() {
        return new ArrayList<>(films.values());
    }

    @Override
    public Film addFilm(FilmDTO dto) {
        FilmValidator.validate(dto.name(), dto.description(), dto.releaseDate(), dto.duration());

        Film film = Film.of(getNextId(), dto.name(), dto.description(), dto.releaseDate(), dto.duration());

        films.put(film.getId(), film);

        return film;
    }

    @Override
    public Film updateFilm(FilmUpdateDTO dto) {
        Film film = getFilm(dto.id());

        FilmValidator.validate(dto.name(), dto.description(), dto.releaseDate(), dto.duration());

        film.updateFilm(dto.name(), dto.description(), dto.releaseDate(), dto.duration());

        return film;
    }

    private long getNextId() {
        long currentMaxId = films.keySet().stream().mapToLong(id -> id).max().orElse(0);
        return ++currentMaxId;
    }
}

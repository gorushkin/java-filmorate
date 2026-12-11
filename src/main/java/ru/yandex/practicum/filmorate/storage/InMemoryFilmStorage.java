package ru.yandex.practicum.filmorate.storage;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.dto.FilmDTO;
import ru.yandex.practicum.filmorate.dto.FilmUpdateDTO;
import ru.yandex.practicum.filmorate.model.Film;

import java.util.*;

@Component
public class InMemoryFilmStorage implements FilmStorage {
    private final Map<Long, Film> films = new HashMap<>();

    @Override
    public Optional<Film> getFilmById(long id) {
        return Optional.ofNullable(films.get(id));
    }

    @Override
    public List<Film> getAllFilms() {
        return new ArrayList<>(films.values());
    }

    @Override
    public Film addFilm(FilmDTO dto) {
        Film film = Film.of(getNextId(), dto.name(), dto.description(), dto.releaseDate(), dto.duration());
        films.put(film.getId(), film);
        return film;
    }

    @Override
    public Film updateFilm(Film film, FilmUpdateDTO dto) {
        film.updateFilm(dto.name(), dto.description(), dto.releaseDate(), dto.duration());
        return film;
    }

    @Override
    public void deleteFilmById(long id) {
        films.remove(id);
    }

    private long getNextId() {
        long currentMaxId = films.keySet().stream().mapToLong(id -> id).max().orElse(0);
        return ++currentMaxId;
    }
}

package ru.yandex.practicum.filmorate.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.dto.FilmDTO;
import ru.yandex.practicum.filmorate.dto.FilmUpdateDTO;
import ru.yandex.practicum.filmorate.exception.EntityType;
import ru.yandex.practicum.filmorate.exception.FieldError;
import ru.yandex.practicum.filmorate.exception.NotFoundEntityException;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.FilmStorage;
import ru.yandex.practicum.filmorate.validator.FilmValidator;

import java.util.List;

@Service
public class FilmService {
    private final FilmStorage filmStorage;
    private final UserService userService;

    @Autowired
    public FilmService(FilmStorage filmStorage, UserService userService) {
        this.filmStorage = filmStorage;
        this.userService = userService;
    }

    public Film getFilmById(Long filmId) {
        var film = filmStorage.getFilmById(filmId);

        if (film.isEmpty()) {
            throw new NotFoundEntityException(EntityType.FILM, filmId);
        }

        return film.get();
    }

    public Film addFilm(FilmDTO dto) {
        FilmValidator.validate(dto.name(), dto.description(), dto.releaseDate(), dto.duration());
        return filmStorage.addFilm(dto);
    }

    public Film updateFilm(FilmUpdateDTO dto) {
        FilmValidator.validate(dto.name(), dto.description(), dto.releaseDate(), dto.duration());
        Film film = getFilmById(dto.id());
        filmStorage.updateFilm(film, dto);
        return film;
    }

    public List<Film> getAllFilms() {
        return filmStorage.getAllFilms();
    }

    public void addLike(Long filmId, Long userId) {
        Film film = getFilmById(filmId);
        User user = userService.getUserById(userId);
        film.addLike(user.getId());
    }

    public void removeLike(Long filmId, Long userId) {
        Film film = getFilmById(filmId);
        User user = userService.getUserById(userId);
        film.removeLike(user.getId());
    }

    public List<Film> getMostPopularFilms(int count) {
        if (count < 0) {
            throw new ValidationException(
                    List.of(new FieldError("count", "count must not be negative")),
                    "Invalid request parameter: count"
            );
        }

        return filmStorage.getAllFilms().stream().sorted().limit(count).toList();
    }
}

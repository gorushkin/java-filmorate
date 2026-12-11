package ru.yandex.practicum.filmorate.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.dto.FilmDTO;
import ru.yandex.practicum.filmorate.dto.FilmUpdateDTO;
import ru.yandex.practicum.filmorate.exception.EntityType;
import ru.yandex.practicum.filmorate.exception.NotFoundEntityException;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.storage.FilmStorage;
import ru.yandex.practicum.filmorate.validator.FilmValidator;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FilmService {
    final FilmStorage filmStorage;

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

}

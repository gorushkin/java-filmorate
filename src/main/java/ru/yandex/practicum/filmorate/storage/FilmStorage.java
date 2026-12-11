package ru.yandex.practicum.filmorate.storage;

import ru.yandex.practicum.filmorate.dto.FilmDTO;
import ru.yandex.practicum.filmorate.dto.FilmUpdateDTO;
import ru.yandex.practicum.filmorate.model.Film;

import java.util.List;
import java.util.Optional;

public interface FilmStorage {
    Optional<Film> getFilmById(long id);

    List<Film> getAllFilms();

    Film addFilm(FilmDTO dto);

    Film updateFilm(Film film, FilmUpdateDTO dto);

    void deleteFilmById(long id);
}

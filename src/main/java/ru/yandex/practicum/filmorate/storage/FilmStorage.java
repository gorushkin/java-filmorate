package ru.yandex.practicum.filmorate.storage;

import ru.yandex.practicum.filmorate.dto.FilmDTO;
import ru.yandex.practicum.filmorate.dto.FilmUpdateDTO;
import ru.yandex.practicum.filmorate.model.Film;

import java.util.List;

public interface FilmStorage {
    Film getFilm(long id);

    List<Film> getFilms();

    Film addFilm(FilmDTO dto);

    Film updateFilm(FilmUpdateDTO dto);
}

package ru.yandex.practicum.filmorate.storage;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.filmorate.dto.FilmDTO;
import ru.yandex.practicum.filmorate.model.Film;

import java.time.LocalDate;
import java.util.List;

public class InMemoryFilmStorageTest {
    final FilmDTO dto = new FilmDTO("name", "description", LocalDate.of(2003, 6, 3), 15);

    @Test
    void userCreateEmptyStorage() {
        InMemoryFilmStorage inMemoryFilmStorage = new InMemoryFilmStorage();
        List<Film> films = inMemoryFilmStorage.getAllFilms();
        Assertions.assertTrue(films.isEmpty());
    }

    @Test
    void shouldAddFilm() {
        InMemoryFilmStorage inMemoryFilmStorage = new InMemoryFilmStorage();
        Film film = inMemoryFilmStorage.addFilm(dto);
        List<Film> films = inMemoryFilmStorage.getAllFilms();
        Assertions.assertFalse(films.isEmpty());
        Assertions.assertTrue(films.contains(film));
    }

    @Test
    void shouldAddFilms() {
        InMemoryFilmStorage inMemoryFilmStorage = new InMemoryFilmStorage();
        Film film1 = inMemoryFilmStorage.addFilm(dto);
        Film film2 = inMemoryFilmStorage.addFilm(dto);
        List<Film> films = inMemoryFilmStorage.getAllFilms();
        Assertions.assertFalse(films.isEmpty());
        Assertions.assertTrue(films.contains(film1));
        Assertions.assertTrue(films.contains(film2));
    }

    @Test
    void shouldDeleteFilmById() {
        InMemoryFilmStorage inMemoryFilmStorage = new InMemoryFilmStorage();
        Film film1 = inMemoryFilmStorage.addFilm(dto);
        Film film2 = inMemoryFilmStorage.addFilm(dto);

        List<Film> filmsBeforeDeleting = inMemoryFilmStorage.getAllFilms();
        Assertions.assertTrue(filmsBeforeDeleting.contains(film1));
        Assertions.assertTrue(filmsBeforeDeleting.contains(film2));

        inMemoryFilmStorage.deleteFilmById(film1.getId());
        List<Film> filmsAfterDeleting = inMemoryFilmStorage.getAllFilms();

        Assertions.assertFalse(filmsAfterDeleting.contains(film1));
        Assertions.assertTrue(filmsAfterDeleting.contains(film2));

    }
}

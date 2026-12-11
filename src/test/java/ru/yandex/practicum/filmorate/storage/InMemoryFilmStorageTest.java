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
    public void userCreateEmptyStorage() {
        InMemoryFilmStorage inMemoryFilmStorage = new InMemoryFilmStorage();
        List<Film> films = inMemoryFilmStorage.getAllFilms();
        Assertions.assertTrue(films.isEmpty());
    }

    @Test
    public void shouldAddFilm() {
        InMemoryFilmStorage inMemoryFilmStorage = new InMemoryFilmStorage();
        Film film = inMemoryFilmStorage.addFilm(dto);
        List<Film> films = inMemoryFilmStorage.getAllFilms();
        Assertions.assertFalse(films.isEmpty());
        Assertions.assertTrue(films.contains(film));
    }

    @Test
    public void shouldAddFilms() {
        InMemoryFilmStorage inMemoryFilmStorage = new InMemoryFilmStorage();
        Film film1 = inMemoryFilmStorage.addFilm(dto);
        Film film2 = inMemoryFilmStorage.addFilm(dto);
        List<Film> films = inMemoryFilmStorage.getAllFilms();
        Assertions.assertFalse(films.isEmpty());
        Assertions.assertTrue(films.contains(film1));
        Assertions.assertTrue(films.contains(film2));
    }
}

package ru.yandex.practicum.filmorate.model;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

public class FilmTest {
    private final Long id = 1L;
    private final String name = "name";
    private final String description = "description";
    private final LocalDate releaseDate = LocalDate.now();
    private final int duration = 3;

    private Film getFilm() {
        return Film.of(id, name, description, releaseDate, duration);
    }

    private Film getFilm(long id) {
        return Film.of(id, name, description, releaseDate, duration);
    }

    @Test
    public void shouldCreateFilm() {
        Film film = Film.of(id, name, description, releaseDate, duration);
        Assertions.assertEquals(film.getId(), id);
        Assertions.assertEquals(film.getName(), name);
        Assertions.assertEquals(film.getDescription(), description);
        Assertions.assertEquals(film.getReleaseDate(), releaseDate);
        Assertions.assertEquals(film.getDuration(), duration);
    }

    @Test
    public void shouldUpdateFilm() {
        Film film = getFilm();

        String newName = "newName";
        String newDescription = "newDescription";

        film.updateFilm(newName, newDescription, releaseDate, duration);
        Assertions.assertEquals(newName, film.getName());
        Assertions.assertEquals(newDescription, film.getDescription());
        Assertions.assertEquals(film.getReleaseDate(), releaseDate);
        Assertions.assertEquals(film.getId(), id);
    }

    @Test
    public void shouldAddLikeToFilm() {
        Film film = getFilm();
        long userId = 1L;

        Assertions.assertFalse(film.isLiked(userId));
        film.addLike(userId);

        Assertions.assertTrue(film.isLiked(userId));
    }

    @Test
    public void shouldRemoveLikeToFilm() {
        Film film = getFilm();
        long userId1 = 1L;
        long userId2 = 2L;

        film.addLike(userId1);
        film.addLike(userId2);

        Assertions.assertTrue(film.isLiked(userId1));
        Assertions.assertTrue(film.isLiked(userId2));

        film.removeLike(userId1);

        Assertions.assertFalse(film.isLiked(userId1));
        Assertions.assertTrue(film.isLiked(userId2));
    }

    @Test
    void shouldCompareFilms() {
        Film film1 = getFilm(1);
        Film film2 = getFilm(2);

        long user1Id = 1L;
        long user2Id = 2L;
        long user3Id = 3L;
        long user4Id = 4L;

        Assertions.assertEquals(-1, film1.compareTo(film2));

        film2.addLike(user1Id);
        Assertions.assertEquals(1, film1.compareTo(film2));

        film1.addLike(user1Id);
        Assertions.assertEquals(-1, film1.compareTo(film2));

        film2.addLike(user2Id);
        film2.addLike(user2Id);
        Assertions.assertEquals(1, film1.compareTo(film2));

        film1.addLike(user3Id);
        film1.addLike(user4Id);
        Assertions.assertEquals(-1, film1.compareTo(film2));

    }
}

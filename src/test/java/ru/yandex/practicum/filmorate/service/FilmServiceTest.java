package ru.yandex.practicum.filmorate.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.filmorate.dto.FilmDTO;
import ru.yandex.practicum.filmorate.dto.FilmUpdateDTO;
import ru.yandex.practicum.filmorate.exception.NotFoundEntityException;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.FilmStorage;
import ru.yandex.practicum.filmorate.storage.InMemoryFilmStorage;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class FilmServiceTest {
    UserService userService = mock(UserService.class);

    private FilmDTO getFilmDTO() {
        return getFilmDTO(0);
    }

    private FilmDTO getFilmDTO(int index) {
        return new FilmDTO(index + "_name",
                index + "_description",
                LocalDate.now(), 15);
    }

    private void getAndAddFilms(int count, FilmService filmService) {
        for (int i = 1; i <= count; i++) {
            filmService.addFilm(getFilmDTO(i));
        }
    }

    private FilmService getFilmService() {
        FilmStorage filmStorage = new InMemoryFilmStorage();
        return new FilmService(filmStorage, userService);
    }

    @Test
    void shouldReturnEmptyListWhenFilmsIsEmpty() {
        FilmService filmService = getFilmService();

        List<Film> films = filmService.getAllFilms();

        Assertions.assertTrue(films.isEmpty());
    }

    @Test
    void shouldAddFilm() {
        FilmService filmService = getFilmService();

        FilmDTO filmDTO = getFilmDTO();

        Film film = filmService.addFilm(filmDTO);

        Assertions.assertNotNull(film);
        Assertions.assertEquals(filmDTO.name(), film.getName());
        Assertions.assertEquals(filmDTO.description(), film.getDescription());
        Assertions.assertEquals(filmDTO.releaseDate(), film.getReleaseDate());
        Assertions.assertEquals(filmDTO.duration(), film.getDuration());
    }

    @Test
    void shouldUpdateFilm() {
        FilmService filmService = getFilmService();

        Film initialfilm = filmService.addFilm(getFilmDTO());
        String newName = "new name";
        String newDescription = "new description";

        Long initialId = initialfilm.getId();
        LocalDate initialReleaseDate = initialfilm.getReleaseDate();
        int initialDuration = initialfilm.getDuration();

        FilmUpdateDTO updateDTO = new FilmUpdateDTO(initialfilm.getId(),
                newName,
                newDescription,
                initialfilm.getReleaseDate(),
                initialfilm.getDuration());

        Film updatedFilm = filmService.updateFilm(updateDTO);

        Assertions.assertNotNull(updatedFilm);
        Assertions.assertEquals(newName, updatedFilm.getName());
        Assertions.assertEquals(newDescription, updatedFilm.getDescription());
        Assertions.assertEquals(initialReleaseDate, updatedFilm.getReleaseDate());
        Assertions.assertEquals(initialDuration, updatedFilm.getDuration());
        Assertions.assertEquals(initialId, updatedFilm.getId());
    }

    @Test
    void shouldReturnFilmByIdWhenFilmIsPresent() {
        FilmService filmService = getFilmService();

        FilmDTO filmDTO = getFilmDTO();

        Film film = filmService.addFilm(filmDTO);

        Long filmId = film.getId();

        Film retrievedFilm = filmService.getFilmById(film.getId());
        Assertions.assertNotNull(retrievedFilm);
        Assertions.assertEquals(filmDTO.name(), retrievedFilm.getName());
        Assertions.assertEquals(filmDTO.description(), retrievedFilm.getDescription());
        Assertions.assertEquals(filmDTO.releaseDate(), retrievedFilm.getReleaseDate());
        Assertions.assertEquals(filmDTO.duration(), retrievedFilm.getDuration());
        Assertions.assertEquals(filmId, retrievedFilm.getId());
    }

    @Test
    void shouldThrowNotFoundErrorWhenFilmIsNotPresent() {
        FilmService filmService = getFilmService();

        assertThrows(NotFoundEntityException.class, () -> filmService.getFilmById(1L));
    }

    @Test
    void shouldThrowNotFoundErrorWhenUpdatingFilmIsNotExist() {
        FilmService filmService = getFilmService();
        FilmDTO filmDTO = getFilmDTO();

        FilmUpdateDTO updateDTO = new FilmUpdateDTO(1L,
                filmDTO.name(),
                filmDTO.description(),
                filmDTO.releaseDate(),
                filmDTO.duration());

        assertThrows(NotFoundEntityException.class, () -> filmService.updateFilm(updateDTO));
    }

    @Test
    void shouldAddLikeToFilm() {
        User user = getUser();

        FilmService filmService = getFilmService();
        FilmDTO filmDTO = getFilmDTO();

        Film film = filmService.addFilm(filmDTO);

        when(userService.getUserById(user.getId())).thenReturn(user);

        filmService.addLike(film.getId(), user.getId());

        Film retrievedFilm = filmService.getFilmById(film.getId());

        Assertions.assertTrue(retrievedFilm.isLiked(user.getId()));
    }

    @Test
    void shouldRemoveLikeFromFilm() {
        User user1 = getUser(1);
        User user2 = getUser(2);

        FilmService filmService = getFilmService();
        FilmDTO filmDTO = getFilmDTO();

        Film film = filmService.addFilm(filmDTO);

        when(userService.getUserById(user1.getId())).thenReturn(user1);
        when(userService.getUserById(user2.getId())).thenReturn(user2);

        filmService.addLike(film.getId(), user1.getId());

        filmService.addLike(film.getId(), user2.getId());

        Film retrievedFilm1 = filmService.getFilmById(film.getId());

        Assertions.assertTrue(retrievedFilm1.isLiked(user1.getId()));
        Assertions.assertTrue(retrievedFilm1.isLiked(user2.getId()));

        filmService.removeLike(film.getId(), user1.getId());

        Film retrievedFilm2 = filmService.getFilmById(film.getId());

        Assertions.assertFalse(retrievedFilm2.isLiked(user1.getId()));
        Assertions.assertTrue(retrievedFilm2.isLiked(user2.getId()));
    }

    @Test
    void shouldReturnMostPopularFilms() {
        FilmService filmService = getFilmService();

        int filmsCount = 15;
        int limit = 10;

        getAndAddFilms(filmsCount, filmService);
        List<Film> films = filmService.getAllFilms();

        Assertions.assertEquals(filmsCount, films.size());

        User user1 = getUser(1);
        User user2 = getUser(2);
        User user3 = getUser(3);

        Map<Long, User[]> filmIdToLikesCountMap = new HashMap<>();
        filmIdToLikesCountMap.put(1L, new User[]{});
        filmIdToLikesCountMap.put(2L, new User[]{user1, user2});
        filmIdToLikesCountMap.put(3L, new User[]{user1,});
        filmIdToLikesCountMap.put(4L, new User[]{user1, user2});
        filmIdToLikesCountMap.put(5L, new User[]{user1});
        filmIdToLikesCountMap.put(6L, new User[]{user1});
        filmIdToLikesCountMap.put(7L, new User[]{user1});
        filmIdToLikesCountMap.put(8L, new User[]{user1, user2});
        filmIdToLikesCountMap.put(9L, new User[]{user1, user2});
        filmIdToLikesCountMap.put(10L, new User[]{user1, user2, user3});
        filmIdToLikesCountMap.put(11L, new User[]{});
        filmIdToLikesCountMap.put(12L, new User[]{user1});
        filmIdToLikesCountMap.put(13L, new User[]{user1, user2});
        filmIdToLikesCountMap.put(14L, new User[]{user1, user2});
        filmIdToLikesCountMap.put(15L, new User[]{user1, user2, user3});

        when(userService.getUserById(user1.getId())).thenReturn(user1);
        when(userService.getUserById(user2.getId())).thenReturn(user2);
        when(userService.getUserById(user3.getId())).thenReturn(user3);

        for (var item : filmIdToLikesCountMap.entrySet()) {
            long id = item.getKey();
            User[] users = item.getValue();

            for (var user : users) {
                filmService.addLike(id, user.getId());
            }
        }

        var order = filmIdToLikesCountMap.entrySet().stream().sorted((a, b) -> {
            long aId = a.getKey();
            long bId = b.getKey();

            var aLikesLength = a.getValue().length;
            var bLikesLength = b.getValue().length;

            if (aLikesLength == bLikesLength) {
                return Math.toIntExact(aId - bId);
            }

            return bLikesLength - aLikesLength;
        }).map(Map.Entry::getKey).limit(limit).toList();

        var mostPopularFilms = filmService.getMostPopularFilms(limit).stream().map(Film::getId).toList();

        Assertions.assertEquals(order, mostPopularFilms);
    }

    private User getUser() {
        return getUser(0);
    }

    private User getUser(int index) {
        return User.of(index, index + "name", index + "e@E.tu", index + "qwe", LocalDate.now());
    }
}

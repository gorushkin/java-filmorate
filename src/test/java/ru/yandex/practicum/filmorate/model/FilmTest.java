package ru.yandex.practicum.filmorate.model;

import lombok.Builder;
import lombok.Data;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.filmorate.exception.ValidationException;

import java.time.LocalDate;

public class FilmTest {

    TestCase[] testCases = {
            new TestCase("shouldFailToCreateFilmWithEmptyName", TestCaseData.builder().name("").build()),
            new TestCase("shouldFailToCreateFilmWithLongDescription", TestCaseData.builder().description("x".repeat(201)).build()),
            new TestCase("shouldFailToCreateFilmWithDeteBefore1895", TestCaseData.builder().releaseDate(LocalDate.of(1895, 12, 27)).build()),
            new TestCase("shouldFailToCreateFilmUnPositiveDuration", TestCaseData.builder().duration(0).build()),
    };

    @Test
    public void shouldCreateFilm() {
        TestCaseData data = TestCaseData.builder().build();

        Film film = Film.of(data.id, data.name, data.description, data.releaseDate, data.duration);
        Assertions.assertNotNull(film);
        Assertions.assertEquals(data.id, film.getId());
        Assertions.assertEquals(data.name, film.getName());
        Assertions.assertEquals(data.description, film.getDescription());
        Assertions.assertEquals(data.releaseDate, film.getReleaseDate());
        Assertions.assertEquals(data.duration, film.getDuration());
    }

    @Test
    public void shouldAcceptBoundaryValues() {
        Film film = Film.of(1, "Film", "x".repeat(200), LocalDate.of(1895, 12, 28), 1);

        Assertions.assertEquals(200, film.getDescription().length());
    }

    @Test
    public void shouldFailCreationFilm() {
        for (TestCase testCase : testCases) {
            TestCaseData data = testCase.data;

            Assertions.assertThrows(
                    ValidationException.class,
                    () -> Film.of(data.id, data.name, data.description, data.releaseDate, data.duration),
                    testCase.name()
            );
        }
    }

    @Test
    public void shouldUpdateFilm() {
        TestCaseData data = TestCaseData.builder().build();
        Film film = Film.of(data.id, data.name, data.description, data.releaseDate, data.duration);

        String newName = "newName";
        String newDescription = "newDescription";
        LocalDate newReleaseDate = LocalDate.now();
        int newDuration = 2;

        film.updateFilm(newName, newDescription, newReleaseDate, newDuration);

        Assertions.assertEquals(newName, film.getName());
        Assertions.assertEquals(newDescription, film.getDescription());
        Assertions.assertEquals(newReleaseDate, film.getReleaseDate());
        Assertions.assertEquals(newDuration, film.getDuration());
    }

    @Test
    public void shouldFailUpdatingFilm() {
        TestCaseData initFilmData = TestCaseData.builder().build();
        Film film = Film.of(initFilmData.id, initFilmData.name, initFilmData.description, initFilmData.releaseDate, initFilmData.duration);

        for (TestCase testCase : testCases) {
            TestCaseData data = testCase.data;

            Assertions.assertThrows(
                    ValidationException.class,
                    () -> film.updateFilm(data.name, data.description, data.releaseDate, data.duration),
                    testCase.name()
            );
        }
    }

    @Data
    @Builder
    private static class TestCaseData {
        @Builder.Default
        long id = 15;

        @Builder.Default
        String name = "name";

        @Builder.Default
        String description = "description";

        @Builder.Default
        LocalDate releaseDate = LocalDate.of(2006, 6, 3);

        @Builder.Default
        int duration = 15;
    }

    record TestCase(String name, TestCaseData data) {
    }
}

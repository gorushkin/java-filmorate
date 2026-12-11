package ru.yandex.practicum.filmorate.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Data
@AllArgsConstructor()
public class Film implements Comparable<Film> {
    private long id;
    private String name;
    private String description;
    private LocalDate releaseDate;
    private int duration;
    private Set<Long> likes;

    public static Film of(long id, String name, String description, LocalDate releaseDate, int duration) {
        return new Film(id, name, description, releaseDate, duration, new HashSet<>());
    }

    public void updateFilm(String name, String description, LocalDate releaseDate, int duration) {
        setName(name);
        setDescription(description);
        setDuration(duration);
        setReleaseDate(releaseDate);
    }

    public void addLike(Long userId) {
        likes.add(userId);
    }

    public void removeLike(Long userId) {
        likes.remove(userId);
    }

    public boolean isLiked(Long userId) {
        return likes.contains(userId);
    }

    private int getLikesCount() {
        return likes.size();
    }

    @Override
    public int compareTo(Film other) {
        int result = Integer.compare(other.getLikesCount(), getLikesCount());

        return result != 0
                ? result
                : Long.compare(id, other.getId());

    }
}

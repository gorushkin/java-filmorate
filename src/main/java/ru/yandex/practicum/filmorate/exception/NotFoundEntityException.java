package ru.yandex.practicum.filmorate.exception;

public class NotFoundEntityException extends BaseException {
    public NotFoundEntityException(EntityType entity, long id) {
        super(String.format("Entity %s with id %s not found",entity, id));
    }
}

package ru.mirea.tenderplatform.exception;

// Исключение возникает, когда запрашиваемая сущность не найдена.
public class EntityNotFoundException extends RuntimeException {

    public EntityNotFoundException(String message) {
        super(message);
    }
}

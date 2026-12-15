package ru.mirea.tenderplatform.exception;

// Исключение возникает при нарушении бизнес-правил приложения.
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}

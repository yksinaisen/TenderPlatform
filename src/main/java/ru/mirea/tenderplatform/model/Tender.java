package ru.mirea.tenderplatform.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Tender implements Displayable {

    // Уникальный идентификатор тендера
    private Long id;

    // Название тендера
    private String title;

    // Подробное описание тендера
    private String description;

    // Начальная цена тендера
    private BigDecimal initialPrice;

    // Категория тендера
    private String category;

    // Крайний срок подачи заявок
    private LocalDateTime deadline;

    // Текущий статус тендера
    private TenderStatus status;

    // Идентификатор заказчика
    private Long customerId;

    // Дата и время создания тендера
    private LocalDateTime createdAt;

    // Конструктор без параметров
    public Tender() {
    }

    // Полный конструктор
    public Tender(
            Long id,
            String title,
            String description,
            BigDecimal initialPrice,
            String category,
            LocalDateTime deadline,
            TenderStatus status,
            Long customerId,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.initialPrice = initialPrice;
        this.category = category;
        this.deadline = deadline;
        this.status = status;
        this.customerId = customerId;
        this.createdAt = createdAt;
    }

    // Геттеры

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getInitialPrice() {
        return initialPrice;
    }

    public String getCategory() {
        return category;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public TenderStatus getStatus() {
        return status;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Сеттеры

    public void setId(Long id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setInitialPrice(BigDecimal initialPrice) {
        this.initialPrice = initialPrice;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setDeadline(LocalDateTime deadline) {
        this.deadline = deadline;
    }

    public void setStatus(TenderStatus status) {
        this.status = status;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // Метод интерфейса Displayable
    @Override
    public String getDisplayInfo() {
        return "Тендер №" + id
                + " | Название: " + title
                + " | Цена: " + initialPrice
                + " | Категория: " + category
                + " | Статус: " + status;
    }

    // Текстовое представление объекта
    @Override
    public String toString() {
        return "Tender{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", initialPrice=" + initialPrice +
                ", category='" + category + '\'' +
                ", deadline=" + deadline +
                ", status=" + status +
                ", customerId=" + customerId +
                ", createdAt=" + createdAt +
                '}';
    }
}
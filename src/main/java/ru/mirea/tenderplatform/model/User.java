package ru.mirea.tenderplatform.model;

import java.time.LocalDateTime;

public class User implements Displayable {

    // Уникальный идентификатор пользователя
    private Long id;

    // ФИО пользователя
    private String fullName;

    // Электронная почта
    private String email;
    // Номер телефона
    private String phone;

    // Название компании
    private String companyName;

    // Роль пользователя
    private UserRole role;

    // Дата и время регистрации
    private LocalDateTime createdAt;

    // Конструктор без параметров
    public User() {
    }

    // Полный конструктор
    public User(
            Long id,
            String fullName,
            String email,
            String phone,
            String companyName,
            UserRole role,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.companyName = companyName;
        this.role = role;
        this.createdAt = createdAt;
    }

    // Геттеры

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getCompanyName() {
        return companyName;
    }

    public UserRole getRole() {
        return role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Сеттеры

    public void setId(Long id) {
        this.id = id;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // Метод интерфейса Displayable
    @Override
    public String getDisplayInfo() {
        return "Пользователь: " + fullName
                + " | Email: " + email
                + " | Компания: " + companyName
                + " | Роль: " + role;
    }

    // Переопределение стандартного метода toString()
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", companyName='" + companyName + '\'' +
                ", role=" + role +
                ", createdAt=" + createdAt +
                '}';
    }
}
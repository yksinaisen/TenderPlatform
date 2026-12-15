package ru.mirea.tenderplatform.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Класс описывает заявку участника на участие в тендере.
public class TenderApplication implements Displayable {

    private Long id;
    private Long tenderId;
    private Long participantId;
    private BigDecimal proposalPrice;
    private String message;
    private ApplicationStatus status;
    private LocalDateTime createdAt;

    // Конструктор без параметров.
    public TenderApplication() {
    }

    // Конструктор для создания заявки с заполненными данными.
    public TenderApplication(
            Long id,
            Long tenderId,
            Long participantId,
            BigDecimal proposalPrice,
            String message,
            ApplicationStatus status,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.tenderId = tenderId;
        this.participantId = participantId;
        this.proposalPrice = proposalPrice;
        this.message = message;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTenderId() {
        return tenderId;
    }

    public void setTenderId(Long tenderId) {
        this.tenderId = tenderId;
    }

    public Long getParticipantId() {
        return participantId;
    }

    public void setParticipantId(Long participantId) {
        this.participantId = participantId;
    }

    public BigDecimal getProposalPrice() {
        return proposalPrice;
    }

    public void setProposalPrice(BigDecimal proposalPrice) {
        this.proposalPrice = proposalPrice;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // Возвращает информацию о заявке для отображения в консоли.
    @Override
    public String getDisplayInfo() {
        return "Заявка №" + id +
                ", тендер №" + tenderId +
                ", участник №" + participantId +
                ", цена: " + proposalPrice +
                ", статус: " + status;
    }

    @Override
    public String toString() {
        return getDisplayInfo();
    }
}

package tech.tokorayane.transferservice.query.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import tech.tokorayane.transferservice.common.enums.TransferStatus;
import tech.tokorayane.transferservice.common.enums.TransferType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "transfers")
public class TransferView {
    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID beneficiaryId;

    @Column(nullable = false)
    private String sourceRib;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private LocalDateTime date;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransferType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransferStatus status;

    protected TransferView() {
    }

    public TransferView(UUID id, UUID beneficiaryId, String sourceRib, BigDecimal amount,
                        String description, LocalDateTime date, TransferType type, TransferStatus status) {
        this.id = id;
        this.beneficiaryId = beneficiaryId;
        this.sourceRib = sourceRib;
        this.amount = amount;
        this.description = description;
        this.date = date;
        this.type = type;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public UUID getBeneficiaryId() {
        return beneficiaryId;
    }

    public String getSourceRib() {
        return sourceRib;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public TransferType getType() {
        return type;
    }

    public TransferStatus getStatus() {
        return status;
    }

    public void setStatus(TransferStatus status) {
        this.status = status;
    }
}
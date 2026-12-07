package tech.tokorayane.transferservice.command.events;

import tech.tokorayane.transferservice.common.enums.TransferStatus;
import tech.tokorayane.transferservice.common.enums.TransferType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record TransferCreatedEvent(
        UUID id,
        UUID beneficiaryId,
        String sourceRib,
        BigDecimal amount,
        String description,
        LocalDateTime date,
        TransferType type,
        TransferStatus status
) {
}
package tech.tokorayane.transferservice.common.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import tech.tokorayane.transferservice.common.enums.TransferType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record CreateTransferRequest(
        @NotNull UUID beneficiaryId,
        @NotBlank String sourceRib,
        @NotNull @DecimalMin(value = "100", inclusive = false) BigDecimal amount,
        @NotBlank String description,
        @NotNull LocalDateTime date,
        @NotNull TransferType type
) {
}
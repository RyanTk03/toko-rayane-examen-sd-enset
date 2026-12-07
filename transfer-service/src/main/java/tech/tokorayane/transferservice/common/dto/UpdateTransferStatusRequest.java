package tech.tokorayane.transferservice.common.dto;

import jakarta.validation.constraints.NotNull;
import tech.tokorayane.transferservice.common.enums.TransferStatus;

public record UpdateTransferStatusRequest(@NotNull TransferStatus status) {
}
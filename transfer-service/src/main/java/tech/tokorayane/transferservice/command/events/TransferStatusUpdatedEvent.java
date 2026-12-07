package tech.tokorayane.transferservice.command.events;

import tech.tokorayane.transferservice.common.enums.TransferStatus;

import java.util.UUID;

public record TransferStatusUpdatedEvent(UUID id, TransferStatus status) {
}
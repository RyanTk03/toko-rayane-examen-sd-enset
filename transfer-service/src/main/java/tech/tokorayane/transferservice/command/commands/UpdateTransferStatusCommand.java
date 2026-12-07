package tech.tokorayane.transferservice.command.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;
import tech.tokorayane.transferservice.common.enums.TransferStatus;

import java.util.UUID;

public record UpdateTransferStatusCommand(
        @TargetAggregateIdentifier UUID id,
        TransferStatus status
) {
}
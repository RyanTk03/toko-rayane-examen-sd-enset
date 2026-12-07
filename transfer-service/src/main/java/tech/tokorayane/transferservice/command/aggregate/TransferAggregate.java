package tech.tokorayane.transferservice.command.aggregate;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import org.axonframework.eventsourcing.EventSourcingHandler;
import tech.tokorayane.transferservice.command.commands.CreateTransferCommand;
import tech.tokorayane.transferservice.command.commands.UpdateTransferStatusCommand;
import tech.tokorayane.transferservice.command.events.TransferCreatedEvent;
import tech.tokorayane.transferservice.command.events.TransferStatusUpdatedEvent;
import tech.tokorayane.transferservice.common.enums.TransferStatus;
import tech.tokorayane.transferservice.common.exception.InvalidTransferException;
import tech.tokorayane.transferservice.common.exception.TransferStatusConflictException;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

@Aggregate
public class TransferAggregate {
    private static final BigDecimal MINIMUM_AMOUNT = new BigDecimal("100");
    private static final BigDecimal SIMULATED_SOURCE_BALANCE = new BigDecimal("10000");

    @AggregateIdentifier
    private UUID id;
    private TransferStatus status;

    protected TransferAggregate() {
    }

    @CommandHandler
    public TransferAggregate(CreateTransferCommand command) {
        validate(command);
        if (!verifySourceBalance(command.sourceRib(), command.amount())) {
            throw new InvalidTransferException("Source account balance is insufficient");
        }

        AggregateLifecycle.apply(new TransferCreatedEvent(
                command.id(),
                command.beneficiaryId(),
                command.sourceRib(),
                command.amount(),
                command.description(),
                command.date(),
                command.type(),
                TransferStatus.PENDING
        ));
    }

    @CommandHandler
    public void handle(UpdateTransferStatusCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        Objects.requireNonNull(command.status(), "transfer status must not be null");
        if (status != TransferStatus.PENDING || command.status() == TransferStatus.PENDING) {
            throw new TransferStatusConflictException(
                    "Transfer status cannot change from " + status + " to " + command.status());
        }

        AggregateLifecycle.apply(new TransferStatusUpdatedEvent(id, command.status()));
    }

    @EventSourcingHandler
    public void on(TransferCreatedEvent event) {
        id = event.id();
        status = event.status();
    }

    @EventSourcingHandler
    public void on(TransferStatusUpdatedEvent event) {
        status = event.status();
    }

    private void validate(CreateTransferCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        Objects.requireNonNull(command.id(), "transfer id must not be null");
        Objects.requireNonNull(command.beneficiaryId(), "beneficiary id must not be null");
        if (command.sourceRib() == null || command.sourceRib().isBlank()) {
            throw new InvalidTransferException("Source RIB is required");
        }
        if (command.amount() == null || command.amount().compareTo(MINIMUM_AMOUNT) <= 0) {
            throw new InvalidTransferException("Transfer amount must be greater than 100 DH");
        }
        if (command.description() == null || command.description().isBlank()) {
            throw new InvalidTransferException("Transfer description is required");
        }
        Objects.requireNonNull(command.date(), "transfer date must not be null");
        Objects.requireNonNull(command.type(), "transfer type must not be null");
    }

    private boolean verifySourceBalance(String sourceRib, BigDecimal amount) {
        return sourceRib != null && !sourceRib.isBlank()
                && amount != null
                && SIMULATED_SOURCE_BALANCE.compareTo(amount) >= 0;
    }
}
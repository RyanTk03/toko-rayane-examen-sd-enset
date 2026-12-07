package tech.tokorayane.transferservice.command.aggregate;

import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tech.tokorayane.transferservice.command.commands.CreateTransferCommand;
import tech.tokorayane.transferservice.command.commands.UpdateTransferStatusCommand;
import tech.tokorayane.transferservice.command.events.TransferCreatedEvent;
import tech.tokorayane.transferservice.command.events.TransferStatusUpdatedEvent;
import tech.tokorayane.transferservice.common.enums.TransferStatus;
import tech.tokorayane.transferservice.common.enums.TransferType;
import tech.tokorayane.transferservice.common.exception.InvalidTransferException;
import tech.tokorayane.transferservice.common.exception.TransferStatusConflictException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

class TransferAggregateTest {
    private static final UUID TRANSFER_ID = UUID.fromString("d5434d69-0bb5-4c59-b9d9-800b895bb420");
    private static final UUID BENEFICIARY_ID = UUID.fromString("a6cadad9-10cf-40b5-ad74-c36736a67914");
    private static final LocalDateTime TRANSFER_DATE = LocalDateTime.of(2025, 3, 15, 10, 30);

    private AggregateTestFixture<TransferAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(TransferAggregate.class);
    }

    @Test
    void createsTransferWithValidAmount() {
        fixture.when(createCommand("250"))
                .expectSuccessfulHandlerExecution()
                .expectEvents(createdEvent("250"));
    }

    @Test
    void rejectsAmountEqualToMinimum() {
        fixture.when(createCommand("100"))
                .expectException(InvalidTransferException.class);
    }

    @Test
    void rejectsAmountBelowMinimum() {
        fixture.when(createCommand("99.99"))
                .expectException(InvalidTransferException.class);
    }

    @Test
    void acceptsAmountEqualToSimulatedBalance() {
        fixture.when(createCommand("10000"))
                .expectSuccessfulHandlerExecution()
                .expectEvents(createdEvent("10000"));
    }

    @Test
    void rejectsAmountAboveSimulatedBalance() {
        fixture.when(createCommand("10000.01"))
                .expectException(InvalidTransferException.class);
    }

    @Test
    void allowsPendingToExecuted() {
        assertPendingTransitionAllowed(TransferStatus.EXECUTED);
    }

    @Test
    void allowsPendingToRejected() {
        assertPendingTransitionAllowed(TransferStatus.REJECTED);
    }

    @Test
    void allowsPendingToCanceled() {
        assertPendingTransitionAllowed(TransferStatus.CANCELED);
    }

    @Test
    void rejectsExecutedToCanceled() {
        assertTransitionRejected(TransferStatus.EXECUTED, TransferStatus.CANCELED);
    }

    @Test
    void rejectsRejectedToExecuted() {
        assertTransitionRejected(TransferStatus.REJECTED, TransferStatus.EXECUTED);
    }

    @Test
    void rejectsCanceledToExecuted() {
        assertTransitionRejected(TransferStatus.CANCELED, TransferStatus.EXECUTED);
    }

    private void assertPendingTransitionAllowed(TransferStatus target) {
        fixture.given(createdEvent("250"))
                .when(new UpdateTransferStatusCommand(TRANSFER_ID, target))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new TransferStatusUpdatedEvent(TRANSFER_ID, target));
    }

    private void assertTransitionRejected(TransferStatus initial, TransferStatus target) {
        fixture.given(createdEvent("250", initial))
                .when(new UpdateTransferStatusCommand(TRANSFER_ID, target))
                .expectException(TransferStatusConflictException.class);
    }

    private CreateTransferCommand createCommand(String amount) {
        return new CreateTransferCommand(TRANSFER_ID, BENEFICIARY_ID, "RIB-123", new BigDecimal(amount),
                "Rent", TRANSFER_DATE, TransferType.NORMAL);
    }

    private TransferCreatedEvent createdEvent(String amount) {
        return createdEvent(amount, TransferStatus.PENDING);
    }

    private TransferCreatedEvent createdEvent(String amount, TransferStatus status) {
        return new TransferCreatedEvent(TRANSFER_ID, BENEFICIARY_ID, "RIB-123", new BigDecimal(amount),
                "Rent", TRANSFER_DATE, TransferType.NORMAL, status);
    }
}
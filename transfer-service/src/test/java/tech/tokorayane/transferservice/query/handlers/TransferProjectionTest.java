package tech.tokorayane.transferservice.query.handlers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import tech.tokorayane.transferservice.command.events.TransferCreatedEvent;
import tech.tokorayane.transferservice.command.events.TransferStatusUpdatedEvent;
import tech.tokorayane.transferservice.common.enums.TransferStatus;
import tech.tokorayane.transferservice.common.enums.TransferType;
import tech.tokorayane.transferservice.query.model.TransferView;
import tech.tokorayane.transferservice.query.queries.GetAllTransfersQuery;
import tech.tokorayane.transferservice.query.queries.GetTransferByIdQuery;
import tech.tokorayane.transferservice.query.repository.TransferRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class TransferProjectionTest {
    private static final UUID TRANSFER_ID = UUID.fromString("d5434d69-0bb5-4c59-b9d9-800b895bb420");
    private static final UUID BENEFICIARY_ID = UUID.fromString("a6cadad9-10cf-40b5-ad74-c36736a67914");
    private static final LocalDateTime TRANSFER_DATE = LocalDateTime.of(2025, 3, 15, 10, 30);

    @Autowired
    private TransferRepository repository;

    private TransferProjection projection;
    private TransferQueryHandler queryHandler;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        projection = new TransferProjection(repository);
        queryHandler = new TransferQueryHandler(repository);
    }

    @Test
    void createdEventPersistsTransferView() {
        projection.on(createdEvent());

        TransferView transfer = repository.findById(TRANSFER_ID).orElseThrow();
        assertThat(transfer.getBeneficiaryId()).isEqualTo(BENEFICIARY_ID);
        assertThat(transfer.getAmount()).isEqualByComparingTo("250.00");
        assertThat(transfer.getStatus()).isEqualTo(TransferStatus.PENDING);
    }

    @Test
    void statusUpdatedEventPersistsNewStatus() {
        projection.on(createdEvent());
        projection.on(new TransferStatusUpdatedEvent(TRANSFER_ID, TransferStatus.EXECUTED));

        assertThat(repository.findById(TRANSFER_ID).orElseThrow().getStatus())
                .isEqualTo(TransferStatus.EXECUTED);
    }

    @Test
    void queriesFindOneAndListPersistedTransfers() {
        projection.on(createdEvent());

        assertThat(queryHandler.handle(new GetTransferByIdQuery(TRANSFER_ID)))
                .get()
                .extracting(TransferView::getId)
                .isEqualTo(TRANSFER_ID);
        assertThat(queryHandler.handle(new GetAllTransfersQuery()))
                .extracting(TransferView::getId)
                .containsExactly(TRANSFER_ID);
    }

    private TransferCreatedEvent createdEvent() {
        return new TransferCreatedEvent(TRANSFER_ID, BENEFICIARY_ID, "RIB-123", new BigDecimal("250.00"),
                "Rent", TRANSFER_DATE, TransferType.NORMAL, TransferStatus.PENDING);
    }
}
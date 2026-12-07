package tech.tokorayane.transferservice.query.handlers;

import org.axonframework.eventhandling.EventHandler;
import org.axonframework.config.ProcessingGroup;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tech.tokorayane.transferservice.command.events.TransferCreatedEvent;
import tech.tokorayane.transferservice.command.events.TransferStatusUpdatedEvent;
import tech.tokorayane.transferservice.query.model.TransferView;
import tech.tokorayane.transferservice.query.repository.TransferRepository;

@Component
@ProcessingGroup("transfer-projection")
public class TransferProjection {
    private final TransferRepository repository;

    public TransferProjection(TransferRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    @Transactional
    public void on(TransferCreatedEvent event) {
        repository.save(new TransferView(
                event.id(), event.beneficiaryId(), event.sourceRib(), event.amount(),
                event.description(), event.date(), event.type(), event.status()));
    }

    @EventHandler
    @Transactional
    public void on(TransferStatusUpdatedEvent event) {
        TransferView transfer = repository.findById(event.id())
                .orElseThrow(() -> new IllegalStateException("Transfer view is missing for " + event.id()));
        transfer.setStatus(event.status());
        repository.save(transfer);
    }
}
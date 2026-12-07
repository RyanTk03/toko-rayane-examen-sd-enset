package tech.tokorayane.beneficiarymanagementservice.query.handlers;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import tech.tokorayane.beneficiarymanagementservice.command.events.BeneficiaryCreatedEvent;
import tech.tokorayane.beneficiarymanagementservice.command.events.BeneficiaryDeletedEvent;
import tech.tokorayane.beneficiarymanagementservice.command.events.BeneficiaryUpdatedEvent;
import tech.tokorayane.beneficiarymanagementservice.query.model.BeneficiaryView;
import tech.tokorayane.beneficiarymanagementservice.query.queries.GetAllBeneficiariesQuery;
import tech.tokorayane.beneficiarymanagementservice.query.queries.GetBeneficiaryByIdQuery;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class BeneficiaryProjection {
    private final ConcurrentMap<UUID, BeneficiaryView> beneficiaries = new ConcurrentHashMap<>();

    @EventListener
    public void on(BeneficiaryCreatedEvent event) {
        beneficiaries.put(event.id(), new BeneficiaryView(event.id(), event.name(), event.email(), event.personType()));
    }

    @EventListener
    public void on(BeneficiaryUpdatedEvent event) {
        beneficiaries.put(event.id(), new BeneficiaryView(event.id(), event.name(), event.email(), event.personType()));
    }

    @EventListener
    public void on(BeneficiaryDeletedEvent event) {
        beneficiaries.remove(event.id());
    }

    public List<BeneficiaryView> handle(GetAllBeneficiariesQuery query) {
        Objects.requireNonNull(query, "query must not be null");
        return beneficiaries.values().stream()
                .sorted(Comparator.comparing(BeneficiaryView::name).thenComparing(view -> view.id().toString()))
                .toList();
    }

    public Optional<BeneficiaryView> handle(GetBeneficiaryByIdQuery query) {
        Objects.requireNonNull(query, "query must not be null");
        Objects.requireNonNull(query.id(), "beneficiary id must not be null");
        return Optional.ofNullable(beneficiaries.get(query.id()));
    }
}
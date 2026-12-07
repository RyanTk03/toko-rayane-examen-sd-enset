package tech.tokorayane.beneficiarymanagementservice.command.aggregate;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import tech.tokorayane.beneficiarymanagementservice.command.commands.CreateBeneficiaryCommand;
import tech.tokorayane.beneficiarymanagementservice.command.commands.DeleteBeneficiaryCommand;
import tech.tokorayane.beneficiarymanagementservice.command.commands.UpdateBeneficiaryCommand;
import tech.tokorayane.beneficiarymanagementservice.command.events.BeneficiaryCreatedEvent;
import tech.tokorayane.beneficiarymanagementservice.command.events.BeneficiaryDeletedEvent;
import tech.tokorayane.beneficiarymanagementservice.command.events.BeneficiaryUpdatedEvent;
import tech.tokorayane.beneficiarymanagementservice.common.enums.PersonType;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;

@Component
public class BeneficiaryAggregate {
    private final Map<UUID, BeneficiaryState> beneficiaries = new HashMap<>();
    private final ApplicationEventPublisher eventPublisher;

    public BeneficiaryAggregate(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    public synchronized UUID handle(CreateBeneficiaryCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        validate(command.name(), command.email(), command.personType());

        UUID id = UUID.randomUUID();
        BeneficiaryState state = new BeneficiaryState(id, command.name(), command.email(), command.personType());
        beneficiaries.put(id, state);
        eventPublisher.publishEvent(new BeneficiaryCreatedEvent(id, state.name(), state.email(), state.personType()));
        return id;
    }

    public synchronized void handle(UpdateBeneficiaryCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        validate(command.name(), command.email(), command.personType());
        requireBeneficiary(command.id());

        BeneficiaryState updatedState = new BeneficiaryState(
                command.id(), command.name(), command.email(), command.personType());
        beneficiaries.put(command.id(), updatedState);
        eventPublisher.publishEvent(new BeneficiaryUpdatedEvent(
                updatedState.id(), updatedState.name(), updatedState.email(), updatedState.personType()));
    }

    public synchronized void handle(DeleteBeneficiaryCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        BeneficiaryState deletedState = requireBeneficiary(command.id());
        beneficiaries.remove(command.id());
        eventPublisher.publishEvent(new BeneficiaryDeletedEvent(deletedState.id()));
    }

    private BeneficiaryState requireBeneficiary(UUID id) {
        Objects.requireNonNull(id, "beneficiary id must not be null");
        BeneficiaryState state = beneficiaries.get(id);
        if (state == null) {
            throw new NoSuchElementException("Beneficiary " + id + " was not found");
        }
        return state;
    }

    private void validate(String name, String email, PersonType personType) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Beneficiary name is required");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Beneficiary email is required");
        }
        Objects.requireNonNull(personType, "person type must not be null");
    }

    private record BeneficiaryState(UUID id, String name, String email, PersonType personType) {
    }
}
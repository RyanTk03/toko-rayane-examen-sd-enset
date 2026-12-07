package tech.tokorayane.beneficiarymanagementservice.command.events;

import tech.tokorayane.beneficiarymanagementservice.common.enums.PersonType;

import java.util.UUID;

public record BeneficiaryCreatedEvent(UUID id, String name, String email, PersonType personType) {
}
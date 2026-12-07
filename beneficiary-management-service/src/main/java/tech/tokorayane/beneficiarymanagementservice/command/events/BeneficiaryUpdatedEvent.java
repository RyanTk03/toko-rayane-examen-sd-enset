package tech.tokorayane.beneficiarymanagementservice.command.events;

import tech.tokorayane.beneficiarymanagementservice.common.enums.PersonType;

import java.util.UUID;

public record BeneficiaryUpdatedEvent(UUID id, String name, String email, PersonType personType) {
}
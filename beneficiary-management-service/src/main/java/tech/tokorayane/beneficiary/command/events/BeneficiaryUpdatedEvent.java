package tech.tokorayane.beneficiary.command.events;

import tech.tokorayane.beneficiary.common.enums.PersonType;

import java.util.UUID;

public record BeneficiaryUpdatedEvent(UUID id, String name, String email, PersonType personType) {
}
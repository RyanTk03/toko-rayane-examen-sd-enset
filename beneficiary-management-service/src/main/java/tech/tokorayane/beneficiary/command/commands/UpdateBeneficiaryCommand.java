package tech.tokorayane.beneficiary.command.commands;

import tech.tokorayane.beneficiary.common.enums.PersonType;

import java.util.UUID;

public record UpdateBeneficiaryCommand(UUID id, String name, String email, PersonType personType) {
}
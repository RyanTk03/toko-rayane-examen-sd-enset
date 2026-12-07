package tech.tokorayane.beneficiarymanagementservice.command.commands;

import tech.tokorayane.beneficiarymanagementservice.common.enums.PersonType;

import java.util.UUID;

public record UpdateBeneficiaryCommand(UUID id, String name, String email, PersonType personType) {
}
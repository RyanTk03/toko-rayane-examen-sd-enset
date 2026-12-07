package tech.tokorayane.beneficiarymanagementservice.command.commands;

import tech.tokorayane.beneficiarymanagementservice.common.enums.PersonType;

public record CreateBeneficiaryCommand(String name, String email, PersonType personType) {
}
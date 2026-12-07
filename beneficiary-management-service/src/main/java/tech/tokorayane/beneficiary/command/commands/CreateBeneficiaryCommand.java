package tech.tokorayane.beneficiary.command.commands;

import tech.tokorayane.beneficiary.common.enums.PersonType;

public record CreateBeneficiaryCommand(String name, String email, PersonType personType) {
}
package tech.tokorayane.beneficiary.query.model;

import tech.tokorayane.beneficiary.common.enums.PersonType;

import java.util.UUID;

public record BeneficiaryView(UUID id, String name, String email, PersonType personType) {
}
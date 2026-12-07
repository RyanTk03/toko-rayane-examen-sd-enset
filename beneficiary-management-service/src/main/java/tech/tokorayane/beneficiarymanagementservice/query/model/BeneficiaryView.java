package tech.tokorayane.beneficiarymanagementservice.query.model;

import tech.tokorayane.beneficiarymanagementservice.common.enums.PersonType;

import java.util.UUID;

public record BeneficiaryView(UUID id, String name, String email, PersonType personType) {
}
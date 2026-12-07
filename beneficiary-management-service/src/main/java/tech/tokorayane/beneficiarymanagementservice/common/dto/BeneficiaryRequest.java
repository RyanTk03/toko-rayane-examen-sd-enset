package tech.tokorayane.beneficiarymanagementservice.common.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import tech.tokorayane.beneficiarymanagementservice.common.enums.PersonType;

public record BeneficiaryRequest(
        @NotBlank String name,
        @NotBlank @Email String email,
        @NotNull PersonType personType
) {
}
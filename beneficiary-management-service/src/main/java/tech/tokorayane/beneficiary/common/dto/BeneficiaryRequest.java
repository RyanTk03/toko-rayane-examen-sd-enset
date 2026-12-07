package tech.tokorayane.beneficiary.common.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import tech.tokorayane.beneficiary.common.enums.PersonType;

public record BeneficiaryRequest(
        @NotBlank String name,
        @NotBlank @Email String email,
        @NotNull PersonType personType
) {
}
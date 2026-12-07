package tech.tokorayane.beneficiarymanagementservice.command.events;

import java.util.UUID;

public record BeneficiaryDeletedEvent(UUID id) {
}
package tech.tokorayane.transferservice.command.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.tokorayane.transferservice.command.commands.CreateTransferCommand;
import tech.tokorayane.transferservice.command.commands.UpdateTransferStatusCommand;
import tech.tokorayane.transferservice.common.dto.CreateTransferRequest;
import tech.tokorayane.transferservice.common.dto.TransferCreatedResponse;
import tech.tokorayane.transferservice.common.dto.UpdateTransferStatusRequest;

import java.net.URI;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/transfers")
@Tag(name = "Transfer Commands", description = "Créer et modifier les virements")
public class TransferCommandController {
    private final CommandGateway commandGateway;

    public TransferCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping
    @Operation(summary = "Créer un virement")
    @ApiResponse(responseCode = "201", description = "Virement accepté")
    @ApiResponse(responseCode = "400", description = "Données invalides ou solde insuffisant")
    public CompletableFuture<ResponseEntity<TransferCreatedResponse>> create(
            @Valid @RequestBody CreateTransferRequest request) {
        UUID id = UUID.randomUUID();
        CreateTransferCommand command = new CreateTransferCommand(
                id, request.beneficiaryId(), request.sourceRib(), request.amount(), request.description(),
                request.date(), request.type());
        CompletableFuture<Object> commandResult = commandGateway.send(command);
        return commandResult.thenApply(ignored -> ResponseEntity
                .created(URI.create("/transfers/" + id))
                .body(new TransferCreatedResponse(id)));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Modifier le statut d'un virement")
    @ApiResponse(responseCode = "204", description = "Statut modifié")
    @ApiResponse(responseCode = "404", description = "Virement introuvable")
    @ApiResponse(responseCode = "409", description = "Transition de statut interdite")
    public CompletableFuture<ResponseEntity<Void>> updateStatus(
            @PathVariable UUID id, @Valid @RequestBody UpdateTransferStatusRequest request) {
        CompletableFuture<Object> commandResult = commandGateway.send(
                new UpdateTransferStatusCommand(id, request.status()));
        return commandResult.thenApply(ignored -> ResponseEntity.noContent().<Void>build());
    }
}
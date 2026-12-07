package tech.tokorayane.transferservice.query.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.tokorayane.transferservice.common.dto.TransferResponse;
import tech.tokorayane.transferservice.common.exception.TransferNotFoundException;
import tech.tokorayane.transferservice.query.model.TransferView;
import tech.tokorayane.transferservice.query.queries.GetAllTransfersQuery;
import tech.tokorayane.transferservice.query.queries.GetTransferByIdQuery;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/transfers")
@Tag(name = "Transfer Queries", description = "Consulter les virements")
public class TransferQueryController {
    private final QueryGateway queryGateway;

    public TransferQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    @Operation(summary = "Lister les virements")
    @ApiResponse(responseCode = "200", description = "Liste des virements")
    public CompletableFuture<List<TransferResponse>> getAll() {
        return queryGateway.query(new GetAllTransfersQuery(),
                        ResponseTypes.multipleInstancesOf(TransferView.class))
                .thenApply(transfers -> transfers.stream().map(this::toResponse).toList());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un virement")
    @ApiResponse(responseCode = "200", description = "Virement trouvé")
    @ApiResponse(responseCode = "404", description = "Virement introuvable")
    public CompletableFuture<TransferResponse> getById(@PathVariable UUID id) {
        return queryGateway.query(new GetTransferByIdQuery(id),
                        ResponseTypes.optionalInstanceOf(TransferView.class))
                .thenApply(transfer -> transfer.map(this::toResponse)
                        .orElseThrow(() -> new TransferNotFoundException(id)));
    }

    private TransferResponse toResponse(TransferView transfer) {
        return new TransferResponse(transfer.getId(), transfer.getBeneficiaryId(), transfer.getSourceRib(),
                transfer.getAmount(), transfer.getDescription(), transfer.getDate(), transfer.getType(),
                transfer.getStatus());
    }
}
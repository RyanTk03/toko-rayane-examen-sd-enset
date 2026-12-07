package tech.tokorayane.beneficiarymanagementservice.command.api;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.tokorayane.beneficiarymanagementservice.command.aggregate.BeneficiaryAggregate;
import tech.tokorayane.beneficiarymanagementservice.command.commands.CreateBeneficiaryCommand;
import tech.tokorayane.beneficiarymanagementservice.command.commands.DeleteBeneficiaryCommand;
import tech.tokorayane.beneficiarymanagementservice.command.commands.UpdateBeneficiaryCommand;
import tech.tokorayane.beneficiarymanagementservice.common.dto.BeneficiaryRequest;
import tech.tokorayane.beneficiarymanagementservice.query.handlers.BeneficiaryProjection;
import tech.tokorayane.beneficiarymanagementservice.query.model.BeneficiaryView;
import tech.tokorayane.beneficiarymanagementservice.query.queries.GetBeneficiaryByIdQuery;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/beneficiaries")
public class BeneficiaryCommandController {
    private final BeneficiaryAggregate aggregate;
    private final BeneficiaryProjection projection;

    public BeneficiaryCommandController(BeneficiaryAggregate aggregate, BeneficiaryProjection projection) {
        this.aggregate = aggregate;
        this.projection = projection;
    }

    @PostMapping
    public ResponseEntity<BeneficiaryView> create(@Valid @RequestBody BeneficiaryRequest request) {
        UUID id = aggregate.handle(new CreateBeneficiaryCommand(request.name(), request.email(), request.personType()));
        BeneficiaryView view = projection.handle(new GetBeneficiaryByIdQuery(id)).orElseThrow();
        return ResponseEntity.created(URI.create("/api/beneficiaries/" + id)).body(view);
    }

    @PutMapping("/{id}")
    public BeneficiaryView update(@PathVariable UUID id, @Valid @RequestBody BeneficiaryRequest request) {
        aggregate.handle(new UpdateBeneficiaryCommand(id, request.name(), request.email(), request.personType()));
        return projection.handle(new GetBeneficiaryByIdQuery(id)).orElseThrow();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        aggregate.handle(new DeleteBeneficiaryCommand(id));
        return ResponseEntity.noContent().build();
    }
}
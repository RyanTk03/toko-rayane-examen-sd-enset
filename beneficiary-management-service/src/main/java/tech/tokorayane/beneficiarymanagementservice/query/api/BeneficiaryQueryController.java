package tech.tokorayane.beneficiarymanagementservice.query.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.tokorayane.beneficiarymanagementservice.query.handlers.BeneficiaryProjection;
import tech.tokorayane.beneficiarymanagementservice.query.model.BeneficiaryView;
import tech.tokorayane.beneficiarymanagementservice.query.queries.GetAllBeneficiariesQuery;
import tech.tokorayane.beneficiarymanagementservice.query.queries.GetBeneficiaryByIdQuery;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/api/beneficiaries")
public class BeneficiaryQueryController {
    private final BeneficiaryProjection projection;

    public BeneficiaryQueryController(BeneficiaryProjection projection) {
        this.projection = projection;
    }

    @GetMapping
    public List<BeneficiaryView> getAll() {
        return projection.handle(new GetAllBeneficiariesQuery());
    }

    @GetMapping("/{id}")
    public BeneficiaryView getById(@PathVariable UUID id) {
        return projection.handle(new GetBeneficiaryByIdQuery(id))
                .orElseThrow(() -> new NoSuchElementException("Beneficiary " + id + " was not found"));
    }
}
package tech.tokorayane.transferservice.query.handlers;

import org.axonframework.queryhandling.QueryHandler;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import tech.tokorayane.transferservice.query.model.TransferView;
import tech.tokorayane.transferservice.query.queries.GetAllTransfersQuery;
import tech.tokorayane.transferservice.query.queries.GetTransferByIdQuery;
import tech.tokorayane.transferservice.query.repository.TransferRepository;

import java.util.List;
import java.util.Optional;

@Component
public class TransferQueryHandler {
    private final TransferRepository repository;

    public TransferQueryHandler(TransferRepository repository) {
        this.repository = repository;
    }

    @QueryHandler
    public List<TransferView> handle(GetAllTransfersQuery query) {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "date"));
    }

    @QueryHandler
    public Optional<TransferView> handle(GetTransferByIdQuery query) {
        return repository.findById(query.id());
    }
}
package tech.tokorayane.transferservice.query.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tech.tokorayane.transferservice.query.model.TransferView;

import java.util.UUID;

public interface TransferRepository extends JpaRepository<TransferView, UUID> {
}
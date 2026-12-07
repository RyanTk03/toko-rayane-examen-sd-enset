package tech.tokorayane.transferservice.common.exception;

import java.util.UUID;

public class TransferNotFoundException extends RuntimeException {
    public TransferNotFoundException(UUID id) {
        super("Transfer " + id + " was not found");
    }
}
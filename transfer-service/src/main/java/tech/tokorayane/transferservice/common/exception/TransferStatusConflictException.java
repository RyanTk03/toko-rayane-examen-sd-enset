package tech.tokorayane.transferservice.common.exception;

public class TransferStatusConflictException extends RuntimeException {
    public TransferStatusConflictException(String message) {
        super(message);
    }
}
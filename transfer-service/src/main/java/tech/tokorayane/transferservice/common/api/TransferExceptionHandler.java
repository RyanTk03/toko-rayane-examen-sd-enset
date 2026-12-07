package tech.tokorayane.transferservice.common.api;

import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.messaging.HandlerExecutionException;
import org.axonframework.modelling.command.AggregateNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tech.tokorayane.transferservice.common.dto.ApiError;
import tech.tokorayane.transferservice.common.exception.InvalidTransferException;
import tech.tokorayane.transferservice.common.exception.TransferNotFoundException;
import tech.tokorayane.transferservice.common.exception.TransferStatusConflictException;

import java.util.concurrent.CompletionException;

@RestControllerAdvice
public class TransferExceptionHandler {
    @ExceptionHandler(InvalidTransferException.class)
    public ResponseEntity<ApiError> handleInvalidTransfer(InvalidTransferException exception) {
        return ResponseEntity.badRequest().body(new ApiError(exception.getMessage()));
    }

    @ExceptionHandler(TransferNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(TransferNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError(exception.getMessage()));
    }

    @ExceptionHandler(AggregateNotFoundException.class)
    public ResponseEntity<ApiError> handleAggregateNotFound(AggregateNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError(exception.getMessage()));
    }

    @ExceptionHandler(TransferStatusConflictException.class)
    public ResponseEntity<ApiError> handleStatusConflict(TransferStatusConflictException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiError(exception.getMessage()));
    }

    @ExceptionHandler(CompletionException.class)
    public ResponseEntity<ApiError> handleAsyncFailure(CompletionException exception) {
        return handleFailure(exception.getCause());
    }

    @ExceptionHandler(CommandExecutionException.class)
    public ResponseEntity<ApiError> handleCommandExecutionFailure(CommandExecutionException exception) {
        return handleFailure(exception);
    }

    private ResponseEntity<ApiError> handleFailure(Throwable cause) {
        if (cause == null) {
            return ResponseEntity.internalServerError().body(new ApiError("Unable to process the request"));
        }
        if (cause instanceof CompletionException || cause instanceof CommandExecutionException) {
            ResponseEntity<ApiError> detailsResponse = exceptionDetails(cause);
            if (detailsResponse != null) {
                return detailsResponse;
            }
            if (cause.getCause() != null) {
                return handleFailure(cause.getCause());
            }
        }
        if (cause instanceof AggregateNotFoundException notFound) {
            return handleAggregateNotFound(notFound);
        }
        if (cause instanceof InvalidTransferException invalidTransfer) {
            return handleInvalidTransfer(invalidTransfer);
        }
        if (cause instanceof TransferNotFoundException notFound) {
            return handleNotFound(notFound);
        }
        if (cause instanceof TransferStatusConflictException conflict) {
            return handleStatusConflict(conflict);
        }
        return ResponseEntity.internalServerError().body(new ApiError("Unable to process the request"));
    }

    private ResponseEntity<ApiError> exceptionDetails(Throwable exception) {
        if (exception instanceof HandlerExecutionException handlerException) {
            Object details = handlerException.getDetails().orElse(null);
            if (details instanceof Throwable throwable) {
                return handleFailure(throwable);
            }
        }
        return null;
    }
}
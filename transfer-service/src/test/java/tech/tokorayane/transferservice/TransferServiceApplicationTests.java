package tech.tokorayane.transferservice;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.responsetypes.ResponseType;
import org.axonframework.modelling.command.AggregateNotFoundException;
import org.axonframework.queryhandling.QueryGateway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tech.tokorayane.transferservice.command.api.TransferCommandController;
import tech.tokorayane.transferservice.common.api.TransferExceptionHandler;
import tech.tokorayane.transferservice.common.enums.TransferStatus;
import tech.tokorayane.transferservice.common.enums.TransferType;
import tech.tokorayane.transferservice.common.exception.TransferStatusConflictException;
import tech.tokorayane.transferservice.query.api.TransferQueryController;
import tech.tokorayane.transferservice.query.model.TransferView;
import tech.tokorayane.transferservice.query.queries.GetAllTransfersQuery;
import tech.tokorayane.transferservice.query.queries.GetTransferByIdQuery;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {TransferCommandController.class, TransferQueryController.class})
@Import(TransferExceptionHandler.class)
class TransferServiceApplicationTests {
    private static final UUID TRANSFER_ID = UUID.fromString("d5434d69-0bb5-4c59-b9d9-800b895bb420");
    private static final UUID BENEFICIARY_ID = UUID.fromString("a6cadad9-10cf-40b5-ad74-c36736a67914");
    private static final LocalDateTime TRANSFER_DATE = LocalDateTime.of(2025, 3, 15, 10, 30);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CommandGateway commandGateway;

    @MockitoBean
    private QueryGateway queryGateway;

    @Test
    void createTransferReturns201AndSendsCommand() throws Exception {
        when(commandGateway.send(any())).thenReturn(CompletableFuture.completedFuture(null));

        MvcResult result = mockMvc.perform(post("/transfers")
                        .contentType("application/json")
                        .content("""
                                {
                                  "beneficiaryId": "%s",
                                  "sourceRib": "RIB-123",
                                  "amount": 500.00,
                                  "description": "Rent",
                                  "date": "2025-03-15T10:30:00",
                                  "type": "NORMAL"
                                }
                                """.formatted(BENEFICIARY_ID)))
                .andExpect(request().asyncStarted())
                .andReturn();
        mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty());

        verify(commandGateway).send(any());
    }

    @Test
    void createTransferRejectsInvalidAmount() throws Exception {
        mockMvc.perform(post("/transfers")
                        .contentType("application/json")
                        .content("""
                                {
                                  "beneficiaryId": "%s",
                                  "sourceRib": "RIB-123",
                                  "amount": 100,
                                  "description": "Rent",
                                  "date": "2025-03-15T10:30:00",
                                  "type": "NORMAL"
                                }
                                """.formatted(BENEFICIARY_ID)))
                .andExpect(status().isBadRequest());

        org.mockito.Mockito.verifyNoInteractions(commandGateway);
    }

    @Test
    void updateStatusReturns204() throws Exception {
        when(commandGateway.send(any())).thenReturn(CompletableFuture.completedFuture(null));

        MvcResult result = mockMvc.perform(patch("/transfers/{id}/status", TRANSFER_ID)
                        .contentType("application/json")
                        .content("{\"status\":\"EXECUTED\"}"))
                .andExpect(request().asyncStarted())
                .andReturn();
        mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isNoContent());
    }

    @Test
    void updateStatusReturns409ForForbiddenTransition() throws Exception {
        when(commandGateway.send(any())).thenReturn(CompletableFuture.failedFuture(
                new TransferStatusConflictException("Forbidden transition")));

        MvcResult result = mockMvc.perform(patch("/transfers/{id}/status", TRANSFER_ID)
                        .contentType("application/json")
                        .content("{\"status\":\"EXECUTED\"}"))
                .andExpect(request().asyncStarted())
                .andReturn();
        mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isConflict());
    }

    @Test
    void updateStatusReturns404WhenTransferDoesNotExist() throws Exception {
        when(commandGateway.send(any())).thenReturn(CompletableFuture.failedFuture(
                new AggregateNotFoundException("Transfer was not found", TRANSFER_ID.toString())));

        MvcResult result = mockMvc.perform(patch("/transfers/{id}/status", TRANSFER_ID)
                        .contentType("application/json")
                        .content("{\"status\":\"EXECUTED\"}"))
                .andExpect(request().asyncStarted())
                .andReturn();
        mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isNotFound());
    }

    @Test
    void listTransfersReturns200() throws Exception {
        doReturn(CompletableFuture.completedFuture(List.of(view())))
                .when(queryGateway).query(any(GetAllTransfersQuery.class),
                        any(ResponseType.class));

        MvcResult result = mockMvc.perform(get("/transfers"))
                .andExpect(request().asyncStarted())
                .andReturn();
        mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(TRANSFER_ID.toString()))
                .andExpect(jsonPath("$[0].status").value("PENDING"));
    }

    @Test
    void getTransferReturns200And404WhenMissing() throws Exception {
        doReturn(CompletableFuture.completedFuture(Optional.of(view())))
                .when(queryGateway).query(any(GetTransferByIdQuery.class),
                        any(ResponseType.class));

        MvcResult result = mockMvc.perform(get("/transfers/{id}", TRANSFER_ID))
                .andExpect(request().asyncStarted())
                .andReturn();
        mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(TRANSFER_ID.toString()));

        doReturn(CompletableFuture.completedFuture(Optional.empty()))
                .when(queryGateway).query(any(GetTransferByIdQuery.class),
                        any(ResponseType.class));
        result = mockMvc.perform(get("/transfers/{id}", TRANSFER_ID))
                .andExpect(request().asyncStarted())
                .andReturn();
        mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isNotFound());
    }

    private TransferView view() {
        return new TransferView(
                TRANSFER_ID, BENEFICIARY_ID, "RIB-123", new BigDecimal("250.00"), "Rent",
                TRANSFER_DATE, TransferType.NORMAL, TransferStatus.PENDING);
    }
}

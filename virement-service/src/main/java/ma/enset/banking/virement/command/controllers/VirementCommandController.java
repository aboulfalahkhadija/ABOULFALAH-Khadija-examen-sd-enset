package ma.enset.banking.virement.command.controllers;

import lombok.RequiredArgsConstructor;
import ma.enset.banking.virement.commonapi.commands.CreateVirementCommand;
import ma.enset.banking.virement.commonapi.commands.UpdateVirementStatusCommand;
import ma.enset.banking.virement.commonapi.dtos.CreateVirementRequestDTO;
import ma.enset.banking.virement.commonapi.dtos.UpdateVirementStatusRequestDTO;
import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventhandling.DomainEventMessage;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/virements/commands")
@RequiredArgsConstructor
public class VirementCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    @PostMapping("/create")
    public CompletableFuture<ResponseEntity<Map<String, Object>>> createVirement(
            @RequestBody CreateVirementRequestDTO request) {
        String id = UUID.randomUUID().toString();
        CreateVirementCommand command = new CreateVirementCommand(
                id,
                request.getBeneficiaireId(),
                request.getRibCompteDebite(),
                request.getMontant(),
                request.getDescription(),
                LocalDateTime.now(),
                request.getType()
        );
        return commandGateway.<String>send(command)
                .thenApply(resultId -> ResponseEntity.status(HttpStatus.CREATED)
                        .body(Map.of(
                                "id", resultId,
                                "statut", "PENDING",
                                "message", "Virement créé avec succès"
                        )));
    }

    @RequestMapping(value = "/{id}/status", method = {RequestMethod.PATCH, RequestMethod.PUT})
    public CompletableFuture<ResponseEntity<Map<String, Object>>> updateStatus(
            @PathVariable String id,
            @RequestBody UpdateVirementStatusRequestDTO request) {
        UpdateVirementStatusCommand command = new UpdateVirementStatusCommand(id, request.getStatut());
        return commandGateway.send(command)
                .thenApply(res -> ResponseEntity.ok(Map.of(
                        "id", id,
                        "statut", request.getStatut().name(),
                        "message", "Statut du virement mis à jour avec succès"
                )));
    }

    @GetMapping("/events/{id}")
    public List<Map<String, Object>> getEvents(@PathVariable String id) {
        return eventStore.readEvents(id)
                .asStream()
                .map(this::toEventSummary)
                .toList();
    }

    private Map<String, Object> toEventSummary(DomainEventMessage<?> event) {
        return Map.of(
                "identifier", event.getIdentifier(),
                "aggregateIdentifier", event.getAggregateIdentifier(),
                "sequenceNumber", event.getSequenceNumber(),
                "type", event.getPayloadType().getSimpleName(),
                "timestamp", event.getTimestamp(),
                "payload", event.getPayload()
        );
    }

    @ExceptionHandler(CommandExecutionException.class)
    public ResponseEntity<Map<String, Object>> handleCommandException(CommandExecutionException ex) {
        String message = ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                        "timestamp", Instant.now().toString(),
                        "status", HttpStatus.BAD_REQUEST.value(),
                        "error", message
                ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
        String message = cause.getCause() != null ? cause.getCause().getMessage() : cause.getMessage();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                        "timestamp", Instant.now().toString(),
                        "status", HttpStatus.BAD_REQUEST.value(),
                        "error", message != null ? message : "Erreur lors du traitement de la commande"
                ));
    }
}

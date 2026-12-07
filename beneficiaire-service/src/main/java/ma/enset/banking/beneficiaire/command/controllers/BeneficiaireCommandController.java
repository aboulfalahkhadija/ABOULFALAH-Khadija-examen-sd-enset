package ma.enset.banking.beneficiaire.command.controllers;

import lombok.RequiredArgsConstructor;
import ma.enset.banking.beneficiaire.commonapi.commands.CreateBeneficiaireCommand;
import ma.enset.banking.beneficiaire.commonapi.commands.UpdateBeneficiaireCommand;
import ma.enset.banking.beneficiaire.commonapi.dtos.CreateBeneficiaireRequestDTO;
import ma.enset.banking.beneficiaire.commonapi.dtos.UpdateBeneficiaireRequestDTO;
import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventhandling.DomainEventMessage;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/beneficiaires/commands")
@RequiredArgsConstructor
public class BeneficiaireCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    @PostMapping("/create")
    public CompletableFuture<ResponseEntity<Map<String, Object>>> createBeneficiaire(
            @RequestBody CreateBeneficiaireRequestDTO request) {
        String id = UUID.randomUUID().toString();
        CreateBeneficiaireCommand command = new CreateBeneficiaireCommand(
                id,
                request.getNom(),
                request.getPrenom(),
                request.getRib(),
                request.getType()
        );
        return commandGateway.<String>send(command)
                .thenApply(resultId -> ResponseEntity.status(HttpStatus.CREATED)
                        .body(Map.of(
                                "id", resultId,
                                "message", "Bénéficiaire créé avec succès"
                        )));
    }

    @PutMapping("/update/{id}")
    public CompletableFuture<ResponseEntity<Map<String, Object>>> updateBeneficiaire(
            @PathVariable String id,
            @RequestBody UpdateBeneficiaireRequestDTO request) {
        UpdateBeneficiaireCommand command = new UpdateBeneficiaireCommand(
                id,
                request.getNom(),
                request.getPrenom(),
                request.getRib(),
                request.getType()
        );
        return commandGateway.send(command)
                .thenApply(res -> ResponseEntity.ok(Map.of(
                        "id", id,
                        "message", "Bénéficiaire mis à jour avec succès"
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

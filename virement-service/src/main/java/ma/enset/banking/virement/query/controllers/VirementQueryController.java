package ma.enset.banking.virement.query.controllers;

import lombok.RequiredArgsConstructor;
import ma.enset.banking.virement.commonapi.dtos.VirementListResponse;
import ma.enset.banking.virement.commonapi.enums.StatutVirement;
import ma.enset.banking.virement.commonapi.queries.GetAllVirementsQuery;
import ma.enset.banking.virement.commonapi.queries.GetVirementByIdQuery;
import ma.enset.banking.virement.commonapi.queries.GetVirementsByBeneficiaireIdQuery;
import ma.enset.banking.virement.commonapi.queries.GetVirementsByStatutQuery;
import ma.enset.banking.virement.query.entities.Virement;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/virements/queries")
@RequiredArgsConstructor
public class VirementQueryController {

    private final QueryGateway queryGateway;

    @GetMapping
    public CompletableFuture<List<Virement>> getAllVirements() {
        return queryGateway.query(
                new GetAllVirementsQuery(),
                ResponseTypes.instanceOf(VirementListResponse.class)
        ).thenApply(VirementListResponse::getItems);
    }

    @GetMapping("/{id}")
    public CompletableFuture<Virement> getVirementById(@PathVariable String id) {
        return queryGateway.query(
                new GetVirementByIdQuery(id),
                ResponseTypes.instanceOf(Virement.class)
        );
    }

    @GetMapping("/beneficiaire/{beneficiaireId}")
    public CompletableFuture<List<Virement>> getVirementsByBeneficiaire(@PathVariable String beneficiaireId) {
        return queryGateway.query(
                new GetVirementsByBeneficiaireIdQuery(beneficiaireId),
                ResponseTypes.instanceOf(VirementListResponse.class)
        ).thenApply(VirementListResponse::getItems);
    }

    @GetMapping("/statut/{statut}")
    public CompletableFuture<List<Virement>> getVirementsByStatut(@PathVariable StatutVirement statut) {
        return queryGateway.query(
                new GetVirementsByStatutQuery(statut),
                ResponseTypes.instanceOf(VirementListResponse.class)
        ).thenApply(VirementListResponse::getItems);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleException(Exception ex) {
        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "timestamp", Instant.now().toString(),
                        "status", HttpStatus.NOT_FOUND.value(),
                        "error", cause.getMessage() != null ? cause.getMessage() : "Ressource introuvable"
                ));
    }
}

package ma.enset.banking.beneficiaire.query.controllers;

import lombok.RequiredArgsConstructor;
import ma.enset.banking.beneficiaire.commonapi.dtos.BeneficiaireListResponse;
import ma.enset.banking.beneficiaire.commonapi.queries.GetAllBeneficiairesQuery;
import ma.enset.banking.beneficiaire.commonapi.queries.GetBeneficiaireByIdQuery;
import ma.enset.banking.beneficiaire.commonapi.queries.GetBeneficiaireByRibQuery;
import ma.enset.banking.beneficiaire.query.entities.Beneficiaire;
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
@RequestMapping("/api/beneficiaires/queries")
@RequiredArgsConstructor
public class BeneficiaireQueryController {

    private final QueryGateway queryGateway;

    @GetMapping
    public CompletableFuture<List<Beneficiaire>> getAllBeneficiaires() {
        return queryGateway.query(
                new GetAllBeneficiairesQuery(),
                ResponseTypes.instanceOf(BeneficiaireListResponse.class)
        ).thenApply(BeneficiaireListResponse::getItems);
    }

    @GetMapping("/{id}")
    public CompletableFuture<Beneficiaire> getBeneficiaireById(@PathVariable String id) {
        return queryGateway.query(
                new GetBeneficiaireByIdQuery(id),
                ResponseTypes.instanceOf(Beneficiaire.class)
        );
    }

    @GetMapping("/rib/{rib}")
    public CompletableFuture<Beneficiaire> getBeneficiaireByRib(@PathVariable String rib) {
        return queryGateway.query(
                new GetBeneficiaireByRibQuery(rib),
                ResponseTypes.instanceOf(Beneficiaire.class)
        );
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

package br.com.bankguard.api;

import br.com.bankguard.application.AnalysisService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {
    private final AnalysisService service;

    public TransactionController(AnalysisService service) { this.service = service; }

    @Operation(summary = "Analisa e registra uma transação simulada")
    @PostMapping("/analyze")
    @ResponseStatus(HttpStatus.CREATED)
    public AnalysisResponse analyze(@Valid @RequestBody AnalysisRequest request) { return service.analyze(request); }

    @GetMapping("/{id}")
    public AnalysisResponse find(@PathVariable UUID id) { return service.find(id); }

    @GetMapping
    public List<AnalysisResponse> list(@RequestParam(defaultValue = "0") @Min(0) int page,
                                      @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return service.list(page, size);
    }
}

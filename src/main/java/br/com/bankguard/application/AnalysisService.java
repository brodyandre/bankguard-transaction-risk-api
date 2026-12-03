package br.com.bankguard.application;

import br.com.bankguard.api.*;
import br.com.bankguard.domain.*;
import br.com.bankguard.persistence.*;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class AnalysisService {
    private final RiskAnalysisFacade facade;
    private final AnalysisRepository repository;

    public AnalysisService(RiskAnalysisFacade facade, AnalysisRepository repository) {
        this.facade = facade;
        this.repository = repository;
    }

    @Transactional
    public AnalysisResponse analyze(AnalysisRequest request) {
        var t = new Transaction(request.channel(), request.amount(), request.activeAccount(), request.newDevice());
        return AnalysisResponse.from(repository.save(new AnalysisEntity(t, facade.analyze(t))));
    }

    @Transactional(readOnly = true)
    public AnalysisResponse find(UUID id) {
        return repository.findById(id).map(AnalysisResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Análise não encontrada"));
    }

    @Transactional(readOnly = true)
    public List<AnalysisResponse> list(int page, int size) {
        return repository.findAll(PageRequest.of(page, size, Sort.by("analyzedAt").descending().and(Sort.by("id"))))
                .map(AnalysisResponse::from).getContent();
    }
}

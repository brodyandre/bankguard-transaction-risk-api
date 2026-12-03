package br.com.bankguard.persistence;

import br.com.bankguard.domain.*;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "risk_analyses")
public class AnalysisEntity {
    @Id private UUID id;
    @Enumerated(EnumType.STRING) private Channel channel;
    @Column(precision = 12, scale = 2, nullable = false) private BigDecimal amount;
    private boolean activeAccount;
    private boolean newDevice;
    @Enumerated(EnumType.STRING) private Decision decision;
    private Integer riskScore;
    @ElementCollection(fetch = FetchType.EAGER)
    @OrderColumn(name = "reason_order")
    @CollectionTable(name = "analysis_reasons", joinColumns = @JoinColumn(name = "analysis_id"))
    @Column(name = "reason")
    private List<String> reasons = new ArrayList<>();
    private String policyVersion;
    private Instant analyzedAt;

    protected AnalysisEntity() {}

    public AnalysisEntity(Transaction t, Assessment a) {
        id = UUID.randomUUID();
        channel = t.channel();
        amount = t.amount();
        activeAccount = t.activeAccount();
        newDevice = t.newDevice();
        decision = a.decision();
        riskScore = a.riskScore();
        reasons = new ArrayList<>(a.reasons());
        policyVersion = a.policyVersion();
        analyzedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public Channel getChannel() { return channel; }
    public BigDecimal getAmount() { return amount; }
    public boolean isActiveAccount() { return activeAccount; }
    public boolean isNewDevice() { return newDevice; }
    public Decision getDecision() { return decision; }
    public Integer getRiskScore() { return riskScore; }
    public List<String> getReasons() { return List.copyOf(reasons); }
    public String getPolicyVersion() { return policyVersion; }
    public Instant getAnalyzedAt() { return analyzedAt; }
}

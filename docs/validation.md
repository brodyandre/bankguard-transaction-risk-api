# Homologação do BankGuard

A validação da versão candidata em 3 de dezembro de 2026 foi feita em dois ambientes, além do laboratório em Java puro. Os resultados abaixo correspondem ao código funcional da v0.3.0; a v1.0.0 consolida a documentação e será novamente validada pelo workflow antes da publicação.

| Verificação | Resultado |
| --- | --- |
| Build Maven no Windows 11 (Temurin 21.0.9, Maven 3.9.11) | BUILD SUCCESS |
| Testes de domínio | 10 aprovados |
| Testes de integração | 5 aprovados |
| Falhas, erros ou testes ignorados | 0 |
| GitHub Actions (Linux), commit 290faba | Sucesso, 49 s |
| GitHub Actions atualizado, commit 244fce9 | Sucesso, 35 s |
| Inicialização local da API | Sucesso, 4,526 s |
| Swagger — POST de operação Pix | HTTP 201, REVIEW, 70 pontos |

## Cenários manuais

Com a aplicação em execução, envie as requisições abaixo para `POST /api/v1/transactions/analyze`, usando o Swagger ou um cliente HTTP.

| channel | amount | activeAccount | newDevice | decision | riskScore |
| --- | ---: | --- | --- | --- | ---: |
| PIX | 150.00 | true | false | APPROVED | 0 |
| PIX | 2500.00 | true | true | REVIEW | 70 |
| CARD | 150.00 | false | true | REJECTED | null |

Todos retornaram os resultados esperados. A consulta `GET /api/v1/transactions/{id}` recuperou os três registros, e `GET /api/v1/transactions?page=0&size=100` retornou os quatro registros da sessão (incluindo a primeira execução pelo Swagger).

A ausência de pontuação em uma rejeição significa que a cadeia encerrou a análise antes da estratégia de risco. Não equivale a uma pontuação zero.

## Reproduzir pelo PowerShell

```powershell
$Base = "http://localhost:8080/api/v1/transactions"
$Body = @{
    channel = "PIX"
    amount = 2500
    activeAccount = $true
    newDevice = $true
} | ConvertTo-Json

$Result = Invoke-RestMethod -Uri "$Base/analyze" -Method Post -ContentType "application/json" -Body $Body
$Result | ConvertTo-Json -Depth 5
Invoke-RestMethod -Uri "$Base/$($Result.id)" -Method Get
(Invoke-RestMethod -Uri "${Base}?page=0&size=20" -Method Get) | Format-Table channel,amount,decision,riskScore
```

![Resultado da primeira execução pelo Swagger](images/swagger-review.webp)

A captura foi registrada durante a execução local do projeto. Os dados são exclusivamente sintéticos.

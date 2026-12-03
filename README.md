# BankGuard

O BankGuard é um projeto de estudo desenvolvido para o desafio de Design Patterns do bootcamp Itaú — Java com Inteligência Artificial, da DIO. A ideia é simular uma análise de risco transacional antes que uma operação financeira possa seguir.

Escolhi esse cenário porque as regras variam conforme a modalidade de pagamento. Em vez de concentrar todas as decisões em um único serviço, o projeto separa a análise em estratégias e validações que podem evoluir de forma independente.

Não há movimentação de dinheiro, integração bancária, dados reais ou vínculo operacional com o Itaú. As regras são fictícias e não devem ser usadas para autorizar pagamentos.

## Executando localmente

Pré-requisito: JDK 21. O Maven Wrapper baixa a versão de Maven definida no projeto na primeira execução.

No Windows:

```powershell
.\mvnw.cmd clean verify
.\mvnw.cmd spring-boot:run
```

No Linux ou macOS:

```bash
./mvnw clean verify
./mvnw spring-boot:run
```

Abra [Swagger UI](http://localhost:8080/swagger-ui.html) para experimentar os endpoints. A aplicação atende localmente por padrão, em 127.0.0.1.

## Uma análise na prática

Envie um POST para /api/v1/transactions/analyze com o seguinte corpo:

```json
{
  "channel": "PIX",
  "amount": 2500.00,
  "activeAccount": true,
  "newDevice": true
}
```

A decisão será REVIEW, com 70 pontos e os motivos HIGH_TRANSACTION_AMOUNT e NEW_DEVICE. A resposta inclui o identificador, o horário da análise e a versão da política.

| Método | Rota | Finalidade |
| --- | --- | --- |
| POST | /api/v1/transactions/analyze | Analisa e registra |
| GET | /api/v1/transactions/{id} | Consulta pelo identificador |
| GET | /api/v1/transactions?page=0&size=20 | Lista análises recentes |

Uma rejeição de negócio também é registrada e retorna HTTP 201. Entradas inválidas devolvem HTTP 400; um identificador válido e inexistente retorna HTTP 404.

## Como o código está organizado

```mermaid
flowchart TD
    Controller --> Service
    Service --> Facade
    Facade --> Rules[Validações sequenciais]
    Rules -->|Sem bloqueio| Strategy[Pix ou Cartão]
    Rules -->|Bloqueio| Decision
    Strategy --> Decision
    Decision --> Service
    Service --> Repository
    Repository --> H2
```

O pacote domain não depende do Spring. Isso permite testar as regras sem iniciar um servidor HTTP ou um banco de dados. A configuração Spring monta a fachada e injeta as dependências no serviço.

- Singleton: RiskPolicy compartilha a versão e os limites gerais da política demonstrativa.
- Strategy: PixRiskStrategy e CardRiskStrategy implementam pontuações distintas.
- Chain of Responsibility: a fachada percorre uma sequência de ValidationRule, interrompendo na primeira rejeição.
- Facade: RiskAnalysisFacade expõe uma operação única de análise, ocultando a sequência interna.

O histórico é persistido no H2 local, na pasta data/ (ignorada pelo Git). O laboratório original continua em lab/BankGuard.java para mostrar a evolução de Java puro até Spring.

Veja [as regras de negócio](docs/business-rules.md) e [as decisões de projeto](docs/design-patterns.md).

## Limitações e próximos passos

O motor utiliza uma política simples e determinística. Não é um sistema antifraude de produção. Não há autenticação, autorização, histórico real de clientes, integração de pagamentos ou calibração de risco. Em uma futura evolução, seria necessário versionar políticas, revisar a segurança e avaliar a qualidade das regras com dados adequados.

## Referências

- [Design Patterns com Java puro — DIO](https://github.com/digitalinnovationone/lab-padroes-projeto-java)
- [Design Patterns com Spring — DIO](https://github.com/digitalinnovationone/lab-padroes-projeto-spring)
- Gamma, Helm, Johnson e Vlissides. *Design Patterns: Elements of Reusable Object-Oriented Software*.
- [Spring Boot](https://spring.io/projects/spring-boot)

O projeto foi elaborado para este cenário educacional com apoio de IA. A revisão, o estudo do código e a validação da implementação fazem parte da proposta de aprendizagem.

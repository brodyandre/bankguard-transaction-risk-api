# BankGuard — Transaction Risk Engine

[![Java CI](https://github.com/brodyandre/bankguard-transaction-risk-api/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/brodyandre/bankguard-transaction-risk-api/actions/workflows/ci.yml) ![Java 21](https://img.shields.io/badge/Java-21-orange) ![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5.16-green) ![Licença MIT](https://img.shields.io/badge/Licença-MIT-blue)

O BankGuard é um projeto de estudo desenvolvido para o desafio de Design Patterns do bootcamp de Java do Itaú, realizado pela DIO. A ideia é simular uma análise de risco transacional antes que uma operação financeira possa seguir.

Escolhi esse cenário porque as regras variam conforme a modalidade de pagamento. Em vez de concentrar todas as decisões em um único serviço, o projeto separa a análise em estratégias e validações que podem evoluir de forma independente.

Não há movimentação de dinheiro, integração bancária, dados reais ou vínculo operacional com o Itaú. As regras são fictícias e não devem ser usadas para autorizar pagamentos.

## Navegação rápida

- [Executando localmente](#executando-localmente)
- [Uma análise na prática](#uma-análise-na-prática)
- [Demonstração](#demonstração)
- [Como o código está organizado](#como-o-código-está-organizado)
- [Testes](#testes)
- [Limitações e próximos passos](#limitações-e-próximos-passos)
- [Referências](#referências)
- [Licença](#licença)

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

[↑ Voltar ao índice](#navegação-rápida)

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

[↑ Voltar ao índice](#navegação-rápida)

## Demonstração

Abaixo está o resultado de uma análise Pix executada no Swagger, com dados sintéticos. A operação de R$ 2.500,00 em um dispositivo novo atingiu 70 pontos e foi encaminhada para revisão.

![Resposta HTTP 201 da API BankGuard no Swagger, com decisão REVIEW e 70 pontos](docs/images/swagger-review.webp)

A decisão de negócio não é o código HTTP: mesmo uma operação rejeitada pela política gera um registro de análise e retorna HTTP 201.

| Cenário | Resultado | Pontuação |
| --- | --- | --- |
| Pix de R$ 150,00, conta ativa, dispositivo conhecido | APPROVED | 0 |
| Pix de R$ 2.500,00, conta ativa, dispositivo novo | REVIEW | 70 |
| Cartão de R$ 150,00, conta inativa | REJECTED | Não calculada |

Os três registros foram consultados pelo identificador e localizados no histórico. Consulte [os detalhes da homologação](docs/validation.md) para reproduzir os cenários.

[↑ Voltar ao índice](#navegação-rápida)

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

O pacote `domain` não depende do Spring. Isso permite testar as regras sem iniciar um servidor HTTP ou um banco de dados. A configuração Spring monta a fachada e injeta as dependências no serviço.

- Singleton: RiskPolicy compartilha a versão e os limites gerais da política demonstrativa.
- Strategy: PixRiskStrategy e CardRiskStrategy implementam pontuações distintas.
- Chain of Responsibility: a fachada percorre uma sequência de ValidationRule, interrompendo na primeira rejeição.
- Facade: RiskAnalysisFacade expõe uma operação única de análise, ocultando a sequência interna.

O histórico é persistido no H2 local, na pasta `data/` (ignorada pelo Git). O laboratório inicial continua em `lab/BankGuard.java` para mostrar a evolução de Java puro até Spring.

Veja [as regras de negócio](docs/business-rules.md) e [as decisões de projeto](docs/design-patterns.md).

[↑ Voltar ao índice](#navegação-rápida)

## Testes

O projeto tem 15 casos automatizados (10 de domínio e 5 de integração), executáveis com `mvnw clean verify`. A suíte cobre decisões, limites, entradas inválidas, persistência e consulta, paginação e exposição do contrato OpenAPI. O GitHub Actions executa a mesma verificação a cada push e pull request.

A versão candidata foi homologada no Windows 11 com JDK 21 e no GitHub Actions em Linux. A [evidência da homologação](docs/validation.md) registra os resultados reais.

[↑ Voltar ao índice](#navegação-rápida)

## Limitações e próximos passos

O motor utiliza uma política simples e determinística. Não é um sistema antifraude de produção. Não há autenticação, autorização, histórico real de clientes, integração de pagamentos ou calibração de risco. Em uma futura evolução, seria necessário versionar políticas, revisar a segurança e avaliar a qualidade das regras com dados adequados.

[↑ Voltar ao índice](#navegação-rápida)

## Referências

- [Design Patterns com Java puro — DIO](https://github.com/digitalinnovationone/lab-padroes-projeto-java)
- [Design Patterns com Spring — DIO](https://github.com/digitalinnovationone/lab-padroes-projeto-spring)
- Gamma, Helm, Johnson e Vlissides. *Design Patterns: Elements of Reusable Object-Oriented Software*.
- [Spring Boot](https://spring.io/projects/spring-boot)

O projeto foi elaborado para este cenário educacional. A revisão, o estudo do código e a validação da implementação fazem parte da proposta de aprendizagem.

[↑ Voltar ao índice](#navegação-rápida)

## Licença

O código do BankGuard é disponibilizado sob a [licença MIT](LICENSE). Os scripts do Maven Wrapper mantêm seus avisos originais da Apache Software Foundation.

[↑ Voltar ao índice](#navegação-rápida)

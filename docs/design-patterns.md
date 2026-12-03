# Decisões de projeto

## Singleton

RiskPolicy é um enum com uma única instância. A política não guarda estado mutável, evitando divergência de configuração entre as estratégias. Não confundir esse padrão com o escopo singleton dos beans Spring, que é por contexto.

## Strategy

Cada modalidade declara qual canal atende e como calcula os pontos. A fachada recebe a lista e monta um registro por canal, validando estratégias duplicadas ou ausentes. Adicionar uma modalidade exige ampliar o enum, implementar a estratégia e registrá-la na configuração, sem alterar o método analyze.

## Chain of Responsibility

Cada ValidationRule é responsável por uma verificação e pode retornar uma rejeição ou permitir que o fluxo continue. A fachada percorre a cadeia na ordem configurada. Foi escolhida uma composição por lista em vez de referências entre handlers, deixando a ordem explícita e facilitando testes.

## Facade

RiskAnalysisFacade reúne a validação, a seleção de estratégia e a decisão. O serviço Spring não conhece detalhes dessas etapas: ele monta a transação, chama a fachada e persiste a resposta.

## Persistência

O repositório Spring Data JPA separa o acesso ao H2 da lógica de risco. A API utiliza DTOs para não expor diretamente a entidade JPA.

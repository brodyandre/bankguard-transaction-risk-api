# Regras de negócio

A política 1.0.0 é fictícia. O valor deve ser positivo, ter até dez dígitos inteiros e até duas casas decimais. A modalidade e os indicadores booleanos são obrigatórios.

Primeiro verifica-se a situação da conta. Se estiver inativa, a análise é rejeitada. Depois verifica-se o limite operacional ilustrativo de R$ 10.000,00; exatamente esse valor é permitido. Na primeira rejeição, a cadeia é interrompida.

| Fator | PIX | CARD |
| --- | --- | --- |
| Valor elevado | +40 a partir de R$ 2.000 | +50 a partir de R$ 1.000 |
| Dispositivo novo | +30 | +20 |

Os pontos são cumulativos. Uma pontuação >= 50 gera REVIEW; abaixo disso, APPROVED. REJECTED tem riskScore nulo, pois a estratégia não é executada. Os motivos indicam os fatores considerados; sem fator de risco, a resposta registra DEMO_RULES_PASSED. APPROVED é somente um resultado da simulação, não autorização de pagamento.

A pontuação não é uma probabilidade de fraude. Nenhum limite representa regras reais de banco.

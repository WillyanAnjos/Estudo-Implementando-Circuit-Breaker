# Circuit Breaker com Spring Boot, Resilience4j, Redis e MongoDB

Projeto desenvolvido com foco no estudo e aplicação prática do padrão **Circuit Breaker** em uma arquitetura baseada em serviços.

A aplicação simula um cenário real no qual um serviço de publicações depende de um serviço externo para recuperar comentários. Para aumentar a resiliência da aplicação, foi implementado o **Circuit Breaker com Resilience4j**, utilizando o **Redis como mecanismo de fallback/cache** quando o serviço externo apresenta falhas ou indisponibilidade.

## 🎯 Objetivo

O objetivo deste projeto é compreender, na prática, como construir aplicações mais **resilientes e tolerantes a falhas** utilizando o padrão Circuit Breaker.

Em arquiteturas distribuídas, uma aplicação normalmente depende de diversos serviços externos. Quando um desses serviços começa a apresentar lentidão ou indisponibilidade, chamadas consecutivas podem consumir recursos desnecessariamente e provocar **falhas em cascata**.

O Circuit Breaker atua justamente nesse cenário, interrompendo temporariamente chamadas para serviços que apresentam problemas.

---

## 🏗️ Arquitetura

O fluxo principal da aplicação funciona da seguinte forma:

```mermaid
flowchart LR
    A[Client] --> B[Publication API]
    B --> C[MongoDB]
    B --> D[Comment Service]
    D --> E[External Comments API]

    D --> F{Circuit Breaker}

    F -->|Closed| E
    F -->|Open| G[Fallback]
    G --> H[Redis Cache]
```

A aplicação de **Publication** consulta normalmente o serviço responsável pelos comentários.

Quando o serviço externo começa a apresentar falhas consecutivas, o Circuit Breaker interrompe temporariamente novas chamadas e utiliza o **fallback**, retornando os comentários previamente armazenados no Redis.

Dessa forma, mesmo que uma dependência esteja indisponível, a API consegue continuar entregando uma resposta para o cliente.

---

## 🧰 Tecnologias utilizadas

* Java 21
* Spring Boot 4
* Spring Cloud OpenFeign
* Resilience4j
* MongoDB
* Redis
* Jedis
* MapStruct
* WireMock
* Docker / Docker Compose
* Maven

---

## 🔄 Como funciona o Circuit Breaker

O Circuit Breaker possui três estados principais:

### 🟢 CLOSED

Estado normal da aplicação.

As chamadas para o serviço externo são realizadas normalmente e o Circuit Breaker monitora o resultado dessas requisições.

Caso a quantidade/taxa de falhas ultrapasse os limites configurados, o Circuit Breaker muda para o estado **OPEN**.

```text
Client
   ↓
Publication API
   ↓
Comments Service
   ↓
External API
```

---

### 🔴 OPEN

Quando o Circuit Breaker detecta que o serviço externo está apresentando falhas acima do limite configurado, ele entra no estado `OPEN`.

Nesse estado, novas chamadas para o serviço externo são bloqueadas temporariamente.

Ao invés disso, a aplicação executa o método de **fallback**.

Neste projeto, o fallback recupera os comentários armazenados no **Redis**.

```text
Client
   ↓
Publication API
   ↓
Circuit Breaker OPEN
   ↓
Fallback
   ↓
Redis
```

Isso reduz chamadas desnecessárias para um serviço que já está apresentando problemas e evita o consumo excessivo de recursos da aplicação.

---

### 🟡 HALF-OPEN

Depois do período configurado no estado `OPEN`, o Circuit Breaker muda para `HALF_OPEN`.

Nesse momento, algumas chamadas são permitidas para verificar se o serviço externo voltou a funcionar.

Se as chamadas forem executadas com sucesso:

```text
HALF_OPEN → CLOSED
```

O fluxo normal da aplicação é restaurado.

Caso o serviço continue apresentando falhas:

```text
HALF_OPEN → OPEN
```

O Circuit Breaker volta a bloquear as chamadas temporariamente.

---

## ⚙️ Configuração do Resilience4j

Exemplo da configuração utilizada no projeto:

```yaml
resilience4j:
  circuitbreaker:
    instances:
      comments:
        slidingWindowSize: 8
        minimumNumberOfCalls: 4
```

### `slidingWindowSize`

Define o tamanho da janela utilizada pelo Circuit Breaker para analisar as chamadas recentes.

Neste projeto:

```text
slidingWindowSize = 8
```

Ou seja, o Circuit Breaker considera uma janela de até **8 chamadas** para avaliar o comportamento do serviço.

### `minimumNumberOfCalls`

Define a quantidade mínima de chamadas necessárias antes que o Circuit Breaker possa calcular a taxa de falhas.

Neste projeto:

```text
minimumNumberOfCalls = 4
```

Portanto, antes de pelo menos 4 chamadas serem registradas, o Circuit Breaker ainda não possui amostras suficientes para decidir se deve abrir o circuito.

Quando a taxa de falhas ultrapassa o limite configurado, o estado passa de:

```text
CLOSED → OPEN
```

Após o período de espera no estado `OPEN`, o Circuit Breaker passa para:

```text
OPEN → HALF_OPEN
```

e realiza novas chamadas de teste.

---

## 🛟 Estratégia de fallback com Redis

Um dos principais pontos explorados neste projeto foi a implementação de uma estratégia de fallback.

Quando a consulta ao serviço externo de comentários ocorre com sucesso, os dados podem ser armazenados no Redis.

Caso o serviço fique indisponível posteriormente, o Circuit Breaker executa o fallback e utiliza os dados armazenados em cache.

Exemplo:

```text
External Comments API
        ↓
      SUCCESS
        ↓
      Redis
```

Em caso de falha:

```text
External Comments API
        ↓
      FAILURE
        ↓
Circuit Breaker OPEN
        ↓
      Fallback
        ↓
      Redis
```

Essa estratégia permite aplicar o conceito de **graceful degradation**, no qual a aplicação continua funcionando, mesmo que temporariamente com dados armazenados anteriormente.

---

## 🧪 Simulação do serviço externo com WireMock

Para testar diferentes cenários sem depender de uma API real, foi utilizado o **WireMock** para simular o serviço externo de comentários.

Exemplo de mapping:

```json
{
  "request": {
    "method": "GET",
    "url": "/comments/6a77f472d9c0e4347345115f"
  },
  "response": {
    "status": 200,
    "headers": {
      "Content-Type": "application/json"
    },
    "jsonBody": [
      {
        "author": "Willyan Anjos",
        "text": "Testando um comentário"
      }
    ]
  }
}
```

Com o WireMock é possível simular diferentes comportamentos da API externa, como:

* respostas com `200 OK`;
* erros `500 Internal Server Error`;
* indisponibilidade;
* respostas lentas;
* timeouts.

Isso permite observar as transições de estado do Circuit Breaker e validar o comportamento do fallback.

---

# 📡 API

A aplicação disponibiliza endpoints para gerenciamento e consulta das publicações.

## Listar publicações

```http
GET http://localhost:8080/api/v1/publications/
```

### Exemplo de response

```json
[
  {
    "id": "6a77f472d9c0e4347345115f",
    "title": "Dev de olho",
    "imageUrl": "http://localhost:8080/image.png",
    "text": "Onde você encontra",
    "comments": [
      {
        "author": "Willyan Anjos",
        "text": "Testando um comentário"
      }
    ]
  }
]
```

---

## Buscar publicação por ID

```http
GET http://localhost:8080/api/v1/publications/6a77f472d9c0e4347345115f
```

### Exemplo de response

```json
{
  "id": "6a77f472d9c0e4347345115f",
  "title": "Dev de olho",
  "imageUrl": "http://localhost:8080/image.png",
  "text": "Onde você encontra",
  "comments": [
    {
      "author": "Willyan Anjos",
      "text": "Testando um comentário"
    }
  ]
}
```

---

## Criar publicação

```http
POST http://localhost:8080/api/v1/publications
```

### Request body

```json
{
  "title": "Dev de olho",
  "imageUrl": "http://localhost:8080/image.png",
  "text": "Onde você encontra"
}
```

---

# 🧠 Conceitos explorados

Durante o desenvolvimento deste projeto foram aplicados e estudados conceitos importantes para sistemas distribuídos e arquiteturas de microserviços:

* Circuit Breaker
* Fault Tolerance
* Resiliência
* Graceful Degradation
* Fallback
* Cache com Redis
* Comunicação entre serviços
* Integração com APIs externas
* Spring Cloud OpenFeign
* Resilience4j
* Persistência NoSQL com MongoDB
* Simulação de serviços externos com WireMock
* Tratamento de falhas em sistemas distribuídos

---

# 💡 Principais aprendizados

O projeto demonstra que simplesmente realizar chamadas entre serviços não é suficiente em uma arquitetura distribuída.

É necessário considerar cenários como:

```text
Serviço indisponível
        ↓
Timeout
        ↓
Novas tentativas
        ↓
Consumo de recursos
        ↓
Possível falha em cascata
```

Com o Circuit Breaker:

```text
Falhas detectadas
        ↓
Circuit Breaker OPEN
        ↓
Chamadas bloqueadas
        ↓
Fallback
        ↓
Aplicação continua respondendo
```

Essa abordagem aumenta a resiliência da aplicação e reduz o impacto provocado pela indisponibilidade de serviços externos.

---

## 🚀 Próximas evoluções

Algumas melhorias que podem ser adicionadas ao projeto:

* Retry com Resilience4j
* Rate Limiter
* Bulkhead
* TimeLimiter
* métricas do Circuit Breaker;
* Spring Boot Actuator;
* Prometheus;
* Grafana;
* testes automatizados de resiliência;
* Docker Compose com toda a infraestrutura;
* observabilidade e monitoramento das transições do Circuit Breaker.

---

## 👨‍💻 Autor

**Willyan Anjos**

Projeto desenvolvido para aprofundamento em **Java, Spring Boot, sistemas distribuídos, tolerância a falhas e arquiteturas resilientes**.

# Spring AI Backend Demo

Small Spring Boot backend example showing how to use Spring AI with:

- `Controller` for HTTP APIs
- `Service` for AI interaction logic
- `Model` classes (`ChatRequest`, `ChatResponse`)

## Prerequisites

- Java 17+
- Maven 3.9+
- Ollama

## Run

1. Start Ollama and pull a local model:

```powershell
ollama pull llama3.1
ollama run llama3.1
```

2. Start Spring Boot app:

```powershell
mvn spring-boot:run
```

## APIs

### Ask AI

`POST /api/ai/chat`

```bash
curl -X POST http://localhost:8080/api/ai/chat \
  -H "Content-Type: application/json" \
  -d "{\"message\":\"Explain Spring AI in one paragraph\"}"
```

### Get History

`GET /api/ai/history`

```bash
curl http://localhost:8080/api/ai/history
```

### Delete One History Item

`DELETE /api/ai/history/{id}`

```bash
curl -X DELETE http://localhost:8080/api/ai/history/1
```

### Clear All History

`DELETE /api/ai/history`

```bash
curl -X DELETE http://localhost:8080/api/ai/history
```

## Browser UI

After starting the app, open:

- `http://localhost:8080`

Features in the page:
- Send prompts to `/api/ai/chat`
- See AI replies in chat view
- View/search stored history
- Delete one history item or clear all history

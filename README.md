# AI-Powered Content Generation API

A Spring Boot REST API that integrates with OpenAI GPT to generate, summarize, and classify text content. Demonstrates LLM integration, clean service layering, input validation, and structured error handling.

## Features
- ✍️ **Generate** — Create content from prompts with tone control (professional, casual, creative)
- 📄 **Summarize** — Condense text into bullet points, paragraph, or one sentence
- 🏷️ **Classify** — Categorize text into predefined categories with confidence scores
- ✅ **Validation** — Bean Validation on all request fields
- 🛡️ **Error Handling** — Global exception handler with structured error responses

## Project Structure

```
src/main/java/com/aiapi/
├── controller/
│   └── ContentController.java     # REST endpoints
├── service/
│   ├── ContentService.java        # Business logic
│   └── OpenAiService.java         # OpenAI API integration
├── model/
│   ├── GeneratedContent.java
│   ├── ContentSummary.java
│   └── ClassificationResult.java
├── dto/
│   ├── GenerateRequest.java
│   ├── SummarizeRequest.java
│   ├── ClassifyRequest.java
│   └── ApiResponse.java
└── exception/
    ├── AiServiceException.java
    └── GlobalExceptionHandler.java
```

## Quick Start

```bash
# Set your OpenAI API key
export OPENAI_API_KEY=your_key_here

# Build and run
mvn spring-boot:run
```

API docs at `http://localhost:8080/swagger-ui.html`

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/v1/content/generate` | Generate content from a prompt |
| `POST` | `/api/v1/content/summarize` | Summarize a block of text |
| `POST` | `/api/v1/content/classify` | Classify text into a category |
| `GET` | `/api/v1/content/health` | Health check |

## Example Requests

```bash
# Generate content
curl -X POST http://localhost:8080/api/v1/content/generate \
  -H "Content-Type: application/json" \
  -d '{"prompt": "Write a product description for a wireless keyboard", "tone": "professional"}'

# Summarize text
curl -X POST http://localhost:8080/api/v1/content/summarize \
  -H "Content-Type: application/json" \
  -d '{"text": "Your long text here...", "style": "bullet_points"}'

# Classify text
curl -X POST http://localhost:8080/api/v1/content/classify \
  -H "Content-Type: application/json" \
  -d '{"text": "Machine learning is revolutionizing healthcare diagnostics."}'
```

## Running Tests

```bash
mvn test
```

## Tech Stack
- **Java 17** + **Spring Boot 3.2**
- **OpenAI GPT** via WebClient (WebFlux)
- **Bean Validation** — request validation
- **Lombok** — boilerplate reduction
- **JUnit 5 + Mockito** — unit testing
- **Maven** — build tool

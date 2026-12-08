# AI Companion (Health-X)

A Spring Boot microservice that provides a health-focused AI chat assistant for the Health-X platform. It wraps Google Gemini (via Spring AI), keeps per-conversation memory, and personalises answers using the user's location and allergies. Endpoints are protected with JWT authentication.

## Features

- Chat endpoint backed by Google Gemini through Spring AI's `ChatClient`
- Conversation memory keyed by `chatId`, so follow-up questions have context
- Personalised system prompt using the user's **location** and **allergies**
- Stateless JWT authentication (OAuth2 resource server, RSA public key)
- Registers with a service registry via Spring Cloud Discovery
- Friendly error handling for rate-limited or overloaded AI responses (HTTP 503)

## Tech Stack

- Java 24
- Spring Boot, Spring Web, Spring Security (OAuth2 Resource Server)
- Spring AI (Google GenAI / Gemini)
- Spring Cloud (Discovery Client)
- Lombok
- Maven
- Docker

## Project Structure

```
src/main/java/com/FACTor/Health_X/AI_Companion/
├── AiCompanionApplication.java      # Entry point (@EnableDiscoveryClient)
├── controller/
│   └── ChatController.java          # POST /health-xai
├── dto/
│   ├── RequestDTO.java              # Incoming chat request
│   └── ChatResponse.java            # Outgoing chat response
├── logic/
│   ├── ChatClientConfig.java        # Builds the prompt, calls Gemini, manages memory
│   └── GlobalExceptionHandler.java  # Maps AI/API errors to HTTP responses
└── security/
    └── securityConfig.java          # JWT resource-server configuration

src/main/resources/
├── application.properties
├── prompts/Prompt-Guide.st          # System prompt template
└── certs/public.pem                 # Public key used to verify JWTs
```

## Prerequisites

- JDK 24
- Maven 3.9+
- A Google Gemini API key
- A JWT public key (`public.pem`) matching the key your auth service signs tokens with
- Docker (optional, for containerised runs)

## Configuration

Main settings in `src/main/resources/application.properties`:

| Property | Description |
|---|---|
| `spring.application.name` | Service name (`AI-Companion`) |
| `server.port` | Port the service listens on (`8084`) |
| `spring.ai.google.genai.api-key` | Gemini API key |
| `spring.ai.google.genai.chat.model` | Gemini model to use |
| `spring.ai.google.genai.chat.temperature` | Response randomness (`0.4`) |
| `spring.ai.google.genai.chat.thinking-level` | Reasoning effort (`LOW`) |
| `spring.security.oauth2.resourceserver.jwt.public-key-location` | Location of the JWT verification key (`classpath:certs/public.pem`) |

### Keep your API key out of source control

Do not commit the API key. Use an environment variable instead; Spring maps it automatically:

```bash
export SPRING_AI_GOOGLE_GENAI_API_KEY=your-key-here
```

Then remove the hardcoded value from `application.properties` (or set it to `${GEMINI_API_KEY}` and export that variable).

## Running Locally

```bash
mvn clean package -DskipTests
java -jar target/*.jar
```

Or run directly with Maven:

```bash
mvn spring-boot:run
```

The service starts on `http://localhost:8084`.

## Running with Docker

### Build

```bash
docker build -t ai-companion .
```

### Run

```bash
docker run -d \
  --name ai-companion \
  -p 8084:8084 \
  -e SPRING_AI_GOOGLE_GENAI_API_KEY=your-key-here \
  ai-companion
```

### Dockerfile

```dockerfile
FROM maven:3.9.9-eclipse-temurin-24 AS build
WORKDIR /ai-companion
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:24-jre-alpine
WORKDIR /ai-companion
COPY --from=build /ai-companion/target/*.jar ai-companion.jar
EXPOSE 8084
ENTRYPOINT ["java", "-jar", "ai-companion.jar"]
```

## API

### `POST /health-xai`

Send a message to the assistant.

**Authentication:** `Authorization: Bearer <JWT>` (required)

**Request body**

| Field | Type | Required | Description |
|---|---|---|---|
| `chatId` | string | No | Conversation ID. Omit or leave empty to start a new conversation |
| `prompt` | string | Yes | The user's message |
| `latitude` | number | No | User latitude, used for location-aware answers |
| `longitude` | number | No | User longitude |
| `allergies` | string[] | No | User's allergies, factored into the answer |

```json
{
  "chatId": "",
  "prompt": "What can I eat for breakfast nearby?",
  "latitude": 6.5244,
  "longitude": 3.3792,
  "allergies": ["peanuts", "shellfish"]
}
```

**Response**

```json
{
  "chatId": "b1f4c0de-1f2a-4c1e-9b7a-2d3f6a7e8c90",
  "reply": "..."
}
```

Save the returned `chatId` and send it with later requests to continue the same conversation.

**Example**

```bash
curl -X POST http://localhost:8084/health-xai \
  -H "Authorization: Bearer <JWT>" \
  -H "Content-Type: application/json" \
  -d '{"prompt": "Suggest a light dinner", "allergies": ["peanuts"]}'
```

**Error responses**

| Status | Meaning |
|---|---|
| `401` | Missing or invalid JWT |
| `503` | The AI provider is busy or rate-limited (Gemini 503 / 429). Retry shortly |
| `500` | Any other unexpected error |

## Security

- All endpoints require a valid JWT.
- Tokens are verified with the RSA public key at `certs/public.pem`.
- Roles are read from the token's `role` claim and prefixed with `ROLE_`.
- Sessions are stateless and CSRF protection is disabled (appropriate for a token-based API).

## Notes

- Conversation memory uses Spring AI's `ChatMemory` bean. Unless you configure a persistent store, history is kept in memory and is lost on restart.
- The system prompt lives in `src/main/resources/prompts/Prompt-Guide.st` and receives the `allergies` and `location` parameters.
- The service registers with a discovery server through `@EnableDiscoveryClient`. Configure the registry address (for example, Eureka's `eureka.client.service-url.defaultZone`) for your environment.

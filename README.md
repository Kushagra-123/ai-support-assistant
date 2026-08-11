````markdown
# 🤖 AI Customer Support Assistant

A production-shaped **Spring Boot AI application** that answers customer-support questions using **local Ollama LLMs, company PDF documentation, Retrieval-Augmented Generation (RAG), embeddings, chat memory, and AI tool calling**.

The project is built with **Java, Spring Boot, LangChain4j, and Ollama** and demonstrates how a traditional backend application can be extended with modern GenAI capabilities.

---

## 🚀 What This Project Does

The application acts as an AI-powered customer-support assistant.

A user can ask questions such as:

> What is the refund policy?

Instead of relying only on the LLM's knowledge, the application:

1. Receives the question through a REST API.
2. Converts the question into an embedding.
3. Searches the vector store for relevant PDF chunks.
4. Retrieves the most relevant documentation.
5. Sends the retrieved context to the LLM.
6. Generates an answer grounded in the company documentation.
7. Maintains conversation history using LangChain4j chat memory.

The application can also use tools for tasks such as **calculations and date/time operations**.

---

# 🏗️ Architecture

## Chat / RAG Flow

```text
                         User
                           |
                           | POST /chat
                           v
                  +-------------------+
                  |  ChatController   |
                  +---------+---------+
                            |
                            v
                  +-------------------+
                  |    ChatService    |
                  +---------+---------+
                            |
                            v
              +---------------------------+
              | CustomerSupportAssistant  |
              |      LangChain4j AI       |
              +-------------+-------------+
                            |
              +-------------+-------------+
              |             |             |
              v             v             v
        Chat Memory    Content        AI Tools
                       Retriever      Calculator
                           |          Date/Time
                           |
                           v
                  +-------------------+
                  | Semantic Search   |
                  |  Embedding Store  |
                  +---------+---------+
                            |
                            v
                     Relevant PDF
                        Chunks
                            |
                            v
                  +-------------------+
                  |   Ollama Chat     |
                  |    Qwen3 1.7B     |
                  +---------+---------+
                            |
                            v
                       AI Response
````

---

# 📄 Document / RAG Ingestion Flow

PDF documents are placed inside:

```text
src/main/resources/documents/
```

They are loaded using the `/documents/load` endpoint.

```text
              PDF Documents
                    |
                    | POST /documents/load
                    v
           +-------------------+
           | DocumentController|
           +---------+---------+
                     |
                     v
           +-------------------+
           | DocumentService   |
           +---------+---------+
                     |
                     v
              Apache PDFBox
                     |
                     v
              Extracted Text
                     |
                     v
             Text Chunking
          Recursive Splitter
                     |
                     v
               TextSegments
                     |
                     v
             nomic-embed-text
                     |
                     v
                Embeddings
                     |
                     v
          InMemoryEmbeddingStore
```

When a user later asks a question:

```text
User Question
     |
     v
Question Embedding
     |
     v
Vector Similarity Search
     |
     v
Relevant PDF Chunks
     |
     v
Qwen3 1.7B
     |
     v
Grounded Answer
```

---

# ✨ Features

## 1. Retrieval-Augmented Generation (RAG)

The assistant can answer questions using information stored in company PDF documentation.

The RAG pipeline is:

```text
PDF
 ↓
Text Extraction
 ↓
Chunking
 ↓
Embedding Generation
 ↓
Vector Store
 ↓
Semantic Retrieval
 ↓
Relevant Context
 ↓
LLM
 ↓
Final Answer
```

The current implementation uses:

```text
InMemoryEmbeddingStore
```

---

## 2. Local LLM with Ollama

The application uses Ollama to run models locally.

### Chat Model

```text
qwen3:1.7b
```

### Embedding Model

```text
nomic-embed-text
```

This means the application does not require an external LLM API for the current implementation.

---

## 3. Chat Memory

LangChain4j's:

```text
MessageWindowChatMemory
```

maintains the latest **10 messages** for a conversation.

The current application uses:

```text
default
```

as the conversation ID because the current `/chat` API does not accept a user ID or conversation ID.

The architecture can later be extended to:

```text
Authenticated User
        |
        v
Conversation ID
        |
        v
Chat Memory
```

without changing the overall AI-service architecture.

---

## 4. AI Tool Calling

The assistant has access to application tools.

Currently included:

```text
CalculatorTool
DateTool
```

For example:

```text
What is 12 multiplied by 7?
```

The AI can use the calculator tool instead of relying on its own arithmetic.

Another example:

```text
What is today's date?
```

The AI can invoke the date tool.

---

## 5. PDF Document Ingestion

PDFs can be added to:

```text
src/main/resources/documents/
```

and loaded using:

```http
POST /documents/load
```

The application uses:

* Apache PDFBox
* LangChain4j document loaders
* Recursive document splitting
* Ollama embeddings
* In-memory vector storage

---

## 6. Request Validation

The REST API uses Jakarta Bean Validation.

Invalid requests are handled before reaching the service layer.

---

## 7. Global Exception Handling

The application uses:

```java
@RestControllerAdvice
```

to provide centralized exception handling.

The `GlobalExceptionHandler` handles:

* Validation errors
* Constraint violations
* Illegal arguments
* Service failures
* Unexpected exceptions

Errors are returned using a consistent JSON structure:

```json
{
  "timestamp": "2026-08-11T15:36:29Z",
  "status": 500,
  "error": "Internal server error",
  "message": "An unexpected error occurred."
}
```

---

## 8. Typed Configuration

Application configuration is represented using:

```text
AppProperties
```

with Spring Boot's:

```text
@ConfigurationProperties
```

This keeps configuration separate from business logic and makes the Ollama, RAG, and chat-memory settings easy to change.

---

# 🛠️ Tech Stack

| Technology             | Purpose                         |
| ---------------------- | ------------------------------- |
| Java 23                | Backend development             |
| Spring Boot 4.1        | Application framework           |
| Spring Web             | REST APIs                       |
| LangChain4j            | AI/LLM orchestration            |
| Ollama                 | Local LLM runtime               |
| Qwen3 1.7B             | Chat model                      |
| nomic-embed-text       | Embedding model                 |
| Apache PDFBox          | PDF text extraction             |
| InMemoryEmbeddingStore | Vector storage                  |
| Maven                  | Build and dependency management |
| Jakarta Validation     | Request validation              |
| SLF4J                  | Application logging             |

---

# 📁 Project Structure

```text
src/main/java/com/kushagra/ai_support_assistant
│
├── ai/
│   └── CustomerSupportAssistant.java
│       └── LangChain4j AI-service contract
│
├── config/
│   ├── AppProperties.java
│   │   └── Typed application configuration
│   │
│   └── LangChainConfig.java
│       └── Ollama, embeddings, memory,
│           vector store, RAG and AI-service configuration
│
├── controller/
│   ├── ChatController.java
│   │   └── Chat REST API
│   │
│   └── DocumentController.java
│       └── Document ingestion REST API
│
├── exception/
│   ├── ApiError.java
│   │   └── Standard API error response
│   │
│   └── GlobalExceptionHandler.java
│       └── Centralized exception handling
│
├── model/
│   └── Request/response DTOs
│
├── service/
│   ├── ChatService.java
│   │   └── Coordinates chat requests
│   │
│   └── DocumentService.java
│       └── PDF ingestion and embedding generation
│
├── tools/
│   ├── CalculatorTool.java
│   └── DateTool.java
│       └── Functions callable by the AI
│
└── util/
    └── Supporting utilities


src/main/resources
│
├── documents/
│   └── Company PDF documentation
│
└── prompts/
    └── LLM system prompts
```

---

# 🔌 API Endpoints

## 1. Load Documents

```http
POST /documents/load
```

Example:

```bash
curl -X POST http://localhost:8080/documents/load
```

Example response:

```json
{
  "documentLoaded": 1,
  "chunksStored": 11,
  "message": "Documents loaded successfully"
}
```

This means the PDF was successfully:

```text
Loaded
  ↓
Parsed
  ↓
Split
  ↓
Embedded
  ↓
Stored
```

---

## 2. Chat

```http
POST /chat
```

Example:

```bash
curl -X POST http://localhost:8080/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"What is the refund policy?"}'
```

Example response:

```json
{
  "response": "The refund policy for Acme Cloud Services is..."
}
```

---

# 🧪 Example RAG Interaction

### User

```text
What is the refund policy?
```

### RAG Pipeline

```text
Question
   ↓
Embedding
   ↓
Vector similarity search
   ↓
Relevant PDF chunks
   ↓
Qwen3 1.7B
   ↓
Answer
```

### Example Answer

```text
The refund policy for Acme Cloud Services is:

- Full refunds are available within 30 calendar days of purchase
  for unused services.
- Refund requests can be submitted through the billing page
  or via email.
- Approved refunds are returned to the original payment method
  within 5–10 business days.
- Duplicate charges, billing errors and verified service outages
  may qualify for refunds.
```

The answer is grounded in the company documentation retrieved through the RAG pipeline.

---

# ⚙️ Configuration

The application uses `application.properties`.

```properties
spring.application.name=ai-support-assistant

server.port=${SERVER_PORT:8080}

app.ollama.base-url=${OLLAMA_BASE_URL:http://localhost:11434}
app.ollama.chat-model=${OLLAMA_CHAT_MODEL:qwen3:1.7b}
app.ollama.embedding-model=${OLLAMA_EMBEDDING_MODEL:nomic-embed-text}
app.ollama.timeout=${OLLAMA_TIMEOUT:PT120S}

app.chat-memory.max-messages=${CHAT_MEMORY_MAX_MESSAGES:10}

app.rag.max-results=${RAG_MAX_RESULTS:4}
app.rag.min-score=${RAG_MIN_SCORE:0.55}

logging.level.com.kushagra.ai_support_assistant=INFO
```

### Configuration Reference

| Property                       | Default                  | Environment Variable       |
| ------------------------------ | ------------------------ | -------------------------- |
| `server.port`                  | `8080`                   | `SERVER_PORT`              |
| `app.ollama.base-url`          | `http://localhost:11434` | `OLLAMA_BASE_URL`          |
| `app.ollama.chat-model`        | `qwen3:1.7b`             | `OLLAMA_CHAT_MODEL`        |
| `app.ollama.embedding-model`   | `nomic-embed-text`       | `OLLAMA_EMBEDDING_MODEL`   |
| `app.ollama.timeout`           | `PT120S`                 | `OLLAMA_TIMEOUT`           |
| `app.chat-memory.max-messages` | `10`                     | `CHAT_MEMORY_MAX_MESSAGES` |
| `app.rag.max-results`          | `4`                      | `RAG_MAX_RESULTS`          |
| `app.rag.min-score`            | `0.55`                   | `RAG_MIN_SCORE`            |

---

# 🚀 Getting Started

## Prerequisites

Install:

* Java 23
* Ollama
* Git

The project includes the Maven wrapper, so Maven does not need to be installed separately.

---

## 1. Clone the Repository

```bash
git clone https://github.com/Kushagra-123/ai-support-assistant.git
cd ai-support-assistant
```

---

## 2. Install Ollama Models

Install Ollama from:

[https://ollama.com/](https://ollama.com/)

Then pull the required models:

```bash
ollama pull qwen3:1.7b
ollama pull nomic-embed-text
```

Verify:

```bash
ollama list
```

You should see:

```text
qwen3:1.7b
nomic-embed-text
```

Ollama normally runs on:

```text
http://localhost:11434
```

---

## 3. Add Company Documents

Place PDF documents inside:

```text
src/main/resources/documents/
```

Example:

```text
src/main/resources/documents/
├── refund-policy.pdf
├── shipping-policy.pdf
└── faq.pdf
```

---

## 4. Start the Application

Using the Maven wrapper:

```bash
./mvnw spring-boot:run
```

Or:

```bash
mvn spring-boot:run
```

The application starts on:

```text
http://localhost:8080
```

---

## 5. Load the Documents

Run:

```bash
curl -X POST http://localhost:8080/documents/load
```

Example:

```json
{
  "documentLoaded": 1,
  "chunksStored": 11,
  "message": "Documents loaded successfully"
}
```

---

## 6. Ask the AI

```bash
curl -X POST http://localhost:8080/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"What is the refund policy?"}'
```

---

# 🧠 How RAG Works in This Project

The project separates **document ingestion** from **question answering**.

### During document ingestion

```text
PDF
 ↓
PDFBox
 ↓
Document
 ↓
Text Chunks
 ↓
Embedding Model
 ↓
Embedding Vectors
 ↓
Vector Store
```

### During a chat request

```text
User Question
 ↓
Embedding Model
 ↓
Query Vector
 ↓
Similarity Search
 ↓
Top Relevant Chunks
 ↓
LLM Context
 ↓
Qwen3
 ↓
Final Answer
```

This allows the assistant to answer questions based on private company documentation without putting the entire document into the prompt for every request.

---

# 💾 Current Vector Store

The project currently uses:

```java
InMemoryEmbeddingStore
```

This keeps the implementation simple and suitable for learning/local development.

### Important limitation

The vector store is **not persistent**.

Therefore, when the Spring Boot application restarts:

```text
Application Restart
       ↓
InMemoryEmbeddingStore is recreated
       ↓
Previous embeddings are lost
```

Documents therefore need to be loaded again:

```bash
curl -X POST http://localhost:8080/documents/load
```

---

# 🔐 Current Conversation Model

Currently the chat service uses:

```text
default
```

as the conversation ID.

This is because the current API is intentionally simple:

```http
POST /chat
{
  "message": "..."
}
```

A production version could change this to:

```http
POST /chat
{
  "conversationId": "abc123",
  "message": "..."
}
```

and associate conversations with authenticated users.

---

# 📊 RAG Configuration

The application currently retrieves up to four relevant chunks:

```properties
app.rag.max-results=4
app.rag.min-score=0.55
```

The application also logs retrieval information:

```text
RAG retrieved 1 document chunks
```

This makes it easier to understand and debug the retrieval stage.

---

# 🛡️ Error Handling

The application uses a centralized:

```java
@RestControllerAdvice
```

implementation.

The flow is:

```text
Controller
    |
    v
Exception
    |
    v
GlobalExceptionHandler
    |
    v
ApiError
    |
    v
Consistent JSON Response
```

Example:

```json
{
  "timestamp": "2026-08-11T15:36:29Z",
  "status": 400,
  "error": "Invalid request",
  "message": "..."
}
```

---

# 🔮 Future Improvements

The current implementation is intentionally focused on the core AI/RAG workflow.

Potential production enhancements include:

### Persistence

* Replace `InMemoryEmbeddingStore`
* PostgreSQL + pgvector
* Redis/vector database
* Persistent document metadata
* Document versioning

### Authentication

* Spring Security
* JWT authentication
* User-specific conversations
* Role-based access control

### RAG Improvements

* Metadata filtering
* Source citations
* Hybrid search
* Re-ranking
* Better chunking strategies
* Document deduplication
* Document deletion/re-indexing
* User-uploaded documents

### AI Improvements

* Streaming responses
* Additional LLM providers
* Agentic workflows
* MCP integrations
* Prompt/version management
* AI response evaluation
* Feedback collection

### Production Engineering

* Docker
* Docker Compose
* CI/CD
* Rate limiting
* Observability
* Metrics
* Distributed tracing
* Automated integration tests
* Load testing

---

# 🎯 Learning Goals

This project demonstrates practical implementation of:

* Spring Boot REST APIs
* LangChain4j AI Services
* Local LLM integration
* Ollama
* Retrieval-Augmented Generation
* Embeddings
* Semantic similarity search
* Vector stores
* PDF ingestion
* Chat memory
* AI tool calling
* Configuration management
* Request validation
* Global exception handling
* Structured logging
* Modular backend architecture
* GenAI integration with a Java backend

---

# 📌 Project Status

### Currently Working

* ✅ Spring Boot REST APIs
* ✅ Local Ollama integration
* ✅ Qwen3 1.7B chat model
* ✅ nomic-embed-text embeddings
* ✅ PDF ingestion
* ✅ PDF text extraction
* ✅ Text chunking
* ✅ Vector embeddings
* ✅ In-memory vector store
* ✅ Semantic retrieval
* ✅ RAG-based answers
* ✅ Chat memory
* ✅ Calculator tool
* ✅ Date/time tool
* ✅ Request validation
* ✅ Global exception handling
* ✅ Environment-based configuration

### Current Limitations

* ⚠️ In-memory vector store
* ⚠️ Single default conversation ID
* ⚠️ No authentication
* ⚠️ No persistent document storage
* ⚠️ No streaming responses

---

# 👨‍💻 Author

**Kushagra Bajpai**

Java Backend Developer | Spring Boot | GenAI | RAG | LangChain4j

GitHub:

[https://github.com/Kushagra-123](https://github.com/Kushagra-123)

---

## ⭐ If you find this project useful

Feel free to explore the implementation, raise issues, or suggest improvements.

```
```

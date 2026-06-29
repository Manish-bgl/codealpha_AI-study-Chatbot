# 🤖 AI Study Chatbot

A **Java Spring Boot** AI-powered chatbot for students — built with NLP, an FAQ scoring engine, and a premium light-themed React + Tailwind CSS web interface.

---

## 📋 Project Structure 

```
AI-Chatbot/
├── generate_kb.py                                   # Python script to generate 1000+ CS FAQs

├── frontend/                                        # React + Tailwind Frontend App
│   ├── package.json                                 # Node dependencies
│   ├── vite.config.js                               # Vite bundler config with API proxy
│   ├── tailwind.config.js                           # Tailwind CSS theme and styling config
│   ├── index.html                                   # App entry HTML
│   └── src/
│       ├── main.jsx                                 # React root entry
│       ├── App.jsx                                  # Main chat application component
│       ├── index.css                                # Global CSS + Tailwind directives
│       ├── api.js                                   # API client functions
│       └── components/                              # React UI components (Header, ChatWindow, etc.)
├── backend/                                         # Spring Boot Backend App
│   ├── pom.xml                                      # Maven build file
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/aichatbot/
│   │   │   │   ├── AiChatbotApplication.java        # Spring Boot entry point
│   │   │   │   ├── controller/
│   │   │   │   │   ├── ChatController.java          # REST: /api/chat, /api/faqs
│   │   │   │   │   └── AdminController.java         # REST: /api/admin/*
│   │   │   │   ├── service/
│   │   │   │   │   ├── ChatService.java             # Main orchestrator
│   │   │   │   │   ├── NlpService.java              # NLP pipeline
│   │   │   │   │   ├── FaqEngine.java               # Scoring & matching engine
│   │   │   │   │   ├── KnowledgeBaseService.java    # JSON knowledge base manager
│   │   │   │   │   ├── ResponseGenerator.java       # Response builder
│   │   │   │   │   └── SessionManager.java          # Session tracking
│   │   │   │   ├── model/
│   │   │   │   │   ├── FaqEntry.java                # FAQ data model
│   │   │   │   │   ├── ChatRequest.java             # Request DTO
│   │   │   │   │   ├── ChatResponse.java            # Response DTO
│   │   │   │   │   └── SessionContext.java          # Session model
│   │   │   │   └── config/
│   │   │   │       └── AppConfig.java               # Spring MVC + scheduling config
│   │   │   └── resources/
│   │   │       ├── application.properties           # Server + chatbot config
│   │   │       ├── knowledge_base.json              # 1110 FAQ entries on CS
│   │   │       └── stopwords.txt                    # NLP stop words
│   │   └── test/
│   │       └── java/com/aichatbot/
│   │           └── ChatbotTests.java                # 20 test cases (SRS Section 10)
```

---

## 🚀 How to Run

### Prerequisites
- Java 17+
- Maven 3.8+

### 1. Start the Spring Boot Backend

```bash
cd backend
mvn spring-boot:run
```
The backend API runs on **http://localhost:8080**.

### 2. Start the React Frontend

Open a new terminal window:
```bash
cd frontend
npm install
npm run dev
```

Open your browser: **http://localhost:5173** (or the port Vite provides)

### Run Tests

```bash
cd backend
mvn test
```

---

## 🏗️ Architecture (3-Tier MVC)

```
User Browser
    │  (HTTP/REST)
    ▼
ChatController / AdminController   ← Presentation Layer
    │
    ▼
ChatService (Pipeline Orchestrator)
    ├── NlpService         (NLP Pipeline)
    ├── FaqEngine          (Scoring & Matching)
    ├── ResponseGenerator  (Response Building)
    └── SessionManager     (Session Tracking)
    │
    ▼
KnowledgeBaseService               ← Data Layer
    │
    ▼
knowledge_base.json (1000+ FAQs)
```

---

## 🧠 NLP Pipeline

```
User Input
    │
    ▼  Stage 1: Normalization (lowercase, remove punctuation)
    ▼  Stage 2: Tokenization (split into words)
    ▼  Stage 3: Stop-word removal (filter "the", "is", "a", ...)
    ▼  Stage 4: Stemming (remove suffixes: -ing, -ed, -tion, ...)
    ▼
Keywords → FAQ Engine
```

---

## 🎯 FAQ Scoring Formula (SRS Section 5)

```
score = (overlap / faqKeywords) × 0.6   [Recall weight]
      + (overlap / queryTerms)  × 0.4   [Precision weight]
```

- **Confidence ≥ 0.60** → High (✅ green)
- **Confidence 0.35–0.59** → Medium (⚠️ yellow)
- **Confidence < 0.35** → Low / Fallback (❌ red)

---

## 📚 Knowledge Base Categories (1110+ FAQs)

The chatbot is strictly focused on **Computer Science** topics.

| Category | Description |
|---|---|
| 💻 Data Structures & Algorithms | Arrays, Trees, Sorting, Graphs, Searching |
| 🗄️ DBMS & OS | Normalization, ACID, Paging, Deadlocks |
| 🌐 Networks & Web Dev | TCP/IP, WebSockets, REST, APIs |
| 🧠 OOP & Core CS | Solid Principles, Design Patterns, JVM Memory |
| ⚙️ System Design & Distributed | Load Balancing, Sharding, CAP Theorem |
| 🔒 Security & Architecture | SQL Injection, Compilers, RISC vs CISC |

---

## 🌐 REST API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/chat` | Send a message, get bot response |
| GET | `/api/faqs` | List all FAQs (optional `?category=CS`) |
| GET | `/api/faqs/{id}` | Get specific FAQ by ID |
| GET | `/api/categories` | List all categories |
| GET | `/api/status` | Server status + stats |
| POST | `/api/admin/faq` | Add new FAQ entry |
| DELETE | `/api/admin/faq/{id}` | Delete FAQ entry |
| POST | `/api/admin/reload` | Reload knowledge base from disk |

### Example API Call

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "What is a binary search tree?", "sessionId": "my-session"}'
```

---

## ✅ Test Cases (SRS Section 10)

20 test cases covering:
- TC-01–05: NLP Pipeline (normalize, tokenize, stop-words, stem, keywords)
- TC-06–08: Knowledge Base (loading, lookup, category filter)
- TC-09–11: FAQ Engine (match known, category-filtered, no-match)
- TC-12–13: Admin CRUD (add FAQ, delete FAQ)
- TC-14–15: Intent Detection (greeting, help)
- TC-16–17: Full Pipeline (question, greeting)
- TC-18: Session Management
- TC-19: Related Topics
- TC-20: Edge Case (empty input)

---

## 🛠️ Tech Stack

| Component | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.2 |
| NLP | Custom NLP Pipeline (no external model required) |
| Build | Maven (Backend) / Vite (Frontend) |
| Frontend | React, Tailwind CSS, JavaScript |
| Data | JSON flat-file knowledge base (1110+ entries) |
| Logging | SLF4J + Logback |





# Clinical Question Answering with Evidence Attribution

> **Educational / Research Prototype** — Uses synthetic patient data only. Not a medical diagnosis tool. Not for clinical use.

---

## Overview

An AI-powered clinical information retrieval system that lets users ask natural-language questions about a selected patient's medical history. Answers are grounded in structured database records with clickable evidence citations.

**Key features:**
- 🔍 Ask clinical questions, get evidence-backed answers
- 📌 Clickable citations showing the exact source record  
- 📈 Lab trend charts with INCREASING / DECREASING / STABLE classification
- 🕐 Chronological medical timeline
- ⚠️ Automated contradiction detection
- 📄 PDF document upload and evidence extraction
- 📊 Synthea CSV dataset import with progress tracking
- 🤖 Optional Gemini AI integration (gracefully disabled when no API key)

---

## Technology Stack

| Layer | Technology |
|---|---|
| Frontend | React 19, Vite, Tailwind CSS v3, Axios, React Router v7, Recharts, Lucide React |
| Backend | Java 21, Spring Boot 3.3.4, Spring Web, Spring Data JPA, Hibernate |
| Database | MySQL 8+ |
| AI | Google Gemini API (direct REST, via `RestTemplate`) |
| Document processing | Apache PDFBox 3.x |
| CSV parsing | OpenCSV |
| API docs | Springdoc / Swagger UI |
| Build | Maven (backend), npm / Vite (frontend) |

> **Note on ChromaDB / Spring AI starters:** Spring AI Chroma starter requires a running Chroma instance and GCP project at startup, causing failures without full infra. This project instead uses **keyword-based evidence retrieval from MySQL** (`evidence_chunks` table), which is reliable, deterministic, and patient-isolated. See `RagService.java` for details.

---

## Project Structure

```
clinic-final/
├── backend/                  # Spring Boot application
│   ├── src/main/java/com/clinicqa/
│   │   ├── ai/               # Gemini AI service (conditional)
│   │   ├── analytics/        # Lab trend analysis
│   │   ├── config/           # CORS, OpenAPI, Async, FileStorage
│   │   ├── controller/       # REST controllers
│   │   ├── document/         # PDF upload & PDFBox extraction
│   │   ├── dto/              # Data transfer objects
│   │   ├── entity/           # JPA entities
│   │   ├── evaluation/       # RAG pipeline evaluation
│   │   ├── evidence/         # Evidence building & contradiction detection
│   │   ├── exception/        # Global exception handling
│   │   ├── importdata/       # Synthea CSV import + demo data loader
│   │   ├── rag/              # RAG pipeline
│   │   ├── repository/       # Spring Data repositories
│   │   ├── service/          # Patient service
│   │   └── timeline/         # Medical timeline service
│   ├── src/main/resources/
│   │   ├── application.yml   # Configuration
│   │   └── db/migration/     # Flyway SQL migrations
│   └── dataset/csv/          # Place Synthea CSV files here
├── frontend/                 # React / Vite application
│   └── src/
│       ├── components/       # Layout, EvidencePanel, PatientCard, etc.
│       ├── pages/            # PatientsPage, PatientDetailPage, QaPage, etc.
│       └── services/         # Axios API client
└── .env.example              # Environment variable template
```

---

## Prerequisites

- Java 21+
- Maven 3.9+
- MySQL 8+
- Node.js 18+ and npm
- (Optional) Google Gemini API key from [Google AI Studio](https://aistudio.google.com)

---

## Setup Instructions

### 1. Clone and configure environment

```bash
cp .env.example .env
# Edit .env with your MySQL password and optional Gemini API key
```

### 2. Create the MySQL database

```sql
CREATE DATABASE IF NOT EXISTS clinical_qa CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Or let the JDBC URL auto-create it (the default URL includes `createDatabaseIfNotExist=true`).

### 3. Configure environment variables

The backend reads these environment variables (or you can edit `application.yml`):

| Variable | Default | Description |
|---|---|---|
| `DB_USERNAME` | `root` | MySQL username |
| `DB_PASSWORD` | _(empty)_ | MySQL password |
| `AI_ENABLED` | `false` | Set `true` to enable Gemini AI |
| `GEMINI_API_KEY` | _(empty)_ | Gemini API key |
| `UPLOAD_DIR` | `./uploads` | PDF upload directory |
| `CSV_DIRECTORY` | `./dataset/csv` | Synthea CSV directory |
| `CORS_ORIGINS` | `http://localhost:5173` | Frontend origins |

### 4. Start the backend

```bash
cd backend

# Windows PowerShell:
$env:DB_PASSWORD="your_password"; mvn spring-boot:run

# Or set via -D flags:
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-DDB_PASSWORD=yourpassword"
```

The backend starts on **http://localhost:8080**.  
Flyway automatically creates all 13 database tables on first run.

**Demo data:** If the database is empty, two clearly-labeled `[DEMO]` patients ("Alice Demo" and "Bob Demo") are auto-loaded with synthetic observations, conditions, and medications.

### 5. Start the frontend

```bash
cd frontend
npm install   # if not already done
npm run dev
```

Frontend runs on **http://localhost:5173** (proxies `/api` → `http://localhost:8080`).

---

## Importing Synthea Dataset

1. Download the [Synthea 1,000-patient CSV sample](https://synthea.mitre.org/downloads).
2. Extract and place CSV files in `backend/dataset/csv/`:
   ```
   backend/dataset/csv/
   ├── patients.csv
   ├── encounters.csv
   ├── conditions.csv
   ├── medications.csv
   ├── observations.csv
   ├── procedures.csv
   └── allergies.csv
   ```
3. Use the **Import Data** page in the frontend, or call the API:
   ```bash
   curl -X POST http://localhost:8080/api/import/synthea \
     -H "Content-Type: application/json" \
     -d '{"csvDirectory":"./dataset/csv"}'
   ```
4. After import completes, go to any patient → click **Build Evidence** to enable Q&A.

Import is **idempotent** — safe to run multiple times. Duplicate rows are skipped.

---

## API Documentation

Swagger UI: **http://localhost:8080/swagger-ui.html**

### Key endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/patients` | List patients (paginated, searchable) |
| GET | `/api/patients/{id}` | Patient detail |
| GET | `/api/patients/{id}/overview` | Overview with counts and active records |
| GET | `/api/patients/{id}/timeline` | Chronological event timeline |
| GET | `/api/patients/{id}/lab-trends` | Lab trend for a specific observation name |
| GET | `/api/patients/{id}/lab-types` | Available lab test types |
| GET | `/api/patients/{id}/contradictions` | Detected contradictions |
| POST | `/api/patients/{id}/ask` | Ask a clinical question (RAG) |
| POST | `/api/patients/{id}/evidence/build` | Build evidence chunks for Q&A |
| POST | `/api/patients/{id}/documents/upload` | Upload a PDF document |
| POST | `/api/import/synthea` | Start Synthea CSV import |
| GET | `/api/import/status` | Import job history |
| GET | `/api/evidence/{id}` | Evidence chunk detail |
| POST | `/api/evaluation/run/{patientId}` | Run RAG evaluation |
| GET | `/api/evaluation/results/{patientId}` | Evaluation results |

---

## Enabling AI (Gemini)

By default, AI is **disabled** — the system uses keyword-based evidence retrieval and returns structured summaries.

To enable Gemini:

```bash
# Set in .env or as environment variables:
AI_ENABLED=true
GEMINI_API_KEY=your_key_here
```

The AI system prompt enforces:
- Answer only using supplied evidence
- Do not invent medications, diagnoses, lab values, or dates
- Explicitly flag when evidence is insufficient
- Report conflicts instead of guessing
- Include citations referencing the evidence records

---

## Running Tests

```bash
cd backend
mvn test
```

**17 tests** cover:
- Patient service (isolation, CRUD, overview)
- Lab trend analysis (INCREASING, DECREASING, STABLE, edge cases)
- Evidence building and contradiction detection

---

## Architecture Notes

### Patient Isolation
Every query in `PatientService`, `RagService`, `EvidenceService`, and `TimelineService` is scoped by `patientId`. Cross-patient data leakage is prevented at the repository layer.

### Evidence Attribution
Each answer returns an `evidence[]` array with:
- `recordType` (CONDITION, MEDICATION, OBSERVATION, etc.)
- `recordDate`
- `chunkText` (the exact text supporting the claim)
- `clinicalValue` and `unit` (for lab results)
- `sourceRecordId` (links back to the originating DB row)
- `sourceDocumentName` (for PDF-sourced evidence)

### Contradiction Detection
Rule-based: detects overlapping conflicting conditions, medication stop/start anomalies, and clinical observation value conflicts within the same patient.

### Lab Trends
Requires ≥2 measurements. Classifies as INCREASING, DECREASING, or STABLE using linear regression slope. All trend data includes absolute change, percentage change, and historical data points for the chart.

---

## Limitations

1. **No vector embeddings:** ChromaDB integration requires a running Chroma server and GCP project; this was excluded to allow offline operation. RAG uses keyword matching over `evidence_chunks`.
2. **No authentication:** This is a research prototype. Add Spring Security before any production use.
3. **Demo data only by default:** Real patient data requires importing Synthea CSV files.
4. **Gemini AI optional:** Without an API key, answers are structured summaries of retrieved evidence.
5. **Not for clinical use:** All data is synthetic. Never use this system for real medical decisions.

---

## License

Educational / research use only. Synthetic data from [Project Synthea](https://synthea.mitre.org) by MITRE.

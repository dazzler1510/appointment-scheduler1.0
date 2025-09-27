# AI-Powered Appointment Scheduler Assistant (Spring Boot, Java 17)

Pipeline: **OCR → Entity Extraction → Normalization → Guardrails → Final JSON**

## What this does
- Accepts **typed text** or **images** (photos/scans of notes/emails).
- Runs **OCR** (Tesseract via Tess4J) for images.
- Extracts entities: `date_phrase`, `time_phrase`, `department`.
- Normalizes to ISO date/time in **Asia/Kolkata** by default.
- Returns **guardrail** status `needs_clarification` if anything is ambiguous.
- Exposes clean REST APIs + **Swagger UI**.

---

## Requirements
- **Java 17**
- **Maven 3.8+**
- **Tesseract OCR** (for image OCR only)
  - Windows (recommended): install from https://github.com/UB-Mannheim/tesseract/wiki
  - Ensure `tessdata` is accessible. You can set `app.tesseract.datapath` in `application.properties` to the tessdata folder,
    e.g. `C:/Program Files/Tesseract-OCR/tessdata` (Windows) or `/usr/share/tesseract-ocr/4.00/tessdata` (Linux).
  - Alternatively set env var `TESSDATA_PREFIX`.

> Typed text endpoints work without Tesseract installed.

---

## Build & Run (Local)
```bash
# from project root
mvn clean package

# run
mvn spring-boot:run
# or
java -jar target/appointment-scheduler-1.0.0.jar
```

Server runs at `http://localhost:8080`

### Swagger UI
Open: `http://localhost:8080/swagger-ui/index.html`

---

## (Optional) Expose via ngrok
```bash
# download ngrok and login (once)
ngrok http 8080
```
Use the forwarded URL in Postman/curl.

---

## API Overview

### 1) Parse from Text
`POST /api/v1/appointments/parse/text`

Headers (optional):
- `X-Ref-Date: YYYY-MM-DD` → freeze "today" for deterministic normalization
- `X-TZ: Asia/Kolkata` → override timezone

Body:
```json
{ "text": "Book dentist next Friday at 3pm" }
```

Sample Response:
```json
{
  "ocr": { "raw_text": "Book dentist next Friday at 3pm", "confidence": 0.9 },
  "entities": {
    "entities": { "date_phrase": "next Friday", "time_phrase": "3pm", "department": "dentist" },
    "entities_confidence": 0.9
  },
  "normalization": {
    "normalized": { "date": "2025-10-03", "time": "15:00", "tz": "Asia/Kolkata" },
    "normalization_confidence": 0.95
  },
  "final_result": {
    "appointment": { "department": "Dentistry", "date": "2025-10-03", "time": "15:00", "tz": "Asia/Kolkata" },
    "status": "ok"
  }
}
```
> Note: date depends on today's date unless you pass `X-Ref-Date`.

### 2) Parse from Image (OCR + pipeline)
`POST /api/v1/appointments/parse/image` (multipart/form-data)

Form-data:
- `image`: file (png/jpg/jpeg)
- `overrideText` (optional): if supplied, will **bypass OCR** and use this as raw text

Headers (optional): same as above.

---

## Curl Examples

### Text
```bash
curl -X POST "http://localhost:8080/api/v1/appointments/parse/text"  -H "Content-Type: application/json"  -H "X-Ref-Date: 2025-09-26"  -H "X-TZ: Asia/Kolkata"  -d '{ "text": "Book dentist next Friday at 3pm" }'
```

### Image
```bash
curl -X POST "http://localhost:8080/api/v1/appointments/parse/image"  -H "X-Ref-Date: 2025-09-26"  -F "image=@/absolute/path/to/note.jpg"
```

### Image with override text (skip OCR)
```bash
curl -X POST "http://localhost:8080/api/v1/appointments/parse/image"  -H "X-Ref-Date: 2025-09-26"  -F "image=@/absolute/path/to/blank.jpg"  -F "overrideText=book dentist nxt Friday @ 3 pm"
```

---

## Guardrails / Exit Conditions

If anything important is missing or ambiguous, you get:
```json
{"status":"needs_clarification","message":"Ambiguous date/time or department"}
```

This service returns `422` with a `needs_clarification` body whenever:
- Department cannot be resolved to a canonical department
- Date cannot be normalized
- Time cannot be normalized

---

## Architecture

**Controller** → **PipelineService** → ( **OcrService** → **EntityExtractionService** → **NormalizationService** ) → Guardrails

- **OcrService**: Uses Tess4J to read text from images (or passes through typed text).
- **EntityExtractionService**: Regex-driven NER extracting `date_phrase`, `time_phrase`, and department (keyword mapping/synonyms).
- **NormalizationService**: Converts phrases like “next Friday” and “3pm” to ISO `yyyy-MM-dd` and `HH:mm` using `Asia/Kolkata` timezone (configurable).
- **Guardrails**: If any of department/date/time is missing or low-confidence, respond with `needs_clarification`.

> Confidence values are heuristic and transparent.

---

## Configuration
`src/main/resources/application.properties`:
```yaml
app:
  timezone: Asia/Kolkata
  tesseract:
    datapath: "" # set to tessdata dir if Tess4J cannot auto-detect
```

---

## Postman
A Postman collection is included under `/postman/AppointmentScheduler.postman_collection.json`

---

## Notes
- The pipeline is pure Java (no external paid AI services). Intended for local/cloud demo.
- Extend **DepartmentMapper** to add more departments/synonyms.
- Extend **DateTimeParserUtil** to support more phrases (e.g., “next to next Friday”).

---

# SmartStudy AI

SmartStudy AI is a study assistant web app. Paste in lecture notes, readings, or a syllabus excerpt, and it generates a plain-English summary, a set of flashcards, and practice questions to help you study — powered by the Anthropic Claude API.

## What it does

- **Summarize** — turns your notes into a short, plain-English summary.
- **Flashcards** — generates flip-style flashcards (term/concept on the front, definition on the back) you can page through.
- **Practice questions** — generates practice questions with answers and a difficulty rating (easy/medium/hard), shown as an expandable list.

## Tech Stack

- **Frontend:** React (Vite, functional components + hooks) with Tailwind CSS (via CDN)
- **Backend:** Python Flask (REST API, calls the Claude API server-side so the API key never reaches the browser)
- **AI:** Anthropic Claude API (`claude-sonnet-4-6`)

## Project structure

```
study-assistant/
├── backend/          # Flask API (/api/generate)
└── frontend/         # React + Vite app
```

## Running it locally

### 1. Backend

```bash
cd backend
python3 -m venv venv
source venv/bin/activate   # Windows: venv\Scripts\activate
pip install -r requirements.txt
cp .env.example .env
```

Open `.env` and add your Anthropic API key:

```
ANTHROPIC_API_KEY=your-api-key-here
```

Start the server on port 8080 (the frontend expects the API on this port):

```bash
flask run --port 8080
```

The API will be available at `http://localhost:8080`.

### 2. Frontend

In a separate terminal:

```bash
cd frontend
npm install
npm run dev
```

The app will be available at `http://localhost:5173` (default Vite port).

## How it works

1. Paste your notes into the left panel and click **Generate Study Materials**.
2. The frontend POSTs your notes to the Flask backend at `http://localhost:8080/api/generate`.
3. The backend calls the Claude API with a system prompt that returns a structured JSON payload (summary, flashcards, practice questions).
4. The right panel renders the results across three tabs: Summary, Flashcards, and Practice.

## Environment variables

| Variable            | Where           | Description                     |
| -------------------- | --------------- | -------------------------------- |
| `ANTHROPIC_API_KEY`  | `backend/.env`  | Your Anthropic API key. Never commit this file — it's excluded via `.gitignore`. |

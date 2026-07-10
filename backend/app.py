import json
import os

from anthropic import Anthropic
from dotenv import load_dotenv
from flask import Flask, jsonify, request
from flask_cors import CORS

load_dotenv()

app = Flask(__name__)
CORS(app)

client = Anthropic(api_key=os.environ.get("ANTHROPIC_API_KEY"))

MODEL = "claude-sonnet-4-6"

SYSTEM_PROMPT = """You are a study assistant that helps students learn from their notes.
Always respond in valid JSON only — no markdown, no preamble, no backticks.
Your response must follow this exact schema:
{
  "summary": "<2-3 sentence plain English summary of the notes>",
  "flashcards": [
    { "front": "<concept or term>", "back": "<definition or explanation>" }
  ],
  "questions": [
    { "question": "<practice question>", "answer": "<answer>", "difficulty": "easy" | "medium" | "hard" }
  ]
}
Generate exactly 6 flashcards and 4 practice questions."""


def extract_json(text):
    text = text.strip()
    if text.startswith("```"):
        text = text.strip("`")
        if text.startswith("json"):
            text = text[4:]
        text = text.strip()
    return json.loads(text)


@app.route("/api/generate", methods=["POST"])
def generate():
    data = request.get_json(silent=True) or {}
    notes = data.get("notes", "").strip()
    mode = data.get("mode", "all")

    if not notes:
        return jsonify({"error": "No notes provided."}), 400

    try:
        response = client.messages.create(
            model=MODEL,
            max_tokens=4096,
            system=SYSTEM_PROMPT,
            messages=[{"role": "user", "content": notes}],
        )

        text = next(
            (block.text for block in response.content if block.type == "text"), ""
        )
        result = extract_json(text)

        if mode == "summary":
            result = {"summary": result.get("summary", "")}
        elif mode == "flashcards":
            result = {"flashcards": result.get("flashcards", [])}
        elif mode == "questions":
            result = {"questions": result.get("questions", [])}

        return jsonify(result)

    except json.JSONDecodeError:
        return jsonify({"error": "Failed to parse AI response as JSON."}), 500
    except Exception as e:
        return jsonify({"error": str(e)}), 500


if __name__ == "__main__":
    app.run(debug=True, port=5000)

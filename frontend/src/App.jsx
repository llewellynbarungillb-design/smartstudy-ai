import { useState } from "react";
import InputPanel from "./components/InputPanel.jsx";
import FlashcardDeck from "./components/FlashcardDeck.jsx";
import PracticeQuestions from "./components/PracticeQuestions.jsx";
import Summary from "./components/Summary.jsx";

const TABS = ["Summary", "Flashcards", "Practice"];

export default function App() {
  const [notes, setNotes] = useState("");
  const [results, setResults] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [activeTab, setActiveTab] = useState("Summary");

  const handleGenerate = async () => {
    if (!notes.trim() || loading) return;
    setLoading(true);
    setError("");

    try {
      const res = await fetch("http://localhost:8080/api/generate", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ notes, mode: "all" }),
      });

      const data = await res.json();

      if (!res.ok) {
        throw new Error(data.error || "Something went wrong generating study materials.");
      }

      setResults(data);
      setActiveTab("Summary");
    } catch (err) {
      setError(err.message || "Failed to reach the server.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-slate-900 text-white">
      <header className="border-b border-slate-800 px-8 py-5">
        <h1 className="text-2xl font-bold tracking-tight">SmartStudy AI</h1>
        <p className="text-slate-400 text-sm mt-1">
          Turn your notes into flashcards, practice questions, and summaries — instantly.
        </p>
      </header>

      {error && (
        <div className="mx-8 mt-4 bg-red-900/40 border border-red-700 text-red-200 text-sm rounded-lg px-4 py-3">
          {error}
        </div>
      )}

      <main className="flex flex-col lg:flex-row gap-6 p-8">
        <section className="w-full lg:w-2/5">
          <InputPanel
            notes={notes}
            setNotes={setNotes}
            onGenerate={handleGenerate}
            loading={loading}
          />
        </section>

        <section className="w-full lg:w-3/5">
          <div className="bg-slate-800/50 border border-slate-700 rounded-xl min-h-[400px] flex flex-col">
            <div className="flex border-b border-slate-700">
              {TABS.map((tab) => (
                <button
                  key={tab}
                  onClick={() => setActiveTab(tab)}
                  className={`px-5 py-3 text-sm font-medium transition-colors ${
                    activeTab === tab
                      ? "text-blue-400 border-b-2 border-blue-500"
                      : "text-slate-400 hover:text-slate-200"
                  }`}
                >
                  {tab}
                </button>
              ))}
            </div>

            <div className="p-6 flex-1 flex items-center justify-center">
              {loading ? (
                <div className="flex flex-col items-center gap-3 text-slate-400">
                  <div className="w-8 h-8 border-4 border-slate-600 border-t-blue-500 rounded-full animate-spin" />
                  <p>Generating study materials...</p>
                </div>
              ) : !results ? (
                <p className="text-slate-500 text-center">
                  Your study materials will appear here
                </p>
              ) : (
                <div className="w-full self-start">
                  {activeTab === "Summary" && <Summary summary={results.summary} />}
                  {activeTab === "Flashcards" && (
                    <FlashcardDeck flashcards={results.flashcards} />
                  )}
                  {activeTab === "Practice" && (
                    <PracticeQuestions questions={results.questions} />
                  )}
                </div>
              )}
            </div>
          </div>
        </section>
      </main>
    </div>
  );
}

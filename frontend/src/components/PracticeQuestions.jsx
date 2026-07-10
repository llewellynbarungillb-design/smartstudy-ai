import { useState } from "react";

const difficultyStyles = {
  easy: "bg-green-600/20 text-green-400 border border-green-600/40",
  medium: "bg-yellow-600/20 text-yellow-400 border border-yellow-600/40",
  hard: "bg-red-600/20 text-red-400 border border-red-600/40",
};

export default function PracticeQuestions({ questions }) {
  const [openIndex, setOpenIndex] = useState(null);

  if (!questions || questions.length === 0) {
    return <p className="text-slate-400">No practice questions available.</p>;
  }

  const toggle = (i) => setOpenIndex(openIndex === i ? null : i);

  return (
    <div className="flex flex-col gap-3">
      {questions.map((q, i) => (
        <div
          key={i}
          className="bg-slate-800 border border-slate-700 rounded-lg overflow-hidden"
        >
          <button
            onClick={() => toggle(i)}
            className="w-full flex items-center justify-between gap-3 p-4 text-left hover:bg-slate-700/50 transition-colors"
          >
            <span className="font-medium">{q.question}</span>
            <span
              className={`shrink-0 text-xs font-semibold px-2 py-1 rounded-full capitalize ${
                difficultyStyles[q.difficulty] || difficultyStyles.medium
              }`}
            >
              {q.difficulty}
            </span>
          </button>
          {openIndex === i && (
            <div className="px-4 pb-4 text-slate-300 text-sm border-t border-slate-700 pt-3">
              {q.answer}
            </div>
          )}
        </div>
      ))}
    </div>
  );
}

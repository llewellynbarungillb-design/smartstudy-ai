import { useState } from "react";

export default function FlashcardDeck({ flashcards }) {
  const [index, setIndex] = useState(0);
  const [flipped, setFlipped] = useState(false);

  if (!flashcards || flashcards.length === 0) {
    return <p className="text-slate-400">No flashcards available.</p>;
  }

  const card = flashcards[index];

  const goTo = (newIndex) => {
    setFlipped(false);
    setIndex(newIndex);
  };

  const handlePrev = () => goTo((index - 1 + flashcards.length) % flashcards.length);
  const handleNext = () => goTo((index + 1) % flashcards.length);

  return (
    <div className="flex flex-col items-center">
      <div
        className="flip-card w-full max-w-md h-64 cursor-pointer"
        onClick={() => setFlipped((f) => !f)}
      >
        <div className={`flip-card-inner relative w-full h-full ${flipped ? "flipped" : ""}`}>
          <div className="flip-card-front absolute inset-0 bg-slate-800 border border-slate-700 rounded-xl shadow-lg flex items-center justify-center p-6 text-center">
            <p className="text-xl font-medium">{card.front}</p>
          </div>
          <div className="flip-card-back absolute inset-0 bg-blue-600 rounded-xl shadow-lg flex items-center justify-center p-6 text-center">
            <p className="text-lg">{card.back}</p>
          </div>
        </div>
      </div>

      <p className="text-slate-400 text-sm mt-4">
        Card {index + 1} of {flashcards.length} — click card to flip
      </p>

      <div className="flex gap-3 mt-4">
        <button
          onClick={handlePrev}
          className="px-4 py-2 bg-slate-700 hover:bg-slate-600 rounded-lg text-sm font-medium"
        >
          Previous
        </button>
        <button
          onClick={handleNext}
          className="px-4 py-2 bg-slate-700 hover:bg-slate-600 rounded-lg text-sm font-medium"
        >
          Next
        </button>
      </div>
    </div>
  );
}

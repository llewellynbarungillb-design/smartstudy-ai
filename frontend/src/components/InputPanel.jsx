export default function InputPanel({ notes, setNotes, onGenerate, loading }) {
  return (
    <div className="bg-slate-800 rounded-xl p-6 border border-slate-700 h-full flex flex-col">
      <h2 className="text-lg font-semibold mb-3">Your Notes</h2>
      <textarea
        value={notes}
        onChange={(e) => setNotes(e.target.value)}
        placeholder="Paste your lecture notes, readings, or syllabus here..."
        className="w-full min-h-[200px] flex-1 resize-y bg-slate-900 border border-slate-700 rounded-lg p-4 text-sm text-slate-100 placeholder-slate-500 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
      />
      <div className="flex items-center justify-between mt-2 text-xs text-slate-400">
        <span>{notes.length} characters</span>
      </div>
      <button
        onClick={onGenerate}
        disabled={!notes.trim() || loading}
        className="mt-4 w-full bg-blue-600 hover:bg-blue-500 disabled:bg-slate-700 disabled:text-slate-500 disabled:cursor-not-allowed text-white font-medium py-3 rounded-lg transition-colors"
      >
        {loading ? "Generating..." : "Generate Study Materials"}
      </button>
    </div>
  );
}

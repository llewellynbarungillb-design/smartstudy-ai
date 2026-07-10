export default function Summary({ summary }) {
  if (!summary) {
    return <p className="text-slate-400">No summary available.</p>;
  }

  return (
    <div className="bg-slate-800 border border-slate-700 rounded-xl p-6">
      <p className="text-lg leading-relaxed text-slate-100">{summary}</p>
    </div>
  );
}

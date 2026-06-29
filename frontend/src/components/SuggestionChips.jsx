import { SUGGESTIONS } from '../constants';

export default function SuggestionChips({ onSelect, visible }) {
  if (!visible) return null;

  return (
    <div className="px-4 sm:px-6 pb-2 animate-fade-in">
      <p className="text-xs text-slate-400 font-medium mb-2">Try asking:</p>
      <div className="flex flex-wrap gap-2">
        {SUGGESTIONS.map((s, i) => (
          <button
            key={i}
            id={`suggestion-${i}`}
            onClick={() => onSelect(s)}
            className="text-xs text-primary-700 bg-primary-50 border border-primary-200 rounded-full
                       px-3 py-1.5 hover:bg-primary-100 hover:border-primary-400 hover:shadow-sm
                       transition-smooth font-medium"
          >
            {s}
          </button>
        ))}
      </div>
    </div>
  );
}

import { CATEGORIES } from '../constants';

// Renders markdown-like text: **bold**, `code`, bullet lists
function renderText(text) {
  if (!text) return null;
  const lines = text.split('\n');
  return lines.map((line, li) => {
    // Bullet point
    if (line.startsWith('• ') || line.startsWith('- ')) {
      const content = line.replace(/^[•\-]\s/, '');
      return (
        <li key={li} className="ml-3">
          {renderInline(content)}
        </li>
      );
    }
    // Heading with **
    if (line.startsWith('**') && line.endsWith('**')) {
      return (
        <p key={li} className="font-semibold text-slate-800 mt-1">
          {line.replace(/\*\*/g, '')}
        </p>
      );
    }
    if (!line.trim()) return <br key={li} />;
    return <p key={li} className="leading-relaxed">{renderInline(line)}</p>;
  });
}

function renderInline(text) {
  // Split on **bold** and `code` patterns
  const parts = text.split(/(\*\*[^*]+\*\*|`[^`]+`)/g);
  return parts.map((part, i) => {
    if (part.startsWith('**') && part.endsWith('**')) {
      return <strong key={i} className="font-semibold text-slate-900">{part.slice(2, -2)}</strong>;
    }
    if (part.startsWith('`') && part.endsWith('`')) {
      return <code key={i} className="font-mono bg-primary-50 text-primary-700 px-1.5 py-0.5 rounded text-[0.82em]">{part.slice(1, -1)}</code>;
    }
    return part;
  });
}

function ConfidenceBadge({ score }) {
  if (score === undefined || score === null) return null;
  const pct = Math.round(score * 100);
  let color = 'text-emerald-700 bg-emerald-50 border-emerald-200';
  let label = 'High';
  if (pct < 60) { color = 'text-amber-700 bg-amber-50 border-amber-200'; label = 'Medium'; }
  if (pct < 35) { color = 'text-red-600 bg-red-50 border-red-200'; label = 'Low'; }
  return (
    <span className={`inline-flex items-center gap-1 text-[10px] font-semibold px-1.5 py-0.5 rounded border ${color}`}>
      {label} {pct}%
    </span>
  );
}

function CategoryTag({ category }) {
  if (!category) return null;
  const meta = CATEGORIES.find(c => c.id === category);
  if (!meta) return null;
  return (
    <span className="inline-flex items-center gap-1 text-[10px] font-medium text-slate-500 bg-slate-100 px-1.5 py-0.5 rounded border border-slate-200">
      {meta.icon} {meta.label}
    </span>
  );
}

export default function MessageBubble({ message }) {
  const isUser = message.role === 'user';

  if (isUser) {
    return (
      <div className="flex justify-end animate-slide-up">
        <div className="max-w-[78%] sm:max-w-[65%]">
          <div className="bg-gradient-to-br from-primary-600 to-primary-700 text-white rounded-2xl rounded-br-sm px-4 py-3 shadow-chat">
            <p className="text-sm leading-relaxed">{message.text}</p>
          </div>
          <p className="text-[10px] text-slate-400 mt-1 text-right pr-1">{message.time}</p>
        </div>
      </div>
    );
  }

  // Bot message
  const hasList = message.text && (message.text.includes('• ') || message.text.includes('- '));

  return (
    <div className="flex items-end gap-2 animate-slide-up">
      {/* Avatar */}
      <div className="w-7 h-7 rounded-full bg-gradient-to-br from-primary-500 to-primary-700 flex items-center justify-center text-sm flex-shrink-0 shadow-sm">
        🤖
      </div>

      <div className="max-w-[82%] sm:max-w-[70%]">
        {/* Bubble */}
        <div className="bg-white border border-slate-200 rounded-2xl rounded-bl-sm px-4 py-3 shadow-card">
          <div className={`msg-text text-sm text-slate-700 space-y-1 ${hasList ? 'list-disc' : ''}`}>
            {renderText(message.text)}
          </div>

          {/* Footer: tags */}
          {(message.confidence !== undefined || message.category) && (
            <div className="flex items-center gap-2 mt-2.5 pt-2 border-t border-slate-100">
              {message.category && <CategoryTag category={message.category} />}
              {message.confidence !== undefined && <ConfidenceBadge score={message.confidence} />}
            </div>
          )}
        </div>

        {/* Related topics */}
        {message.related && message.related.length > 0 && (
          <div className="mt-1.5 flex flex-wrap gap-1.5">
            {message.related.map((q, i) => (
              <button
                key={i}
                onClick={() => message.onRelatedClick?.(q)}
                className="text-[11px] text-primary-600 bg-primary-50 border border-primary-200 rounded-full px-2.5 py-0.5 hover:bg-primary-100 transition-smooth font-medium"
              >
                💡 {q}
              </button>
            ))}
          </div>
        )}

        <p className="text-[10px] text-slate-400 mt-1 pl-1">{message.time}</p>
      </div>
    </div>
  );
}

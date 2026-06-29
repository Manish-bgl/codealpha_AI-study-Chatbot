import { useState, useRef, useEffect } from 'react';

export default function InputArea({ onSend, disabled }) {
  const [text, setText] = useState('');
  const textareaRef = useRef(null);

  // Auto-resize textarea
  useEffect(() => {
    const el = textareaRef.current;
    if (!el) return;
    el.style.height = 'auto';
    el.style.height = Math.min(el.scrollHeight, 120) + 'px';
  }, [text]);

  function handleSend() {
    const trimmed = text.trim();
    if (!trimmed || disabled) return;
    onSend(trimmed);
    setText('');
    if (textareaRef.current) {
      textareaRef.current.style.height = 'auto';
    }
  }

  function handleKeyDown(e) {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      handleSend();
    }
  }

  const canSend = text.trim().length > 0 && !disabled;

  return (
    <div className="bg-white border-t border-slate-200 px-4 sm:px-6 py-3 shadow-[0_-1px_6px_rgba(0,0,0,0.05)]">
      <div className={`
        flex items-end gap-2 bg-slate-50 border rounded-2xl px-3 py-2
        transition-smooth
        ${disabled ? 'border-slate-200' : 'border-slate-300 focus-within:border-primary-400 focus-within:shadow-input focus-within:bg-white'}
      `}>
        {/* Text input */}
        <textarea
          ref={textareaRef}
          id="chat-input"
          rows={1}
          value={text}
          onChange={e => setText(e.target.value)}
          onKeyDown={handleKeyDown}
          disabled={disabled}
          placeholder="Ask any Computer Science question…"
          className="flex-1 resize-none bg-transparent text-sm text-slate-800 placeholder-slate-400
                     outline-none leading-relaxed py-0.5 min-h-[24px] max-h-[120px]
                     disabled:opacity-50"
        />

        {/* Send button */}
        <button
          id="send-btn"
          onClick={handleSend}
          disabled={!canSend}
          className={`
            flex-shrink-0 w-9 h-9 rounded-xl flex items-center justify-center
            transition-smooth font-bold text-sm
            ${canSend
              ? 'bg-primary-600 text-white hover:bg-primary-700 shadow-md hover:shadow-lg hover:scale-105 active:scale-95'
              : 'bg-slate-200 text-slate-400 cursor-not-allowed'
            }
          `}
          aria-label="Send message"
        >
          {disabled ? (
            <svg className="w-4 h-4 animate-spin" fill="none" viewBox="0 0 24 24">
              <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" />
              <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v4l3-3-3-3v4a8 8 0 100 16v-4l-3 3 3 3v-4a8 8 0 01-8-8z" />
            </svg>
          ) : (
            <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2.5} d="M12 19V5m0 0l-7 7m7-7l7 7" />
            </svg>
          )}
        </button>
      </div>

      <p className="text-[10px] text-slate-400 text-center mt-1.5">
        Press <kbd className="font-mono bg-slate-100 border border-slate-200 px-1 rounded text-[10px]">Enter</kbd> to send
        · <kbd className="font-mono bg-slate-100 border border-slate-200 px-1 rounded text-[10px]">Shift+Enter</kbd> for new line
      </p>
    </div>
  );
}

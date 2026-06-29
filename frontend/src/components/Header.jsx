import { CATEGORIES } from '../constants';

export default function Header({ activeCategory, onCategoryChange, status }) {
  const activeMeta = CATEGORIES.find(c => c.id === activeCategory) || CATEGORIES[0];

  return (
    <header className="bg-white border-b border-slate-200 sticky top-0 z-20 shadow-sm">
      {/* Top bar */}
      <div className="flex items-center justify-between px-4 sm:px-6 h-14">
        {/* Logo + Title */}
        <div className="flex items-center gap-3">
          <div className="relative">
            <div className="w-9 h-9 bg-gradient-to-br from-primary-500 to-primary-700 rounded-xl flex items-center justify-center text-white text-lg font-bold shadow-md animate-pulse-ring">
              🤖
            </div>
          </div>
          <div>
            <h1 className="text-base font-700 text-slate-800 leading-tight font-semibold">
              CS StudyBot <span className="text-primary-600">AI</span>
            </h1>
            <p className="text-xs text-slate-400 leading-none">Computer Science Assistant</p>
          </div>
        </div>

        {/* Status indicator */}
        <div className="flex items-center gap-2">
          {status && (
            <span className="text-xs text-slate-500 hidden sm:block">
              {status.faqCount?.toLocaleString()} topics
            </span>
          )}
          <div className="flex items-center gap-1.5 bg-emerald-50 text-emerald-700 text-xs font-medium px-2.5 py-1 rounded-full border border-emerald-200">
            <span className="w-1.5 h-1.5 rounded-full bg-emerald-500 animate-pulse" />
            Online
          </div>
        </div>
      </div>

      {/* Category filter chips — horizontal scroll */}
      <div className="px-4 sm:px-6 pb-2.5 overflow-x-auto scrollbar-none">
        <div className="flex items-center gap-2 w-max">
          {CATEGORIES.map(cat => {
            const isActive = activeCategory === cat.id;
            return (
              <button
                key={cat.id}
                id={`cat-${cat.id}`}
                onClick={() => onCategoryChange(cat.id)}
                className={`
                  flex items-center gap-1.5 px-3 py-1.5 rounded-full text-xs font-medium
                  whitespace-nowrap transition-smooth border
                  ${isActive
                    ? 'bg-primary-600 text-white border-primary-600 shadow-chat chip-active'
                    : 'bg-white text-slate-600 border-slate-200 hover:bg-primary-50 hover:border-primary-300 hover:text-primary-700'
                  }
                `}
              >
                <span>{cat.icon}</span>
                <span>{cat.label}</span>
              </button>
            );
          })}
        </div>
      </div>
    </header>
  );
}

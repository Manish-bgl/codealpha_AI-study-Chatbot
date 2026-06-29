import { useState, useEffect, useCallback } from 'react';
import Header from './components/Header';
import ChatWindow from './components/ChatWindow';
import InputArea from './components/InputArea';
import SuggestionChips from './components/SuggestionChips';
import { sendMessage, getStatus } from './api';
import { CATEGORIES } from './constants';

let msgIdCounter = 0;
function nextId() { return ++msgIdCounter; }

function nowTime() {
  return new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
}

const WELCOME_MSG = {
  id: nextId(),
  role: 'bot',
  text: `Welcome! 👋 I'm your **CS StudyBot AI** — a Computer Science assistant trained on **1,000+ topics** across:\n\n• **Data Structures & Algorithms** — Trees, Heaps, Sorting, Graphs\n• **Systems** — OS, Networks, DBMS, Distributed Systems\n• **Engineering** — OOP, System Design, Software Engineering\n• **Specialised** — Compilers, Architecture, Security, Web Dev\n\nPick a category above or just type your question below!`,
  time: nowTime(),
  confidence: undefined,
  category: undefined,
  related: [],
};

export default function App() {
  const [messages, setMessages] = useState([WELCOME_MSG]);
  const [isTyping, setIsTyping] = useState(false);
  const [activeCategory, setActiveCategory] = useState('all');
  const [status, setStatus] = useState(null);
  const [backendOnline, setBackendOnline] = useState(true);

  // Load server status on mount
  useEffect(() => {
    getStatus()
      .then(s => { setStatus(s); setBackendOnline(true); })
      .catch(() => setBackendOnline(false));
  }, []);

  const addMessage = useCallback((msg) => {
    setMessages(prev => [...prev, { id: nextId(), time: nowTime(), ...msg }]);
  }, []);

  const handleSend = useCallback(async (text) => {
    // Add user message immediately
    addMessage({ role: 'user', text });
    setIsTyping(true);

    try {
      const data = await sendMessage(text, activeCategory === 'all' ? null : activeCategory);

      // Build related question strings from response
      const related = (data.relatedTopics || [])
        .slice(0, 3)
        .map(r => typeof r === 'string' ? r : r.question)
        .filter(Boolean);

      addMessage({
        role: 'bot',
        text: data.botResponse || 'Sorry, I could not process that.',
        confidence: data.confidenceScore,
        category: data.matchedCategory,
        related,
        isFallback: data.fallback,
      });
    } catch {
      addMessage({
        role: 'bot',
        text: '⚠️ Could not reach the server. Make sure the Spring Boot backend is running on port 8080.',
        isFallback: true,
      });
    } finally {
      setIsTyping(false);
    }
  }, [activeCategory, addMessage]);

  const handleRelatedClick = useCallback((question) => {
    handleSend(question);
  }, [handleSend]);

  const showSuggestions = messages.length <= 1 && !isTyping;

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-100 via-primary-50 to-indigo-100 flex flex-col">
      {/* Offline banner */}
      {!backendOnline && (
        <div className="bg-amber-50 border-b border-amber-200 text-amber-800 text-xs text-center py-1.5 px-4 font-medium">
          ⚠️ Backend offline — start the Spring Boot server with IntelliJ, then refresh.
        </div>
      )}

      {/* Chat card */}
      <div className="flex flex-col flex-1 max-w-3xl w-full mx-auto my-0 sm:my-4 sm:rounded-2xl overflow-hidden shadow-[0_4px_32px_rgba(79,70,229,0.12)] bg-white sm:max-h-[calc(100vh-2rem)] h-screen sm:h-auto">

        {/* Header with categories */}
        <Header
          activeCategory={activeCategory}
          onCategoryChange={setActiveCategory}
          status={status}
        />

        {/* Messages */}
        <ChatWindow
          messages={messages}
          isTyping={isTyping}
          onRelatedClick={handleRelatedClick}
        />

        {/* Suggestion chips — only when empty */}
        <SuggestionChips
          visible={showSuggestions}
          onSelect={handleSend}
        />

        {/* Input bar */}
        <InputArea
          onSend={handleSend}
          disabled={isTyping}
        />
      </div>

      {/* Subtle footer */}
      <p className="text-center text-[10px] text-slate-400 py-2 hidden sm:block">
        CS StudyBot AI · 1,110+ topics · Powered by Spring Boot + React
      </p>
    </div>
  );
}

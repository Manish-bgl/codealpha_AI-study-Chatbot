/**
 * AI Study Chatbot — Frontend JavaScript
 * Handles REST API communication, UI rendering, and chat interactions.
 */

// ─── State ────────────────────────────────────────────────────────────────────
const state = {
  sessionId: null,
  activeCategory: '',
  messageCount: 0,
  matchedCount: 0,
  isDarkMode: true,
  isSidebarOpen: window.innerWidth > 768,
};

// ─── DOM Refs ─────────────────────────────────────────────────────────────────
const messagesArea    = document.getElementById('messagesArea');
const userInput       = document.getElementById('userInput');
const sendBtn         = document.getElementById('sendBtn');
const typingIndicator = document.getElementById('typingIndicator');
const charCounter     = document.getElementById('charCounter');
const messageCountEl  = document.getElementById('messageCount');
const matchRateEl     = document.getElementById('matchRate');
const confidenceBadge = document.getElementById('confidenceBadge');
const lastScoreEl     = document.getElementById('lastScore');
const toast           = document.getElementById('toast');
const sidebar         = document.getElementById('sidebar');
const themeIcon       = document.getElementById('themeIcon');
const themeText       = document.getElementById('themeText');

// ─── Init ─────────────────────────────────────────────────────────────────────
document.addEventListener('DOMContentLoaded', () => {
  setupEventListeners();
  generateSessionId();
  userInput.focus();
  if (window.innerWidth > 768) {
    sidebar.classList.add('open');
  }
});

function generateSessionId() {
  state.sessionId = 'sess_' + Math.random().toString(36).substring(2, 15) +
                    '_' + Date.now().toString(36);
}

// ─── Event Listeners ──────────────────────────────────────────────────────────
function setupEventListeners() {
  // Auto-resize textarea
  userInput.addEventListener('input', () => {
    userInput.style.height = 'auto';
    userInput.style.height = Math.min(userInput.scrollHeight, 120) + 'px';
    const len = userInput.value.length;
    charCounter.textContent = `${len}/500`;
    charCounter.style.color = len > 450 ? '#EF4444' : '';
  });

  // Send on Enter (Shift+Enter = new line)
  userInput.addEventListener('keydown', (e) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      sendMessage();
    }
  });

  // Category chips
  document.querySelectorAll('.category-chip').forEach(chip => {
    chip.addEventListener('click', () => {
      document.querySelectorAll('.category-chip').forEach(c => c.classList.remove('active'));
      chip.classList.add('active');
      state.activeCategory = chip.dataset.category;
      showToast(`Filtering by: ${chip.dataset.category || 'All Topics'}`);
    });
  });

  // Close sidebar on outside click (mobile)
  document.addEventListener('click', (e) => {
    if (window.innerWidth <= 768 &&
        sidebar.classList.contains('open') &&
        !sidebar.contains(e.target) &&
        e.target.id !== 'menuToggle') {
      sidebar.classList.remove('open');
    }
  });
}

// ─── Send Message ─────────────────────────────────────────────────────────────
async function sendMessage() {
  const text = userInput.value.trim();
  if (!text || sendBtn.disabled) return;

  // Append user message
  appendMessage('user', text);
  userInput.value = '';
  userInput.style.height = 'auto';
  charCounter.textContent = '0/500';

  // Show typing indicator
  showTyping(true);
  sendBtn.disabled = true;

  try {
    const response = await callChatAPI(text);
    showTyping(false);
    appendBotMessage(response, text);
    updateStats(response);
  } catch (error) {
    showTyping(false);
    appendMessage('bot', '⚠️ Could not connect to the server. Make sure the Spring Boot backend is running on port 8080.');
    showToast('Connection error. Check if server is running.', 'error');
    console.error('Chat API error:', error);
  } finally {
    sendBtn.disabled = false;
    userInput.focus();
  }
}

// ─── API Call ─────────────────────────────────────────────────────────────────
async function callChatAPI(message) {
  const payload = {
    message: message,
    sessionId: state.sessionId,
    category: state.activeCategory || null,
  };

  const response = await fetch('/api/chat', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  });

  if (!response.ok) {
    throw new Error(`HTTP error ${response.status}`);
  }

  const data = await response.json();

  // Store the session ID from the server
  if (data.sessionId) {
    state.sessionId = data.sessionId;
  }

  return data;
}

// ─── Append Messages ──────────────────────────────────────────────────────────
function appendMessage(type, text) {
  const div = document.createElement('div');
  div.className = `message ${type === 'user' ? 'user-message' : 'bot-message'}`;

  const avatar = type === 'user'
    ? `<div class="message-avatar user-avatar">U</div>`
    : `<div class="message-avatar bot-avatar">${botAvatarSVG(24)}</div>`;

  const bubble = `
    <div class="message-content">
      <div class="message-bubble">
        <p>${escapeAndFormat(text)}</p>
      </div>
      <span class="message-time">${getTime()}</span>
    </div>`;

  div.innerHTML = type === 'user'
    ? bubble + avatar
    : avatar + bubble;

  messagesArea.appendChild(div);
  scrollToBottom();
  state.messageCount++;
  messageCountEl.textContent = state.messageCount;
}

function appendBotMessage(data, originalQuestion) {
  const div = document.createElement('div');
  div.className = `message bot-message ${data.fallback ? 'fallback-message' : ''}`;

  const avatar = `<div class="message-avatar bot-avatar">${botAvatarSVG(24)}</div>`;

  // Format the bot response
  let bubbleContent = formatBotResponse(data.botResponse);

  // Add confidence chip
  if (!data.fallback && data.confidenceScore > 0) {
    const level = data.confidenceScore >= 0.6 ? 'high' : data.confidenceScore >= 0.35 ? 'medium' : 'low';
    const pct   = Math.round(data.confidenceScore * 100);
    bubbleContent += `<div style="margin-top:10px;">
      <span class="confidence-chip ${level}">🎯 Confidence: ${pct}%</span>
      ${data.matchedCategory ? `<span class="category-tag" style="background:rgba(108,99,255,0.15);color:#8B84FF;">${data.matchedCategory}</span>` : ''}
    </div>`;
  }

  // Add extracted keywords
  if (data.extractedKeywords && data.extractedKeywords.length > 0 && !data.fallback) {
    bubbleContent += `<div class="keywords-display">🔍 Keywords: ${data.extractedKeywords.join(', ')}</div>`;
  }

  // Add related topics
  if (data.relatedTopics && data.relatedTopics.length > 0) {
    const chips = data.relatedTopics.slice(0, 3).map(topic =>
      `<span class="related-topic-chip" onclick="fetchAndAskRelated('${topic}')">📎 ${topic}</span>`
    ).join('');
    bubbleContent += `<div class="related-topics">🔗 Related: ${chips}</div>`;
  }

  div.innerHTML = `
    ${avatar}
    <div class="message-content">
      <div class="message-bubble">${bubbleContent}</div>
      <span class="message-time">${getTime()}</span>
    </div>`;

  messagesArea.appendChild(div);
  scrollToBottom();
}

// ─── Format Helpers ───────────────────────────────────────────────────────────

/**
 * Format bot response: convert markdown-style **bold**, *italic*, bullet lists.
 */
function formatBotResponse(text) {
  if (!text) return '';

  let html = escapeHtml(text);

  // Bold **text**
  html = html.replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>');

  // Italic/muted *text*
  html = html.replace(/\*(.*?)\*/g, '<em>$1</em>');

  // Code `text`
  html = html.replace(/`(.*?)`/g, '<code>$1</code>');

  // Bullet points (lines starting with •, -, *)
  html = html.split('\n').map(line => {
    line = line.trim();
    if (line.startsWith('• ') || line.startsWith('- ') || line.startsWith('* ')) {
      return `<li>${line.substring(2)}</li>`;
    }
    return line ? `<p>${line}</p>` : '';
  }).join('');

  // Wrap consecutive <li> in <ul>
  html = html.replace(/(<li>.*?<\/li>)+/gs, (match) => `<ul>${match}</ul>`);

  return html;
}

function escapeHtml(text) {
  const div = document.createElement('div');
  div.textContent = text;
  return div.innerHTML;
}

function escapeAndFormat(text) {
  return escapeHtml(text).replace(/\n/g, '<br>');
}

function getTime() {
  return new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
}

function scrollToBottom() {
  messagesArea.scrollTo({ top: messagesArea.scrollHeight, behavior: 'smooth' });
}

// ─── Typing Indicator ─────────────────────────────────────────────────────────
function showTyping(visible) {
  typingIndicator.style.display = visible ? 'flex' : 'none';
  if (visible) scrollToBottom();
}

// ─── Stats Update ─────────────────────────────────────────────────────────────
function updateStats(data) {
  if (!data.fallback && data.confidenceScore > 0) {
    state.matchedCount++;
    const rate = Math.round((state.matchedCount / state.messageCount) * 100);
    matchRateEl.textContent = `${rate}%`;

    // Show confidence in header
    const pct = Math.round(data.confidenceScore * 100);
    lastScoreEl.textContent = `${pct}%`;
    confidenceBadge.style.display = 'flex';
  } else {
    matchRateEl.textContent = state.matchedCount > 0
      ? `${Math.round((state.matchedCount / state.messageCount) * 100)}%`
      : '—';
  }
}

// ─── Related Topic Quick Ask ──────────────────────────────────────────────────
async function fetchAndAskRelated(faqId) {
  try {
    const resp = await fetch(`/api/faqs/${faqId}`);
    if (resp.ok) {
      const faq = await resp.json();
      sendQuickQuestion(faq.question);
    }
  } catch (e) {
    showToast('Could not load related topic', 'error');
  }
}

// ─── Quick Question ───────────────────────────────────────────────────────────
function sendQuickQuestion(question) {
  userInput.value = question;
  userInput.dispatchEvent(new Event('input'));
  sendMessage();
  // Close sidebar on mobile
  if (window.innerWidth <= 768) {
    sidebar.classList.remove('open');
  }
}

// ─── Toggle Theme ─────────────────────────────────────────────────────────────
function toggleTheme() {
  state.isDarkMode = !state.isDarkMode;
  document.body.classList.toggle('dark-mode', state.isDarkMode);
  document.body.classList.toggle('light-mode', !state.isDarkMode);
  themeIcon.textContent = state.isDarkMode ? '☀️' : '🌙';
  themeText.textContent = state.isDarkMode ? 'Light Mode' : 'Dark Mode';
  showToast(`Switched to ${state.isDarkMode ? 'Dark' : 'Light'} Mode`);
}

// ─── Toggle Sidebar ───────────────────────────────────────────────────────────
function toggleSidebar() {
  sidebar.classList.toggle('open');
}

// ─── Clear Chat ───────────────────────────────────────────────────────────────
function clearChat() {
  // Keep only welcome message
  while (messagesArea.children.length > 1) {
    messagesArea.removeChild(messagesArea.lastChild);
  }
  state.messageCount = 0;
  state.matchedCount = 0;
  messageCountEl.textContent = '0';
  matchRateEl.textContent = '—';
  confidenceBadge.style.display = 'none';
  generateSessionId();
  showToast('Chat cleared. New session started!');
}

// ─── Toast Notification ───────────────────────────────────────────────────────
function showToast(message, type = 'info') {
  toast.textContent = message;
  toast.style.borderColor = type === 'error' ? '#EF4444' : 'var(--border)';
  toast.classList.add('show');
  setTimeout(() => toast.classList.remove('show'), 2800);
}

// ─── Modal ────────────────────────────────────────────────────────────────────
function closeModal() {
  document.getElementById('modalOverlay').classList.remove('open');
}

// ─── Bot Avatar SVG ───────────────────────────────────────────────────────────
function botAvatarSVG(size) {
  const s = size;
  const h = s / 2;
  return `<svg viewBox="0 0 ${s} ${s}" fill="none" xmlns="http://www.w3.org/2000/svg" style="width:${s}px;height:${s}px;">
    <circle cx="${h}" cy="${h}" r="${h - 1}" fill="url(#bg${s})"/>
    <circle cx="${h * 0.68}" cy="${h * 0.78}" r="${h * 0.18}" fill="white" opacity="0.9"/>
    <circle cx="${h * 1.32}" cy="${h * 0.78}" r="${h * 0.18}" fill="white" opacity="0.9"/>
    <rect x="${h * 0.58}" y="${h * 1.18}" width="${h * 0.84}" height="${h * 0.16}" rx="${h * 0.08}" fill="white" opacity="0.8"/>
    <defs>
      <linearGradient id="bg${s}" x1="0" y1="0" x2="${s}" y2="${s}">
        <stop offset="0%" stop-color="#6C63FF"/>
        <stop offset="100%" stop-color="#3ECFCF"/>
      </linearGradient>
    </defs>
  </svg>`;
}

// ─── Resize Handler ───────────────────────────────────────────────────────────
window.addEventListener('resize', () => {
  if (window.innerWidth > 768) {
    sidebar.classList.add('open');
  } else {
    sidebar.classList.remove('open');
  }
});

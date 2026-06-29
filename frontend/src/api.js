import { API_BASE } from './constants';

let sessionId = null;

export async function sendMessage(message, category = null) {
  const body = { message };
  if (sessionId) body.sessionId = sessionId;
  if (category && category !== 'all') body.category = category;

  const res = await fetch(`${API_BASE}/chat`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  });
  if (!res.ok) throw new Error('Server error');
  const data = await res.json();
  if (data.sessionId) sessionId = data.sessionId;
  return data;
}

export async function getCategories() {
  const res = await fetch(`${API_BASE}/categories`);
  if (!res.ok) throw new Error('Failed to fetch categories');
  return res.json();
}

export async function getStatus() {
  const res = await fetch(`${API_BASE}/status`);
  if (!res.ok) throw new Error('Failed to fetch status');
  return res.json();
}

export function getSessionId() {
  return sessionId;
}

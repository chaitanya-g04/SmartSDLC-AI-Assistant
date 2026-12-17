const API_BASE = '/api/v1';

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, {
    headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
    ...options,
  });

  if (response.status === 204) return null;

  const payload = await response.json().catch(() => ({}));
  if (!response.ok) {
    throw new Error(payload.message || `Request failed (${response.status})`);
  }
  return payload;
}

export const api = {
  health: () => request('/health'),
  listConversations: () => request('/conversations'),
  getMessages: (id) => request(`/conversations/${encodeURIComponent(id)}/messages`),
  deleteConversation: (id) => request(`/conversations/${encodeURIComponent(id)}`, { method: 'DELETE' }),
  chat: (body) => request('/chat', { method: 'POST', body: JSON.stringify(body) }),
};

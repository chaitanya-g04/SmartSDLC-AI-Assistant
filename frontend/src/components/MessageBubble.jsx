import React from 'react';

function renderParts(content) {
  const parts = [];
  const pattern = /```([\w+#.-]*)\s*\n([\s\S]*?)```/g;
  let lastIndex = 0;
  let match;
  let key = 0;

  while ((match = pattern.exec(content)) !== null) {
    if (match.index > lastIndex) {
      parts.push({ type: 'text', value: content.slice(lastIndex, match.index), key: key++ });
    }
    parts.push({ type: 'code', language: match[1] || 'code', value: match[2].replace(/\n$/, ''), key: key++ });
    lastIndex = pattern.lastIndex;
  }
  if (lastIndex < content.length) {
    parts.push({ type: 'text', value: content.slice(lastIndex), key: key++ });
  }
  if (parts.length === 0) parts.push({ type: 'text', value: content, key: 0 });
  return parts;
}

export default function MessageBubble({ message }) {
  const isAssistant = message.role === 'ASSISTANT';
  const parts = renderParts(message.content || '');

  async function copy(value) {
    try {
      await navigator.clipboard.writeText(value);
    } catch {
      // Clipboard permissions vary by browser; the code remains selectable.
    }
  }

  return (
    <article className={`message-row ${isAssistant ? 'assistant' : 'user'}`}>
      <div className={`avatar ${isAssistant ? 'ai-avatar' : 'user-avatar'}`}>{isAssistant ? '✦' : 'You'}</div>
      <div className="message-main">
        <div className="message-meta">
          <strong>{isAssistant ? 'SmartSDLC Assistant' : 'You'}</strong>
          <span>{message.taskType || 'CHAT'} · {message.language || '—'}</span>
        </div>
        <div className="message-content">
          {parts.map((part) => part.type === 'code' ? (
            <div className="code-block" key={part.key}>
              <div className="code-header"><span>{part.language}</span><button type="button" onClick={() => copy(part.value)}>Copy code</button></div>
              <pre><code>{part.value}</code></pre>
            </div>
          ) : <p className="text-part" key={part.key}>{part.value}</p>)}
        </div>
      </div>
    </article>
  );
}

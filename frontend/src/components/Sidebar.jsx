import React from 'react';

export default function Sidebar({ conversations, activeId, onNew, onSelect, onDelete, loading }) {
  return (
    <aside className="sidebar">
      <div className="brand-row">
        <div className="brand-mark">S</div>
        <div><div className="brand-name">SmartSDLC</div><div className="brand-subtitle">AI CODE ASSISTANT</div></div>
      </div>
      <button className="new-chat-button" onClick={onNew} type="button"><span>＋</span> New conversation</button>
      <div className="sidebar-section-title">RECENT CONVERSATIONS</div>
      <div className="conversation-list">
        {loading && <div className="sidebar-empty">Loading history…</div>}
        {!loading && conversations.length === 0 && <div className="sidebar-empty">Your conversations will appear here.</div>}
        {conversations.map((conversation) => (
          <div className={`conversation-item ${conversation.id === activeId ? 'active' : ''}`} key={conversation.id}>
            <button className="conversation-select" type="button" onClick={() => onSelect(conversation.id)} title={conversation.title}>
              <span className="conversation-icon">◷</span><span className="conversation-title">{conversation.title}</span>
            </button>
            <button className="delete-chat" type="button" title="Delete conversation" onClick={() => onDelete(conversation.id)}>×</button>
          </div>
        ))}
      </div>
      <div className="sidebar-footer">
        <div className="status-dot" /> Local development workspace
        <small>Java · Spring Boot · React</small>
      </div>
    </aside>
  );
}

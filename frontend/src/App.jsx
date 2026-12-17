import React, { useEffect, useMemo, useRef, useState } from 'react';
import { api } from './api/client.js';
import Sidebar from './components/Sidebar.jsx';
import MessageBubble from './components/MessageBubble.jsx';

const TASKS = [
  { id: 'GENERATE', label: 'Generate', icon: '✧', description: 'Create code from a requirement' },
  { id: 'DEBUG', label: 'Debug', icon: '⌕', description: 'Find likely bugs' },
  { id: 'CORRECT', label: 'Correct', icon: '↗', description: 'Suggest code corrections' },
  { id: 'EXPLAIN', label: 'Explain', icon: '≡', description: 'Understand code' },
  { id: 'TESTS', label: 'Tests', icon: '✓', description: 'Create test cases' },
  { id: 'COMPLEXITY', label: 'Complexity', icon: '⌁', description: 'Review time and space complexity' },
];
const LANGUAGES = ['Java', 'Python', 'JavaScript', 'C', 'C++', 'SQL'];

export default function App() {
  const [conversations, setConversations] = useState([]);
  const [activeId, setActiveId] = useState(null);
  const [messages, setMessages] = useState([]);
  const [taskType, setTaskType] = useState('GENERATE');
  const [language, setLanguage] = useState('Java');
  const [prompt, setPrompt] = useState('');
  const [code, setCode] = useState('');
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [health, setHealth] = useState(null);
  const [historyLoading, setHistoryLoading] = useState(true);
  const messagesEndRef = useRef(null);

  const activeTask = useMemo(() => TASKS.find((task) => task.id === taskType), [taskType]);
  const needsCode = taskType !== 'GENERATE';

  async function refreshConversations() {
    const rows = await api.listConversations();
    setConversations(rows);
  }

  useEffect(() => {
    let live = true;
    Promise.all([api.listConversations(), api.health()])
      .then(([rows, status]) => {
        if (!live) return;
        setConversations(rows);
        setHealth(status);
      })
      .catch((err) => { if (live) setError(err.message); })
      .finally(() => { if (live) setHistoryLoading(false); });
    return () => { live = false; };
  }, []);

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth', block: 'end' });
  }, [messages, busy]);

  function newConversation() {
    setActiveId(null);
    setMessages([]);
    setPrompt('');
    setCode('');
    setTaskType('GENERATE');
    setError('');
  }

  async function openConversation(id) {
    setError('');
    try {
      const rows = await api.getMessages(id);
      setMessages(rows);
      setActiveId(id);
    } catch (err) {
      setError(err.message);
    }
  }

  async function deleteConversation(id) {
    if (!window.confirm('Delete this conversation and its messages?')) return;
    try {
      await api.deleteConversation(id);
      await refreshConversations();
      if (activeId === id) newConversation();
    } catch (err) {
      setError(err.message);
    }
  }

  async function submit(event) {
    event.preventDefault();
    setError('');
    if (!prompt.trim() && !code.trim()) {
      setError(needsCode ? 'Paste code or enter a request before submitting.' : 'Describe the program you want to generate.');
      return;
    }
    if (needsCode && !code.trim()) {
      setError('Paste the code you want the assistant to work with.');
      return;
    }
    if (taskType === 'GENERATE' && !prompt.trim()) {
      setError('Enter a requirement for code generation.');
      return;
    }

    setBusy(true);
    try {
      const result = await api.chat({
        conversationId: activeId,
        taskType,
        language,
        prompt: prompt.trim(),
        code: code.trim(),
      });
      setActiveId(result.conversationId);
      setMessages((current) => [...current, result.userMessage, result.assistantMessage]);
      setPrompt('');
      setCode('');
      await refreshConversations();
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="app-shell">
      <Sidebar conversations={conversations} activeId={activeId} onNew={newConversation}
        onSelect={openConversation} onDelete={deleteConversation} loading={historyLoading} />
      <main className="main-panel">
        <header className="topbar">
          <div><div className="eyebrow">DEVELOPER WORKSPACE</div><h1>AI Code Assistant</h1></div>
          <div className="topbar-right">
            <span className={`mode-pill ${health?.aiMode === 'demo' ? 'demo' : 'live'}`}><span />{health?.aiMode === 'demo' ? 'Demo mode' : health?.aiMode || 'Connecting'}</span>
            <span className="api-status"><i className={health?.status === 'UP' ? 'online' : ''} />{health?.status === 'UP' ? 'API online' : 'API unavailable'}</span>
          </div>
        </header>

        <section className="workspace">
          <div className="task-toolbar">
            {TASKS.map((task) => (
              <button key={task.id} type="button" className={`task-tab ${taskType === task.id ? 'selected' : ''}`}
                onClick={() => setTaskType(task.id)} title={task.description}>
                <span>{task.icon}</span>{task.label}
              </button>
            ))}
          </div>

          <div className="chat-area">
            {messages.length === 0 ? (
              <div className="welcome-panel">
                <div className="welcome-spark">✦</div>
                <div className="eyebrow">YOUR SOFTWARE DEVELOPMENT PARTNER</div>
                <h2>Build, debug, and understand<br /><span>code with clarity.</span></h2>
                <p>Choose a task, describe what you need, and start a conversation with SmartSDLC.</p>
                <div className="suggestion-grid">
                  {[
                    ['Generate Java code', 'Write a Bubble Sort program in Java with comments.'],
                    ['Debug a program', 'Paste your code and ask me to find likely errors.'],
                    ['Explain a concept', 'Explain how a HashMap works with a practical example.'],
                  ].map(([title, value]) => (
                    <button type="button" key={title} className="suggestion-card" onClick={() => { setPrompt(value); setTaskType(title.startsWith('Debug') ? 'DEBUG' : title.startsWith('Explain') ? 'EXPLAIN' : 'GENERATE'); }}>
                      <strong>{title}</strong><span>{value}</span><b>↗</b>
                    </button>
                  ))}
                </div>
                {health?.aiMode === 'demo' && <div className="demo-note"><span>ⓘ</span> Demo mode is active. The built-in assistant uses sample responses and basic checks. Configure a real AI provider for full model-generated answers.</div>}
              </div>
            ) : (
              <div className="message-list">
                {messages.map((message) => <MessageBubble key={message.id || `${message.role}-${message.createdAt}`} message={message} />)}
                {busy && <div className="thinking"><span /><span /><span /> SmartSDLC is working…</div>}
                <div ref={messagesEndRef} />
              </div>
            )}
          </div>

          <div className="composer-wrap">
            {error && <div className="error-banner"><span>!</span>{error}<button type="button" onClick={() => setError('')}>×</button></div>}
            <form className="composer" onSubmit={submit}>
              <div className="composer-topline">
                <div><span className="composer-task-icon">{activeTask?.icon}</span><strong>{activeTask?.label}</strong><small>{activeTask?.description}</small></div>
                <label className="language-picker">Language<select value={language} onChange={(e) => setLanguage(e.target.value)}>{LANGUAGES.map((item) => <option key={item}>{item}</option>)}</select></label>
              </div>
              {needsCode && <textarea className="code-input" value={code} onChange={(e) => setCode(e.target.value)} placeholder={`Paste your ${language} code here…`} rows={5} spellCheck="false" />}
              <textarea className="prompt-input" value={prompt} onChange={(e) => setPrompt(e.target.value)}
                placeholder={taskType === 'GENERATE' ? 'Describe the program you want to build…' : 'Add context or specific instructions (optional)…'}
                rows={2} />
              <div className="composer-bottomline">
                <span className="privacy-hint">Your messages are saved in the local development database.</span>
                <button className="send-button" type="submit" disabled={busy}><span>{busy ? 'Working…' : 'Run assistant'}</span><b>↗</b></button>
              </div>
            </form>
            <div className="disclaimer">SmartSDLC can make mistakes. Review generated code before using it. Code is not executed by this application.</div>
          </div>
        </section>
      </main>
    </div>
  );
}

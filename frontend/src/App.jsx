import { useCallback, useEffect, useMemo, useState } from "react";

const API = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api/v1";
const sections = [
  ["overview", "Overview", "◫"],
  ["alerts", "Detection alerts", "◈"],
  ["events", "Event stream", "≋"],
  ["behavior", "Behaviour", "⌁"],
  ["attack", "Attack paths", "⌘"],
  ["risk", "Risk assessment", "◎"]
];

async function request(path, token, options = {}) {
  const response = await fetch(`${API}${path}`, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...options.headers
    }
  });
  if (!response.ok) {
    const body = await response.json().catch(() => ({}));
    throw new Error(body.message || `Request failed (${response.status})`);
  }
  return response.status === 204 ? null : response.json();
}

function Stat({ label, value, detail, tone = "" }) {
  return <article className="stat-card">
    <span className="stat-label">{label}</span>
    <strong className={tone}>{value}</strong>
    <small>{detail}</small>
  </article>;
}

function Severity({ value }) {
  const level = (value || "unknown").toLowerCase();
  return <span className={`severity ${level}`}>{value || "Unknown"}</span>;
}

function Empty({ title, detail }) {
  return <div className="empty-state"><span>◇</span><strong>{title}</strong><p>{detail}</p></div>;
}

function Login({ onLogin }) {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  async function submit(event) {
    event.preventDefault();
    setBusy(true);
    setError("");
    try {
      const result = await request("/auth/login", null, {
        method: "POST",
        body: JSON.stringify({ email, password })
      });
      onLogin(result);
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  return <main className="login-shell">
    <div className="login-art">
      <div className="brand-mark large">S<span>✳</span></div>
      <div className="login-copy">
        <p className="eyebrow">SECURITY OPERATIONS PLATFORM</p>
        <h1>See the signal.<br /><em>Understand the threat.</em></h1>
        <p>One place to investigate events, connect suspicious activity and understand risk across your monitored applications.</p>
      </div>
      <div className="orbit orbit-one" /><div className="orbit orbit-two" />
      <div className="login-foot">SENTINELX <span>•</span> DEFENSIVE INTELLIGENCE</div>
    </div>
    <form className="login-card" onSubmit={submit}>
      <div className="brand-mark">S<span>✳</span></div>
      <p className="eyebrow">WELCOME BACK</p>
      <h2>Sign in to SentinelX</h2>
      <p className="muted">Use your analyst account to continue.</p>
      <label>Email address<input type="email" autoComplete="username" value={email} onChange={e => setEmail(e.target.value)} required placeholder="analyst@company.com" /></label>
      <label>Password<input type="password" autoComplete="current-password" value={password} onChange={e => setPassword(e.target.value)} required placeholder="Enter your password" /></label>
      {error && <div className="error-box">{error}</div>}
      <button className="primary-button" disabled={busy}>{busy ? "Signing in…" : "Sign in"} <span>→</span></button>
      <small className="login-note">Access is restricted to registered SentinelX users.</small>
    </form>
  </main>;
}

function App() {
  const [auth, setAuth] = useState(() => {
    const saved = sessionStorage.getItem("sentinelx-auth");
    return saved ? JSON.parse(saved) : null;
  });
  const [active, setActive] = useState("overview");
  const [data, setData] = useState({ alerts: [], events: [], behavior: [] });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [applicationId, setApplicationId] = useState("1");
  const [actorId, setActorId] = useState("");
  const [targetEndpoint, setTargetEndpoint] = useState("");
  const [attack, setAttack] = useState(null);
  const [risk, setRisk] = useState(null);

  const token = auth?.accessToken;
  const load = useCallback(async () => {
    if (!token) return;
    setLoading(true);
    setError("");
    try {
      if (active === "overview") {
        const [alerts, events, behavior] = await Promise.all([
          request("/alerts?page=0&size=8", token),
          request("/events?page=0&size=8", token),
          request("/behavior/anomalies?page=0&size=8", token)
        ]);
        setData({ alerts: alerts.content || [], events: events.content || [], behavior: behavior.content || [] });
      } else if (active === "alerts") {
        const result = await request("/alerts?page=0&size=50", token);
        setData(previous => ({ ...previous, alerts: result.content || [] }));
      } else if (active === "events") {
        const result = await request("/events?page=0&size=50", token);
        setData(previous => ({ ...previous, events: result.content || [] }));
      } else if (active === "behavior") {
        const result = await request("/behavior/anomalies?page=0&size=50", token);
        setData(previous => ({ ...previous, behavior: result.content || [] }));
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }, [active, token]);

  useEffect(() => { load(); }, [load]);

  function login(result) {
    sessionStorage.setItem("sentinelx-auth", JSON.stringify(result));
    setAuth(result);
  }

  function logout() {
    sessionStorage.removeItem("sentinelx-auth");
    setAuth(null);
    setData({ alerts: [], events: [], behavior: [] });
  }

  async function findAttackPath(event) {
    event.preventDefault();
    setLoading(true); setError(""); setAttack(null);
    try {
      const query = new URLSearchParams({ applicationId, actorId });
      if (targetEndpoint.trim()) query.set("targetEndpoint", targetEndpoint.trim());
      setAttack(await request(`/attack-paths?${query}`, token));
    } catch (err) { setError(err.message); }
    finally { setLoading(false); }
  }

  async function assessRisk(event) {
    event.preventDefault();
    setLoading(true); setError(""); setRisk(null);
    try {
      const query = new URLSearchParams({ applicationId });
      setRisk(await request(`/risk/actors/${encodeURIComponent(actorId)}?${query}`, token));
    } catch (err) { setError(err.message); }
    finally { setLoading(false); }
  }

  const counts = useMemo(() => ({
    alerts: data.alerts.filter(item => item.status === "OPEN").length,
    critical: data.alerts.filter(item => item.severity === "CRITICAL").length,
    events: data.events.length,
    anomalies: data.behavior.length
  }), [data]);

  if (!auth) return <Login onLogin={login} />;

  return <div className="app-shell">
    <aside className="sidebar">
      <div className="brand-row"><div className="brand-mark">S<span>✳</span></div><div><strong>sentinel<span>x</span></strong><small>SECURITY OPERATIONS</small></div></div>
      <div className="workspace-label">WORKSPACE</div>
      <nav>{sections.map(([id, label, icon]) => <button key={id} className={active === id ? "nav-item active" : "nav-item"} onClick={() => { setActive(id); setError(""); }}><span className="nav-icon">{icon}</span>{label}{id === "alerts" && counts.alerts > 0 && <b>{counts.alerts}</b>}</button>)}</nav>
      <div className="sidebar-bottom">
        <div className="connection"><i /> API connection ready</div>
        <div className="user-row"><div className="avatar">{(auth.fullName || auth.email || "S").slice(0,1).toUpperCase()}</div><div className="user-meta"><strong>{auth.fullName || auth.email}</strong><small>{(auth.roles || []).join(" · ")}</small></div><button className="logout" onClick={logout} title="Sign out">↗</button></div>
      </div>
    </aside>
    <main className="main-area">
      <header className="topbar">
        <div><span className="crumb">Workspace</span><span className="slash">/</span><strong>{sections.find(item => item[0] === active)?.[1]}</strong></div>
        <div className="top-actions"><span className="live-pill"><i /> LIVE MONITORING</span><button className="refresh-button" onClick={load}>↻ <span>Refresh</span></button></div>
      </header>
      <section className="page-content">
        <div className="page-heading">
          <div><p className="eyebrow">SENTINELX / {active.toUpperCase()}</p><h1>{active === "overview" ? "Security overview" : sections.find(item => item[0] === active)?.[1]}</h1><p className="muted">{pageDescription(active)}</p></div>
          <div className="date-chip">◷ <span>{new Date().toLocaleDateString(undefined, { day: "2-digit", month: "short", year: "numeric" })}</span></div>
        </div>
        {error && <div className="error-banner"><span>!</span>{error}<button onClick={() => setError("")}>×</button></div>}
        {loading && <div className="loading-line"><span /></div>}
        {active === "overview" && <Overview data={data} counts={counts} />}
        {active === "alerts" && <Alerts items={data.alerts} />}
        {active === "events" && <Events items={data.events} />}
        {active === "behavior" && <Behavior items={data.behavior} />}
        {(active === "attack" || active === "risk") && <div className="analysis-layout">
          <form className="query-card" onSubmit={active === "attack" ? findAttackPath : assessRisk}>
            <div className="card-heading"><div><p className="eyebrow">INVESTIGATION INPUT</p><h3>{active === "attack" ? "Trace actor activity" : "Assess actor risk"}</h3></div><span className="card-icon">{active === "attack" ? "⌘" : "◎"}</span></div>
            <label>Monitored application ID<input value={applicationId} onChange={e => setApplicationId(e.target.value)} required inputMode="numeric" /></label>
            <label>Actor ID<input value={actorId} onChange={e => setActorId(e.target.value)} required placeholder="e.g. user-104" /></label>
            {active === "attack" && <label>Target endpoint <span className="optional">OPTIONAL</span><input value={targetEndpoint} onChange={e => setTargetEndpoint(e.target.value)} placeholder="GET /admin/reports" /></label>}
            <button className="primary-button" disabled={loading || !actorId.trim()}>{active === "attack" ? "Build attack path" : "Calculate risk"} <span>→</span></button>
          </form>
          {active === "attack" ? <AttackResult result={attack} /> : <RiskResult result={risk} />}
        </div>}
      </section>
    </main>
  </div>;
}

function pageDescription(active) {
  return ({
    overview: "A live picture of detections, incoming telemetry and unusual actor behaviour.",
    alerts: "Review deterministic detections raised by the Java threat engine.",
    events: "Inspect normalized security telemetry received from monitored applications.",
    behavior: "Find request-volume deviations against each actor's learned baseline.",
    attack: "Follow event-backed relationships between actors, sessions and endpoints.",
    risk: "Understand the signals contributing to an actor's current risk score."
  })[active];
}

function Overview({ data, counts }) {
  return <>
    <div className="stat-grid">
      <Stat label="Open alerts" value={counts.alerts} detail="Across the loaded alert page" tone="amber" />
      <Stat label="Critical signals" value={counts.critical} detail="Critical severity alerts" tone="red" />
      <Stat label="Recent events" value={counts.events} detail="Latest event records" />
      <Stat label="Behaviour anomalies" value={counts.anomalies} detail="Latest scored deviations" tone="blue" />
    </div>
    <div className="overview-grid">
      <section className="panel"><div className="panel-title"><div><p className="eyebrow">LATEST DETECTIONS</p><h3>Recent alerts</h3></div><span className="panel-count">{data.alerts.length} loaded</span></div>
        {data.alerts.length ? <div className="table-wrap"><table><thead><tr><th>DETECTION</th><th>SEVERITY</th><th>STATUS</th><th>OBSERVED</th></tr></thead><tbody>{data.alerts.slice(0,6).map(item => <tr key={item.id}><td><strong>{item.ruleName || item.ruleCode}</strong><small>{item.subject}</small></td><td><Severity value={item.severity} /></td><td>{item.status}</td><td>{item.observedCount}</td></tr>)}</tbody></table></div> : <Empty title="No alerts in this view" detail="Detections will appear here when configured rules match incoming events." />}</section>
      <section className="panel"><div className="panel-title"><div><p className="eyebrow">BEHAVIOUR SIGNALS</p><h3>Actor anomalies</h3></div><span className="panel-count">{data.behavior.length} loaded</span></div>
        {data.behavior.length ? <div className="compact-list">{data.behavior.slice(0,5).map(item => <div className="compact-item" key={item.id}><div className="compact-symbol">⌁</div><div><strong>{item.actorId}</strong><small>{item.observedRequests} requests · z-score {Number(item.zScore).toFixed(2)}</small></div><Severity value={item.severity} /></div>)}</div> : <Empty title="No anomalies yet" detail="Actor baselines need enough completed samples before scoring." />}</section>
    </div>
    <section className="panel"><div className="panel-title"><div><p className="eyebrow">INGESTION</p><h3>Latest security events</h3></div><span className="panel-count">{data.events.length} loaded</span></div><Events items={data.events.slice(0,6)} compact /></section>
  </>;
}

function Alerts({ items }) {
  if (!items.length) return <Empty title="No alerts found" detail="When a detection rule is triggered, its alert will appear here." />;
  return <section className="panel"><div className="table-wrap"><table><thead><tr><th>RULE</th><th>SUBJECT</th><th>SEVERITY</th><th>STATUS</th><th>COUNT</th><th>DETECTED</th></tr></thead><tbody>{items.map(item => <tr key={item.id}><td><strong>{item.ruleName || item.ruleCode}</strong><small>Event #{item.triggerEventId}</small></td><td>{item.subject}</td><td><Severity value={item.severity} /></td><td>{item.status}</td><td>{item.observedCount}</td><td>{formatDate(item.detectedAt)}</td></tr>)}</tbody></table></div></section>;
}

function Events({ items, compact = false }) {
  if (!items.length) return <Empty title="Waiting for telemetry" detail="Register a monitored application and send events using its ingestion key." />;
  return <section className="panel"><div className="table-wrap"><table><thead><tr><th>EVENT</th><th>ACTOR</th><th>SOURCE IP</th><th>ENDPOINT</th><th>STATUS</th><th>OCCURRED</th></tr></thead><tbody>{items.map(item => <tr key={item.id}><td><strong>{item.eventType}</strong><small>#{item.id} · app {item.applicationId}</small></td><td>{item.actorId || "—"}</td><td>{item.sourceIp || "—"}</td><td className="endpoint">{item.httpMethod ? item.httpMethod + " " : ""}{item.endpoint || "—"}</td><td>{item.statusCode ?? "—"}</td><td>{formatDate(item.occurredAt)}</td></tr>)}</tbody></table></div>{compact && <div className="panel-foot">Showing the latest {items.length} records</div>}</section>;
}

function Behavior({ items }) {
  if (!items.length) return <Empty title="No behaviour anomalies" detail="The engine needs at least 20 completed one-minute samples per actor before scoring." />;
  return <div className="behavior-grid">{items.map(item => <article className="behavior-card" key={item.id}><div className="behavior-top"><span className="card-icon">⌁</span><Severity value={item.severity} /></div><h3>{item.actorId}</h3><p>{item.explanation}</p><div className="behavior-metrics"><div><strong>{item.observedRequests}</strong><small>Observed / min</small></div><div><strong>{Number(item.baselineAverage).toFixed(1)}</strong><small>Baseline average</small></div><div><strong>{Number(item.zScore).toFixed(2)}</strong><small>Z-score</small></div></div><small className="muted">App {item.applicationId} · {formatDate(item.detectedAt)}</small></article>)}</div>;
}

function AttackResult({ result }) {
  if (!result) return <div className="result-placeholder"><div className="placeholder-icon">⌘</div><h3>Attack path will appear here</h3><p>Choose an application and actor to inspect the relationships found in recorded events.</p></div>;
  return <section className="panel result-panel"><div className="panel-title"><div><p className="eyebrow">OBSERVED GRAPH</p><h3>Actor: {result.actorId}</h3></div><span className="panel-count">{result.nodes.length} nodes · {result.edges.length} edges</span></div><p className="result-explanation">{result.explanation}</p>{result.shortestPath?.length ? <div className="path-list">{result.shortestPath.map((node, index) => <div className="path-step" key={node}><span>{index + 1}</span><div><strong>{node.split(":")[0].replaceAll("_"," ")}</strong><small>{node.substring(node.indexOf(":") + 1)}</small></div>{index < result.shortestPath.length - 1 && <i>↓</i>}</div>)}</div> : <Empty title="No observed path" detail="The requested endpoint was not found in this actor's selected event history." />}</section>;
}

function RiskResult({ result }) {
  if (!result) return <div className="result-placeholder"><div className="placeholder-icon">◎</div><h3>Risk assessment will appear here</h3><p>The score combines behaviour, alert severity, failed logins and recent request volume.</p></div>;
  return <section className="panel result-panel"><div className="risk-score"><div><p className="eyebrow">ACTOR RISK SCORE</p><strong>{result.score}<small>/100</small></strong><Severity value={result.level} /></div><div className="risk-ring" style={{ "--score": `${result.score * 3.6}deg` }}><span>{result.score}</span></div></div><p className="result-explanation">{result.explanation}</p><div className="factor-list">{result.factors.map(factor => <div className="factor" key={factor.name}><div><strong>{factor.name}</strong><small>{factor.evidence}</small></div><div className="factor-value"><b>{factor.value}</b><small>{Math.round(factor.weight * 100)}% weight</small></div><div className="factor-track"><i style={{ width: `${factor.value}%` }} /></div></div>)}</div></section>;
}

function formatDate(value) {
  if (!value) return "—";
  return new Date(value).toLocaleString(undefined, { month: "short", day: "2-digit", hour: "2-digit", minute: "2-digit" });
}

export default App;

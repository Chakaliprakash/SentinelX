import { useCallback, useEffect, useMemo, useState } from "react";

const API = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api/v1";
const sections = [
  ["overview", "Overview", "◫"],
  ["applications", "Applications", "▤"],
  ["users", "User management", "♙"],
  ["alerts", "Detection alerts", "◈"],
  ["rules", "Detection rules", "⚙"],
  ["events", "Event stream", "≋"],
  ["behavior", "Behaviour", "⌁"],
  ["attack", "Attack paths", "⌘"],
  ["risk", "Risk assessment", "◎"],
  ["incidents", "Incidents", "▣"],
  ["responses", "Response queue", "⚑"],
  ["audit", "Audit trail", "≡"]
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
  const [data, setData] = useState({ alerts: [], events: [], behavior: [], incidents: [], responses: [], audit: [], applications: [], rules: [], users: [] });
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
        const [alerts, events, behavior, incidents] = await Promise.all([
          request("/alerts?page=0&size=8", token),
          request("/events?page=0&size=8", token),
          request("/behavior/anomalies?page=0&size=8", token),
          request("/incidents?page=0&size=8", token)
        ]);
        setData(previous => ({
          ...previous,
          alerts: alerts.content || [],
          events: events.content || [],
          behavior: behavior.content || [],
          incidents: incidents.content || []
        }));
      } else if (active === "alerts") {
        const result = await request("/alerts?page=0&size=50", token);
        setData(previous => ({ ...previous, alerts: result.content || [] }));
      } else if (active === "events") {
        const result = await request("/events?page=0&size=50", token);
        setData(previous => ({ ...previous, events: result.content || [] }));
      } else if (active === "behavior") {
        const result = await request("/behavior/anomalies?page=0&size=50", token);
        setData(previous => ({ ...previous, behavior: result.content || [] }));
      } else if (active === "rules") {
        const result = await request("/detection-rules", token);
        setData(previous => ({ ...previous, rules: result || [] }));
      } else if (active === "users") {
        const result = await request("/users?page=0&size=100", token);
        setData(previous => ({ ...previous, users: result.content || [] }));
      } else if (active === "applications") {
        const result = await request("/applications", token);
        setData(previous => ({ ...previous, applications: result || [] }));
      } else if (active === "incidents") {
        const result = await request("/incidents?page=0&size=50", token);
        setData(previous => ({ ...previous, incidents: result.content || [] }));
      } else if (active === "responses") {
        const result = await request("/response-requests?page=0&size=50", token);
        setData(previous => ({ ...previous, responses: result.content || [] }));
      } else if (active === "audit") {
        const result = await request("/audit-logs?page=0&size=50", token);
        setData(previous => ({ ...previous, audit: result.content || [] }));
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
    setData({ alerts: [], events: [], behavior: [], incidents: [], responses: [], audit: [], applications: [], rules: [], users: [] });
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

  async function createRule(payload) {
    await request("/detection-rules", token, {
      method: "POST", body: JSON.stringify(payload)
    });
    const result = await request("/detection-rules", token);
    setData(previous => ({ ...previous, rules: result || [] }));
  }

  async function toggleRule(rule) {
    try {
      await request(`/detection-rules/${rule.id}`, token, {
        method: "PUT",
        body: JSON.stringify({
          ruleCode: rule.ruleCode,
          name: rule.name,
          eventType: rule.eventType,
          correlationEventType: rule.correlationEventType || "",
          matchField: rule.matchField,
          thresholdCount: rule.thresholdCount,
          windowSeconds: rule.windowSeconds,
          severity: rule.severity,
          enabled: !rule.enabled
        })
      });
      const result = await request("/detection-rules", token);
      setData(previous => ({ ...previous, rules: result || [] }));
    } catch (err) { setError(err.message); }
  }

  async function changeUserRole(id, role) {
    try {
      await request(`/users/${id}/role`, token, {
        method: "PATCH", body: JSON.stringify({ role })
      });
      const result = await request("/users?page=0&size=100", token);
      setData(previous => ({ ...previous, users: result.content || [] }));
    } catch (err) { setError(err.message); }
  }

  async function createApplication(name) {
    const created = await request("/applications", token, {
      method: "POST", body: JSON.stringify({ name })
    });
    const result = await request("/applications", token);
    setData(previous => ({ ...previous, applications: result || [] }));
    return created;
  }

  async function disableApplication(id) {
    await request(`/applications/${id}/disable`, token, { method: "PATCH" });
    const result = await request("/applications", token);
    setData(previous => ({ ...previous, applications: result || [] }));
  }

  async function updateIncidentStatus(id, status) {
    try {
      await request(`/incidents/${id}/status`, token, {
        method: "PATCH", body: JSON.stringify({ status })
      });
      await load();
    } catch (err) { setError(err.message); }
  }

  async function requestResponse(incidentId, payload) {
    try {
      await request(`/incidents/${incidentId}/response-requests`, token, {
        method: "POST", body: JSON.stringify(payload)
      });
      setActive("responses");
      const result = await request("/response-requests?page=0&size=50", token);
      setData(previous => ({ ...previous, responses: result.content || [] }));
    } catch (err) { setError(err.message); }
  }

  async function reviewResponse(id, decision) {
    try {
      await request(`/response-requests/${id}/review`, token, {
        method: "PATCH",
        body: JSON.stringify({
          decision,
          note: decision === "APPROVED" ? "Approved after analyst review." : "Rejected after review."
        })
      });
      await load();
    } catch (err) { setError(err.message); }
  }

  const isAdmin = (auth.roles || []).some(role => role === "ADMIN" || role === "ROLE_ADMIN");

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
      <nav>{sections.filter(([id]) => {
        const roles = auth.roles || [];
        const admin = roles.includes("ADMIN") || roles.includes("ROLE_ADMIN");
        const analyst = roles.includes("ANALYST") || roles.includes("ROLE_ANALYST");
        if (id === "users") return admin;
        if (id === "applications" || id === "responses" || id === "rules") return admin || analyst;
        if (id === "audit") return admin;
        return true;
      }).map(([id, label, icon]) => <button key={id} className={active === id ? "nav-item active" : "nav-item"} onClick={() => { setActive(id); setError(""); }}><span className="nav-icon">{icon}</span>{label}{id === "alerts" && counts.alerts > 0 && <b>{counts.alerts}</b>}</button>)}</nav>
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
        {active === "users" && <Users items={data.users} onChangeRole={changeUserRole} />}
        {active === "applications" && <Applications items={data.applications} isAdmin={isAdmin} onCreate={createApplication} onDisable={disableApplication} />}
        {active === "rules" && <DetectionRules items={data.rules} isAdmin={isAdmin} onCreate={createRule} onToggle={toggleRule} />}
        {active === "alerts" && <Alerts items={data.alerts} />}
        {active === "events" && <Events items={data.events} />}
        {active === "behavior" && <Behavior items={data.behavior} />}
        {active === "incidents" && <Incidents items={data.incidents} onStatus={updateIncidentStatus} onRequest={requestResponse} />}
        {active === "responses" && <ResponseQueue items={data.responses} isAdmin={isAdmin} onReview={reviewResponse} />}
        {active === "audit" && <AuditLogs items={data.audit} />}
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
    applications: "Register and manage the applications sending security telemetry.",
    rules: "Tune the deterministic Java rules that identify suspicious event patterns.",
    alerts: "Review deterministic detections raised by the Java threat engine.",
    events: "Inspect normalized security telemetry received from monitored applications.",
    behavior: "Find request-volume deviations against each actor's learned baseline.",
    attack: "Follow event-backed relationships between actors, sessions and endpoints.",
    risk: "Understand the signals contributing to an actor's current risk score.",
    incidents: "Group related detections and track investigation progress.",
    responses: "Review proposed defensive actions before any external execution.",
    audit: "Review administrative decisions and response approval history."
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

function Users({ items, onChangeRole }) {
  if (!items.length) return <Empty title="No dashboard users yet" detail="Registered accounts will appear here. New registrations start with the VIEWER role." />;
  return <section className="panel">
    <div className="panel-title"><div><p className="eyebrow">ACCESS CONTROL</p><h3>Dashboard accounts</h3></div><span className="panel-count">{items.length} users loaded</span></div>
    <div className="table-wrap"><table><thead><tr><th>USER</th><th>EMAIL</th><th>STATUS</th><th>ROLE</th><th>UPDATE</th></tr></thead>
      <tbody>{items.map(user => <UserRoleRow key={user.id} user={user} onSave={onChangeRole} />)}</tbody>
    </table></div>
    <p className="muted user-admin-note">New accounts receive VIEWER access. Promote trusted team members to ANALYST. Keep ADMIN access limited.</p>
  </section>;
}

function UserRoleRow({ user, onSave }) {
  const [role, setRole] = useState(user.roles?.[0] || "VIEWER");
  const [busy, setBusy] = useState(false);
  const changed = role !== (user.roles?.[0] || "VIEWER");
  async function save() {
    setBusy(true);
    try { await onSave(user.id, role); }
    finally { setBusy(false); }
  }
  return <tr>
    <td><strong>{user.fullName}</strong></td>
    <td>{user.email}</td>
    <td><span className={user.status === "ACTIVE" ? "app-status active" : "app-status"}>{user.status}</span></td>
    <td><select className="user-role-select" value={role} onChange={event => setRole(event.target.value)}>
      <option value="VIEWER">VIEWER</option><option value="ANALYST">ANALYST</option><option value="ADMIN">ADMIN</option>
    </select></td>
    <td><button className="secondary-button" disabled={!changed || busy} onClick={save}>{busy ? "Saving…" : "Save role"}</button></td>
  </tr>;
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




function DetectionRules({ items, isAdmin, onCreate, onToggle }) {
  const initial = {
    ruleCode: "", name: "", eventType: "API_REQUEST", correlationEventType: "",
    matchField: "ACTOR_ID", thresholdCount: 10, windowSeconds: 60,
    severity: "HIGH", enabled: true
  };
  const [form, setForm] = useState(initial);
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState("");

  function update(field, value) {
    setForm(previous => ({ ...previous, [field]: value }));
  }

  async function submit(event) {
    event.preventDefault();
    setBusy(true); setMessage("");
    try {
      await onCreate({ ...form, thresholdCount: Number(form.thresholdCount), windowSeconds: Number(form.windowSeconds) });
      setForm(initial);
      setMessage("Detection rule saved.");
    } catch (error) { setMessage(error.message); }
    finally { setBusy(false); }
  }

  return <div className="rules-layout">
    {isAdmin && <form className="query-card rule-create" onSubmit={submit}>
      <p className="eyebrow">RULE CONFIGURATION</p><h3>Add a detection rule</h3>
      <label>Rule code<input value={form.ruleCode} onChange={e => update("ruleCode", e.target.value.toUpperCase().replace(/[^A-Z0-9_]/g, "_"))} required maxLength={80} placeholder="API_BURST_BY_ACTOR" /></label>
      <label>Display name<input value={form.name} onChange={e => update("name", e.target.value)} required maxLength={160} placeholder="High API request volume" /></label>
      <div className="rule-form-grid">
        <label>Event type<input value={form.eventType} onChange={e => update("eventType", e.target.value.toUpperCase())} required maxLength={60} /></label>
        <label>Match by<select value={form.matchField} onChange={e => update("matchField", e.target.value)}><option value="ACTOR_ID">Actor ID</option><option value="SOURCE_IP">Source IP</option></select></label>
        <label>Threshold<input type="number" min="1" max="100000" value={form.thresholdCount} onChange={e => update("thresholdCount", e.target.value)} required /></label>
        <label>Window (seconds)<input type="number" min="1" max="86400" value={form.windowSeconds} onChange={e => update("windowSeconds", e.target.value)} required /></label>
        <label>Severity<select value={form.severity} onChange={e => update("severity", e.target.value)}><option>LOW</option><option>MEDIUM</option><option>HIGH</option><option>CRITICAL</option></select></label>
        <label>Correlation event<input value={form.correlationEventType} onChange={e => update("correlationEventType", e.target.value.toUpperCase())} placeholder="Optional" maxLength={60} /></label>
      </div>
      <button className="primary-button" disabled={busy}>{busy ? "Saving…" : "Save detection rule"} <span>→</span></button>
      {message && <p className="muted">{message}</p>}
    </form>}
    <section className="panel rule-list"><div className="panel-title"><div><p className="eyebrow">ACTIVE DETECTION LOGIC</p><h3>Configured rules</h3></div><span className="panel-count">{items.length} rules</span></div>
      {items.length ? items.map(rule => <div className="rule-row" key={rule.id}><div className="rule-status-dot" data-enabled={rule.enabled} /><div className="rule-info"><strong>{rule.name}</strong><small>{rule.ruleCode} · {rule.eventType} · {rule.matchField}</small><small>{rule.thresholdCount} events / {rule.windowSeconds}s · {rule.severity}</small></div><span className={rule.enabled ? "app-status active" : "app-status"}>{rule.enabled ? "ENABLED" : "DISABLED"}</span>{isAdmin && <button className="disable-app" onClick={() => onToggle(rule)}>{rule.enabled ? "Disable" : "Enable"}</button>}</div>) : <Empty title="No detection rules" detail="Add a rule to begin evaluating matching event patterns." />}
    </section>
  </div>;
}

function Applications({ items, isAdmin, onCreate, onDisable }) {
  const [name, setName] = useState("");
  const [createdKey, setCreatedKey] = useState("");
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState("");

  async function submit(event) {
    event.preventDefault();
    setBusy(true);
    setMessage("");
    setCreatedKey("");
    try {
      const result = await onCreate(name.trim());
      setCreatedKey(result.ingestionKey);
      setName("");
      setMessage("Application registered. Copy its ingestion key now; it will not be shown again.");
    } catch (error) {
      setMessage(error.message);
    } finally { setBusy(false); }
  }

  return <div className="application-layout">
    {isAdmin && <form className="query-card application-create" onSubmit={submit}>
      <p className="eyebrow">NEW MONITORED APPLICATION</p><h3>Connect an application</h3>
      <label>Application name<input value={name} onChange={e => setName(e.target.value)} required maxLength={120} placeholder="e.g. Customer Portal API" /></label>
      <button className="primary-button" disabled={busy || !name.trim()}>{busy ? "Registering…" : "Register application"} <span>→</span></button>
      {message && <p className="muted">{message}</p>}
      {createdKey && <div className="key-reveal"><small>ONE-TIME INGESTION KEY</small><code>{createdKey}</code><button type="button" onClick={() => navigator.clipboard?.writeText(createdKey)}>Copy key</button></div>}
    </form>}
    <section className="panel application-list"><div className="panel-title"><div><p className="eyebrow">MONITORED ENVIRONMENTS</p><h3>Registered applications</h3></div><span className="panel-count">{items.length} total</span></div>
      {items.length ? items.map(item => <div className="application-row" key={item.id}><div className="app-avatar">⌘</div><div className="application-info"><strong>{item.name}</strong><small>Application #{item.id} · Added {formatDate(item.createdAt)}</small></div><span className={item.status === "ACTIVE" ? "app-status active" : "app-status"}>{item.status}</span>{isAdmin && item.status === "ACTIVE" && <button className="disable-app" onClick={() => onDisable(item.id)}>Disable</button>}</div>) : <Empty title="No monitored applications" detail="Register your first application to start sending security events." />}
    </section>
  </div>;
}

function Incidents({ items, onStatus, onRequest }) {
  const [selected, setSelected] = useState(null);
  const [actionType, setActionType] = useState("REVOKE_SESSION");
  const [targetReference, setTargetReference] = useState("");
  const [justification, setJustification] = useState("");

  if (!items.length) return <Empty title="No incidents yet" detail="Incidents are created when detection rules produce matching evidence." />;

  async function submit(event) {
    event.preventDefault();
    await onRequest(selected, { actionType, targetReference, justification });
    setSelected(null);
    setTargetReference("");
    setJustification("");
  }

  return <div className="incident-list">{items.map(item => <article className="incident-card" key={item.id}>
    <div className="incident-head"><div><p className="eyebrow">INCIDENT #{item.id} · APP {item.applicationId}</p><h3>{item.title}</h3><small>{item.subjectKey} · {item.detectionCount} linked detections</small></div><Severity value={item.severity} /></div>
    <div className="incident-meta"><span>Status: <b>{item.status}</b></span><span>Last activity: {formatDate(item.lastSeen)}</span></div>
    <div className="incident-actions">
      <button onClick={() => onStatus(item.id, "INVESTIGATING")}>Mark investigating</button>
      <button onClick={() => onStatus(item.id, "RESOLVED")}>Resolve</button>
      <button className="request-action" onClick={() => setSelected(selected === item.id ? null : item.id)}>Request response</button>
    </div>
    {selected === item.id && <form className="response-form" onSubmit={submit}>
      <label>Proposed action<select value={actionType} onChange={e => setActionType(e.target.value)}><option value="REVOKE_SESSION">Revoke session</option><option value="DISABLE_ACCOUNT_TEMPORARILY">Temporarily disable account</option><option value="BLOCK_SOURCE_IP">Block source IP</option></select></label>
      <label>Target reference<input value={targetReference} onChange={e => setTargetReference(e.target.value)} required maxLength={160} placeholder="Opaque session, account or IP reference" /></label>
      <label>Reason for request<textarea value={justification} onChange={e => setJustification(e.target.value)} required minLength={20} maxLength={500} placeholder="Explain the evidence supporting this action…" /></label>
      <button className="primary-button" disabled={justification.trim().length < 20}>Submit for approval →</button>
    </form>}
  </article>)}</div>;
}

function ResponseQueue({ items, isAdmin, onReview }) {
  if (!items.length) return <Empty title="No response requests" detail="Proposed defensive actions from incident investigations will appear here." />;
  return <section className="panel"><div className="table-wrap"><table><thead><tr><th>PROPOSAL</th><th>TARGET</th><th>REQUESTED BY</th><th>STATUS</th><th>REVIEW</th></tr></thead><tbody>{items.map(item => <tr key={item.id}><td><strong>{item.actionType.replaceAll("_", " ")}</strong><small>Incident #{item.incidentId}</small></td><td>{item.targetReference}</td><td>{item.requestedBy}</td><td>{item.status}</td><td>{isAdmin && item.status === "PENDING" ? <div className="review-actions"><button onClick={() => onReview(item.id, "APPROVED")}>Approve</button><button onClick={() => onReview(item.id, "REJECTED")}>Reject</button></div> : item.reviewedBy || "—"}</td></tr>)}</tbody></table></div><p className="muted">Approval records a decision only. It does not execute a session, account or network change.</p></section>;
}

function AuditLogs({ items }) {
  if (!items.length) return <Empty title="No audit activity" detail="Incident and response review decisions will be recorded here." />;
  return <section className="panel"><div className="table-wrap"><table><thead><tr><th>TIME</th><th>ACTOR</th><th>ACTION</th><th>ENTITY</th><th>DETAILS</th></tr></thead><tbody>{items.map(item => <tr key={item.id}><td>{formatDate(item.createdAt)}</td><td>{item.actorEmail}</td><td><strong>{item.action}</strong></td><td>{item.entityType} #{item.entityId}</td><td>{item.details || "—"}</td></tr>)}</tbody></table></div></section>;
}

function formatDate(value) {
  if (!value) return "—";
  return new Date(value).toLocaleString(undefined, { month: "short", day: "2-digit", hour: "2-digit", minute: "2-digit" });
}

export default App;

import React, { useState } from "react";

export default function StatusField({ initial, options, onSave, label }) {
  const [current, setCurrent] = useState(initial);
  const [next, setNext] = useState("");
  const [busy, setBusy] = useState(false);
  const [notice, setNotice] = useState("");
  const [error, setError] = useState("");
  async function submit(event) {
    event.preventDefault();
    if (!next || busy) return;
    setBusy(true);
    setError("");
    setNotice("");
    try {
      const updated = await onSave(next);
      setCurrent(options[updated.status]);
      setNext("");
      setNotice("Situação atualizada.");
    } catch (failure) {
      setError(failure.message);
    } finally {
      setBusy(false);
    }
  }
  return <>
    <strong>{current}</strong>
    <form className="status-form" onSubmit={submit}>
      <select aria-label={label} value={next} disabled={busy} onChange={(e) => { setNext(e.target.value); setNotice(""); }}>
        <option value="">Alterar situação</option>
        {Object.entries(options).filter(([, text]) => text !== current).map(([value, text]) =>
          <option key={value} value={value}>{text}</option>)}
      </select>
      <button type="submit" disabled={!next || busy}>{busy ? "Salvando…" : "Atualizar situação"}</button>
    </form>
    {notice && <span role="status">{notice}</span>}
    {error && <span role="alert">{error}</span>}
  </>;
}

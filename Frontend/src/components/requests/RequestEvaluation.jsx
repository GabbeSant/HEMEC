import React, { useEffect, useState } from "react";
import { evaluationService } from "../../services/evaluationService";
import { workOrderService } from "../../services/workOrderService";

export default function RequestEvaluation({ requestId }) {
  const [rows, setRows] = useState(null);
  const [revision, setRevision] = useState(0);
  const [urgency, setUrgency] = useState("");
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    evaluationService.forRequest(requestId)
      .then((items) => { if (active) setRows(items); })
      .catch((failure) => { if (active) setError(failure.message); });
    return () => { active = false; };
  }, [requestId, revision]);

  function refresh() {
    setRows(null);
    setError("");
    setRevision((current) => current + 1);
  }

  async function save(evaluationId) {
    if (busy) return;
    setBusy(true);
    setMessage("");
    setError("");
    try {
      if (evaluationId == null) {
        await evaluationService.create(requestId, urgency === "urgente");
        setUrgency("");
        setMessage("Avaliação registrada.");
      } else {
        const order = await workOrderService.create(requestId, evaluationId);
        setMessage(`OS-${order.id} criada.`);
      }
      refresh();
    } catch (failure) {
      // Consulte o que foi persistido antes de repetir uma gravação.
      setRows(null);
      setError(failure.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <section className="request-detail-section" aria-labelledby="evaluation-title">
      <h2 id="evaluation-title">Avaliações e ordens de serviço</h2>
      {message && <p className="request-success" role="status">{message}</p>}
      {error ? <div><p role="alert">{error}</p><button onClick={refresh}>Consultar novamente</button></div>
        : rows === null ? <p role="status">Consultando avaliações…</p> : (
          <>
            {rows.length ? <ul>{rows.map((item) => (
              <li key={item.id}>
                Avaliação {item.id} · {item.nivelUrgencia ? "Urgente" : "Sem urgência"}{" "}
                {item.orderId ? <a href={`#/os/${item.orderId}`}>Consultar OS-{item.orderId}</a>
                  : <button type="button" disabled={busy} onClick={() => save(item.id)}>Criar OS</button>}
              </li>
            ))}</ul> : <p>Nenhuma avaliação registrada.</p>}
            <form className="request-form" onSubmit={(event) => { event.preventDefault(); save(null); }}>
              <label htmlFor="evaluation-urgency">Urgência do chamado</label>
              <select id="evaluation-urgency" required value={urgency} disabled={busy} onChange={(event) => setUrgency(event.target.value)}>
                <option value="">Selecione a urgência</option>
                <option value="urgente">Urgente</option>
                <option value="comum">Sem urgência</option>
              </select>
              <button disabled={busy} type="submit">Registrar avaliação</button>
            </form>
          </>
        )}
    </section>
  );
}

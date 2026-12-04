import React, { useEffect, useState } from "react";
import { equipmentStatus } from "../services/adapters";
import { newId } from "../services/api";
import { equipmentService } from "../services/equipmentService";

export default function EquipmentRegistration({ onCreated }) {
  const [references, setReferences] = useState(null);
  const [attempt, setAttempt] = useState(0);
  const [loadError, setLoadError] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const [id] = useState(newId);

  useEffect(() => {
    let active = true;
    equipmentService.references()
      .then((data) => { if (active) setReferences(data); })
      .catch((failure) => { if (active) setLoadError(failure.message); });
    return () => { active = false; };
  }, [attempt]);

  async function submit(event) {
    event.preventDefault();
    if (busy) return;
    const fields = Object.fromEntries(new FormData(event.currentTarget));
    for (const key of ["setorId", "tipoId", "fabricanteId"]) {
      fields[key] = fields[key] ? Number(fields[key]) : null;
    }
    setBusy(true);
    setError("");
    try {
      onCreated(await equipmentService.create({ ...fields, id }));
    } catch (failure) {
      setError(failure.message);
    } finally {
      setBusy(false);
    }
  }

  if (loadError) return <div><p role="alert">{loadError}</p><button type="button" onClick={() => {
    setLoadError("");
    setAttempt((n) => n + 1);
  }}>Tentar novamente</button></div>;
  if (!references) return <p role="status">Carregando opções de cadastro…</p>;
  return (
    <form className="request-form" onSubmit={submit} aria-busy={busy}>
      <h2>Novo equipamento</h2>
      <label>Patrimônio<input name="numeroPatrimonial" required maxLength={50} /></label>
      <label>Modelo<input name="modelo" required maxLength={100} /></label>
      <label>Nome do equipamento (opcional)<input name="nome" maxLength={100} /></label>
      <label>Número de série (opcional)<input name="numeroSerie" maxLength={100} /></label>
      <label>Situação inicial<select name="statusAtual" required defaultValue="">
        <option value="">Selecione</option>
        {Object.entries(equipmentStatus).map(([value, label]) => <option key={value} value={value}>{label}</option>)}
      </select></label>
      <label>Criticidade<select name="criticidade" required defaultValue="">
        <option value="">Selecione</option><option value="BAIXA">Baixa</option>
        <option value="MEDIA">Média</option><option value="ALTA">Alta</option>
      </select></label>
      {[
        ["setorId", "Setor", references.setores],
        ["tipoId", "Tipo de equipamento", references.tipos],
        ["fabricanteId", "Fabricante", references.fabricantes],
      ].map(([name, label, options]) => <label key={name}>{label} (opcional)
        <select name={name}><option value="">Sem vínculo</option>
          {options.map((item) => <option key={item.id} value={item.id}>{item.nome}</option>)}
        </select>
      </label>)}
      {error && <p role="alert">{error}</p>}
      <button type="submit" className="button button-primary" disabled={busy}>{busy ? "Salvando…" : "Salvar equipamento"}</button>
    </form>
  );
}

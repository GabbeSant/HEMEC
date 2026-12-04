import { demoMode } from "../services/api";
import RequestEvaluation from "../components/requests/RequestEvaluation";
import React from "react";
import StatusField from "../components/StatusField";
import { requestService } from "../services/requestService";
import { requestStatus } from "../services/adapters";
import { useRequests } from "../hooks/useRequests";
import { formatDateTime } from "../utils/formatDateTime";
import "./RequestsPage.css";

export default function RequestDetailPage({ requestId }) {
  const { status, requests, error, retry } = useRequests(requestId);
  const request = requests.find((item) => item.id === requestId);

  return (
    <div className="requests-page">
      <a href="#/chamados">Voltar aos chamados</a>
      <header><h1>Detalhes do chamado</h1></header>
      {status === "loading" ? (
        <p role="status">Carregando chamado…</p>
      ) : status === "error" ? (
        <div>
          <p role="alert">{demoMode ? "Não foi possível ler os chamados deste navegador." : error}</p>
          <button type="button" onClick={retry}>Tentar novamente</button>
        </div>
      ) : !request ? (
        <p role="status">Chamado não encontrado.</p>
      ) : (
        <>
          <section className="request-detail-section" aria-labelledby="request-detail-title">
            <h2 id="request-detail-title">{request.reference}</h2>
            <dl className="request-detail-facts">
              <div><dt>{demoMode ? "Equipamento na abertura" : "Equipamento vinculado"}</dt><dd>{request.asset} — {request.equipmentName}</dd></div>
              <div><dt>Situação</dt><dd>{demoMode ? request.status : <StatusField initial={request.status}
                label="Nova situação do chamado" options={requestStatus} onSave={(value) => requestService.setStatus(requestId, value)} />}</dd></div>
              <div><dt>Setor da abertura</dt><dd>{request.sector}</dd></div>
              <div><dt>Solicitante</dt><dd>{request.requester.name}{request.requester.email && ` · ${request.requester.email}`}</dd></div>
              <div><dt>Data da abertura</dt><dd><time dateTime={request.createdAt}>{formatDateTime(request.createdAt)}</time></dd></div>
            </dl>
            <a href={`#/equipamentos/${encodeURIComponent(request.equipmentId)}`}>Ver ficha e histórico do equipamento</a>
          </section>
          <section className="request-detail-section" aria-labelledby="request-problem-title">
            <h2 id="request-problem-title">Problema relatado</h2>
            <p className="request-problem">{request.description}</p>
          </section>
          {demoMode ? <p className="request-local-note">
            Registro local deste navegador. A relação com ordens de serviço ainda não está disponível;
            registrar este chamado não gera uma OS.
          </p> : <RequestEvaluation requestId={requestId} />}
        </>
      )}
    </div>
  );
}

import { activeOrderStatus, unavailableStatus, urgentPriority } from "../../services/displayOptions";
import { demoMode } from "../../services/api";
import React from "react";
import { filterWorkOrders } from "../../utils/filterWorkOrders";

function Indicator({ label, value, status, href, id }) {
  return (
    <div>
      <dt>
        {status === "success" ? (
          <a
            className="dashboard-indicator-link"
            href={href}
            aria-describedby={id}
          >
            {label}
          </a>
        ) : (
          label
        )}
      </dt>
      <dd id={id}>
        {status === "success" ? (
          value.toLocaleString("pt-BR")
        ) : (
          <>
            <span aria-hidden="true">—</span>
            <span className="dashboard-sr-only">
              {status === "loading" ? "Carregando" : "Não disponível"}
            </span>
          </>
        )}
      </dd>
    </div>
  );
}

export default function DashboardIndicators({
  requestsSource,
  ordersSource,
  equipmentSource,
}) {
  const orders = ordersSource.data ?? [];
  const equipment = equipmentSource.equipment;
  const unavailable = equipment.filter(
    (item) => item.status === unavailableStatus,
  ).length;
  const sources = [
    ["chamados", requestsSource],
    ["ordens de serviço", ordersSource],
    ["equipamentos", equipmentSource],
  ];
  return (
    <section
      className="dashboard-summary"
      aria-labelledby="dashboard-summary-title"
    >
      <h2 id="dashboard-summary-title">Indicadores operacionais</h2>
      <dl className="dashboard-indicators">
        <Indicator
          label="Chamados abertos"
          value={
            requestsSource.requests.filter((item) => item.status === "Aberto")
              .length
          }
          status={requestsSource.status}
          href="#/chamados?situacao=Aberto"
          id="dashboard-open-requests-value"
        />
        <Indicator
          label={demoMode ? "OS em atendimento" : "OS em execução"}
          value={filterWorkOrders(orders, { status: activeOrderStatus }).length}
          status={ordersSource.status}
          href={`#/ordens-servico?situacao=${encodeURIComponent(activeOrderStatus)}`}
          id="dashboard-active-orders-value"
        />
        <Indicator
          label={demoMode ? "OS de prioridade alta" : "OS urgentes pendentes"}
          value={
            filterWorkOrders(orders, { priority: urgentPriority, pending: true }).length
          }
          status={ordersSource.status}
          href={`#/ordens-servico?prioridade=${urgentPriority}&pendentes=1`}
          id="dashboard-priority-orders-value"
        />
        <Indicator
          label={demoMode ? "Equipamentos indisponíveis" : "Equipamentos inativos"}
          value={unavailable}
          status={equipmentSource.status}
          href={`#/equipamentos?situacao=${encodeURIComponent(unavailableStatus)}`}
          id="dashboard-unavailable-equipment-value"
        />
      </dl>
      <div className="dashboard-indicator-feedback">
        {sources
          .filter(([, source]) => source.status === "loading")
          .map(([label]) => (
            <p key={label} role="status">
              Carregando indicadores de {label}…
            </p>
          ))}
        {sources
          .filter(([, source]) => source.status === "error")
          .map(([label, source]) => (
            <div className="dashboard-indicator-error" key={label}>
              <p role="alert">
                Indicadores de {label}. {source.error}
              </p>
              <button type="button" onClick={source.retry}>
                Tentar novamente
              </button>
            </div>
          ))}
        {equipmentSource.status === "success" && equipment.length === 0 && (
          <p role="status">Nenhum equipamento cadastrado.</p>
        )}
      </div>
    </section>
  );
}

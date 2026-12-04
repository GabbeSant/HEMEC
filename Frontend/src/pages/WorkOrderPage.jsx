import { demoMode } from "../services/api";
import React from "react";
import StatusField from "../components/StatusField";
import { workOrderService } from "../services/workOrderService";
import { orderStatus } from "../services/adapters";
import { useWorkOrders } from "../hooks/useWorkOrders";
import { formatDateOnly } from "../utils/formatDateOnly";
import WorkOrderAttendances from "../components/work-orders/WorkOrderAttendances";
import "../components/work-orders/WorkOrders.css";

export default function WorkOrderPage({ orderId }) {
  const { status, data: order, error, retry } = useWorkOrders(orderId);
  const equipment = order?.equipment;

  return (
    <div className="work-order-page">
      <a className="work-order-back" href="#/dashboard">
        Voltar à dashboard
      </a>
      {status === "loading" ? (
        <p role="status">Carregando ordem de serviço…</p>
      ) : status === "error" ? (
        <div>
          <h1>Consulta da OS</h1>
          <p role="alert">{error}</p>
          <button className="work-order-retry" type="button" onClick={retry}>
            Tentar novamente
          </button>
        </div>
      ) : !order ? (
        <div>
          <h1>OS não encontrada</h1>
          <p>
            Esta identificação não corresponde a uma ordem disponível. Volte à
            dashboard para consultar as OS.
          </p>
        </div>
      ) : (
        <>
          <header>
            <h1>{order.reference ?? order.id}</h1>
            <p>Consulte a ordem de serviço e registre os atendimentos técnicos.</p>
          </header>
          <section
            className="work-order-section"
            aria-labelledby="work-order-overview-title"
          >
            <h2 id="work-order-overview-title">Identificação da OS</h2>
            <dl className="work-order-details">
              <div>
                <dt>Situação</dt>
                <dd>{demoMode ? order.status : <StatusField initial={order.status} options={orderStatus}
                  label="Nova situação da OS" onSave={(value) => workOrderService.setStatus(orderId, value)} />}</dd>
              </div>
              <div>
                <dt>{demoMode ? "Prioridade" : "Urgência da avaliação"}</dt>
                <dd>
                  <span
                    className={`work-order-priority${["Alta", "Urgente"].includes(order.priority) ? " is-high" : ""}`}
                  >
                    {order.priority}
                  </span>
                </dd>
              </div>
              <div>
                <dt>Data da abertura</dt>
                <dd>
                  <time dateTime={order.openedAt}>
                    {formatDateOnly(order.openedAt)}
                  </time>
                </dd>
              </div>
              <div>
                <dt>Solicitante</dt>
                <dd>{order.openedBy}</dd>
              </div>
              <div>
                <dt>Setor da abertura</dt>
                <dd>{order.sector}</dd>
              </div>
              <div>
                <dt>Chamado de origem</dt>
                <dd>{order.requestId ? <a href={`#/chamados/${order.requestId}`}>CH-{order.requestId}</a> : "Não informado"}</dd>
              </div>
            </dl>
          </section>
          <section
            className="work-order-section"
            aria-labelledby="work-order-equipment-title"
          >
            <h2 id="work-order-equipment-title">Equipamento</h2>
            {equipment ? (
              <dl className="work-order-details">
                {[
                  ["Nome", equipment.name],
                  ["Patrimônio", equipment.asset],
                  ["Número de série", equipment.serial],
                  ["Marca", equipment.brand],
                  ["Modelo", equipment.model],
                  ["Setor atual", equipment.sector],
                ].map(([label, value]) => (
                  <div key={label}>
                    <dt>{label}</dt>
                    <dd>{value}</dd>
                  </div>
                ))}
              </dl>
            ) : (
              <p>Equipamento não localizado no inventário atual.</p>
            )}
            {equipment && (
              <a className="work-order-equipment-link" href={`#/equipamentos/${encodeURIComponent(equipment.id)}`}>
                Ver ficha e histórico do equipamento
              </a>
            )}
          </section>
          <section
            className="work-order-section"
            aria-labelledby="work-order-problem-title"
          >
            <h2 id="work-order-problem-title">Problema relatado</h2>
            <p>{order.description}</p>
          </section>
          <WorkOrderAttendances order={order} />
        </>
      )}
    </div>
  );
}

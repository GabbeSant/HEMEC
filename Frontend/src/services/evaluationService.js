import { api, newId } from "./api.js";

export const evaluationService = {
  async forRequest(requestId) {
    const [evaluations, orders] = await Promise.all([api("/avaliacoes"), api("/ordens-servico")]);
    const byEvaluation = new Map(orders.map((order) => [order.avaliacaoId, order.id]));
    return evaluations.filter((item) => item.chamadoId === Number(requestId))
      .map((item) => ({ ...item, orderId: byEvaluation.get(item.id) }));
  },
  create(requestId, nivelUrgencia) {
    return api("/avaliacoes", { body: { id: newId(), chamadoId: Number(requestId), nivelUrgencia } });
  },
};

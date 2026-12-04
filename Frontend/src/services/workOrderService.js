import { demoWorkOrders } from "../data/demoWorkOrders.js";
import { equipmentService } from "./equipmentService.js";
import { adaptWorkOrder } from "./adapters.js";
import { api, demoMode, getOne, newId } from "./api.js";

function indexById(items) {
  return new Map(items.map((item) => [String(item.id), item]));
}

async function joinOrders(orders) {
  if (!orders.length) return [];
  const [requests, equipment, evaluations] = await Promise.all([
    api("/chamados"), equipmentService.list(), api("/avaliacoes"),
  ]);
  const byRequest = indexById(requests);
  const byEquipment = indexById(equipment);
  const byEvaluation = indexById(evaluations);
  return orders.map((order) => {
    const request = byRequest.get(String(order.chamadoId));
    return adaptWorkOrder(order, request, byEquipment.get(String(request?.equipamentoId)), byEvaluation.get(String(order.avaliacaoId)));
  });
}

export const workOrderService = {
  setStatus(id, status) {
    return api(`/ordens-servico/${id}`, { method: "PATCH", body: { status } });
  },
  async list() {
    if (!demoMode) return joinOrders(await api("/ordens-servico"));
    const equipment = indexById(await equipmentService.list());
    return demoWorkOrders.map((order) => ({ ...order, equipment: equipment.get(order.equipmentId) ?? null }));
  },
  async getById(id) {
    if (demoMode) return (await this.list()).find((order) => order.id === id) ?? null;
    const dto = await getOne("/ordens-servico", id);
    return dto && (await joinOrders([dto]))[0];
  },
  async create(chamadoId, avaliacaoId) {
    const now = new Date();
    const localDateTime = new Date(now.getTime() - now.getTimezoneOffset() * 60000).toISOString().slice(0, -1);
    return api("/ordens-servico", { body: { id: newId(), chamadoId: Number(chamadoId), avaliacaoId,
      dataGeracao: localDateTime, status: "PENDENTE" } });
  },
};

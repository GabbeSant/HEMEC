import { equipmentService } from "./equipmentService.js";
import { api, demoMode, getOne, newId } from "./api.js";
import { adaptRequest } from "./adapters.js";

const storageKey = "hemec-requests-v1";

function readRequests() {
  const saved = localStorage.getItem(storageKey);
  if (saved === null) return [];
  const payload = JSON.parse(saved);
  if (
    payload?.version !== 1 ||
    !Array.isArray(payload.requests) ||
    !payload.requests.every(
      (item) =>
        item &&
        [
          "id",
          "reference",
          "equipmentId",
          "equipmentName",
          "asset",
          "sector",
          "description",
          "createdAt",
        ].every((key) => typeof item[key] === "string") &&
        item.status === "Aberto" &&
        typeof item.requester?.email === "string" &&
        typeof item.requester?.name === "string" &&
        Number.isFinite(Date.parse(item.createdAt)),
    )
  ) {
    throw new Error("Registros de chamados inválidos");
  }
  return payload.requests;
}

// O armazenamento da demonstração só é acessado no modo explícito.
export const requestService = {
  async getById(id) {
    if (demoMode) return readRequests().find((item) => item.id === id) ?? null;
    const row = await getOne("/chamados", id);
    return row && adaptRequest(row, await equipmentService.getById(row.equipamentoId));
  },
  setStatus(id, status) {
    return api(`/chamados/${id}/status`, { method: "PATCH", body: { status } });
  },
  async list() {
    if (demoMode) return readRequests();
    const [rows, equipment] = await Promise.all([api("/chamados"), equipmentService.list()]);
    const byId = new Map(equipment.map((item) => [item.id, item]));
    return rows.map((row) => adaptRequest(row, byId.get(String(row.equipamentoId))));
  },
  async create({ id: submissionId, equipmentId, description, requester }) {
    if (typeof description !== "string" || !description.trim())
      throw new Error("Descreva o problema relatado.");
    if (!demoMode) {
      const row = await api("/chamados", { body: { id: submissionId ?? newId(), descricao: description.trim(), equipamentoId: Number(equipmentId) } });
      return { id: String(row.id) };
    }
    if (typeof requester?.email !== "string" || !requester.email.trim() ||
        typeof requester?.name !== "string" || !requester.name.trim())
      throw new Error("Entre no sistema para registrar o chamado.");
    const equipment = (await equipmentService.list()).find(
      (item) => item.id === equipmentId,
    );
    if (!equipment)
      throw new Error("Selecione um equipamento disponível no inventário.");
    const requests = readRequests();
    const id = crypto.randomUUID();
    const request = {
      id,
      reference: `CH-${id.toUpperCase()}`,
      equipmentId,
      equipmentName: equipment.name,
      asset: equipment.asset,
      sector: equipment.sector,
      description: description.trim(),
      requester: { name: requester.name, email: requester.email },
      createdAt: new Date().toISOString(),
      status: "Aberto",
    };
    localStorage.setItem(
      storageKey,
      JSON.stringify({ version: 1, requests: [...requests, request] }),
    );
    return request;
  },
};

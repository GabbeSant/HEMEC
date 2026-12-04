export const equipmentStatus = { ATIVO: "Ativo", INATIVO: "Inativo", EM_MANUTENCAO: "Em manutenção", DESCARTADO: "Descartado" };
export const requestStatus = { ABERTO: "Aberto", EM_ATENDIMENTO: "Em atendimento", AGUARDANDO_PECA: "Aguardando peça", RESOLVIDO: "Resolvido", CANCELADO: "Cancelado" };
export const orderStatus = { PENDENTE: "Pendente", EM_EXECUCAO: "Em execução", CONCLUIDA: "Concluída", CANCELADA: "Cancelada" };

export function adaptEquipment(dto) {
  return {
    id: String(dto.id), asset: dto.numeroPatrimonial, name: dto.nome || dto.modelo, model: dto.modelo,
    serial: dto.numeroSerie || "Não informado",
    brand: dto.fabricanteNome || (dto.fabricanteId == null ? "Não informado" : `Fabricante #${dto.fabricanteId}`),
    sector: dto.setorNome || (dto.setorId == null ? "Não informado" : `Setor #${dto.setorId}`),
    criticality: { ALTA: "Alta", MEDIA: "Média", BAIXA: "Baixa" }[dto.criticidade],
    status: equipmentStatus[dto.statusAtual] ?? dto.statusAtual,
  };
}

export function adaptRequest(dto, equipment) {
  return {
    id: String(dto.id), reference: "CH-" + dto.id, equipmentId: String(dto.equipamentoId),
    equipmentName: equipment?.name ?? `Equipamento #${dto.equipamentoId}`,
    asset: equipment?.asset ?? "Patrimônio não informado", sector: dto.setorAbertura ?? "Não informado",
    requester: { name: `Usuário #${dto.usuarioId}` }, description: dto.descricao,
    status: requestStatus[dto.status] ?? dto.status, createdAt: dto.dataAbertura,
  };
}

export function adaptWorkOrder(dto, request, equipment, evaluation) {
  return {
    id: String(dto.id), reference: "OS-" + dto.id, requestId: String(dto.chamadoId),
    equipmentId: request ? String(request.equipamentoId) : null, equipment,
    openedBy: request ? `Usuário #${request.usuarioId}` : "Não informado",
    sector: request?.setorAbertura ?? "Não informado", description: request?.descricao ?? "Não informado",
    openedAt: dto.dataGeracao.split("T")[0], status: orderStatus[dto.status] ?? dto.status,
    priority: evaluation == null ? "Não informada" : evaluation.nivelUrgencia ? "Urgente" : "Sem urgência",
  };
}

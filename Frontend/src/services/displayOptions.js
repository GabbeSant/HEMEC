import { demoMode } from "./api.js";

export const equipmentStatuses = demoMode
  ? ["Disponível", "Em manutenção", "Indisponível"]
  : ["Ativo", "Inativo", "Em manutenção", "Descartado"];
export const unavailableStatus = demoMode ? "Indisponível" : "Inativo";
export const activeOrderStatus = demoMode ? "Em atendimento" : "Em execução";
export const urgentPriority = demoMode ? "Alta" : "Urgente";

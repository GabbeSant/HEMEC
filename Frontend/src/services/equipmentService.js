import { demoEquipment } from "../data/demoEquipment.js";
import { api, demoMode, getOne } from "./api.js";
import { adaptEquipment } from "./adapters.js";

export const equipmentService = {
  references() {
    return api("/equipamentos/referencias");
  },
  async create(fields) {
    return adaptEquipment(await api("/equipamentos", { body: fields }));
  },
  async list() {
    if (demoMode) return demoEquipment.map((item) => ({ ...item }));
    return (await api("/equipamentos")).map(adaptEquipment);
  },
  async getById(id) {
    if (demoMode) return demoEquipment.find((item) => item.id === id) ?? null;
    const dto = await getOne("/equipamentos", id);
    return dto && adaptEquipment(dto);
  },
};

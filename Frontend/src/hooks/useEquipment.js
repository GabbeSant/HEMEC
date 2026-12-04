import { useEffect, useState } from "react";
import { equipmentService } from "../services/equipmentService";

export function useEquipment(equipmentId = null) {
  const [result, setResult] = useState({ status: "loading", equipment: [] });
  const [attempt, setAttempt] = useState(0);
  useEffect(() => {
    let cancelled = false;
    setResult({ status: "loading", equipment: [] });
    async function load() {
      try {
        const equipment = equipmentId === null
          ? await equipmentService.list()
          : [await equipmentService.getById(equipmentId)].filter(Boolean);
        if (!Array.isArray(equipment)) throw new Error("Lista de equipamentos inválida");
        if (!cancelled) setResult({ status: "success", equipment });
      } catch (error) {
        if (!cancelled) setResult({ status: "error", error: error.message, equipment: [] });
      }
    }
    load();
    return () => { cancelled = true; };
  }, [attempt, equipmentId]);
  return { ...result, retry: () => setAttempt((value) => value + 1) };
}

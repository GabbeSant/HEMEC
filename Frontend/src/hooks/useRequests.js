import { useEffect, useState } from "react";
import { requestService } from "../services/requestService";

export function useRequests(id = null) {
  const [result, setResult] = useState({ status: "loading", requests: [] });
  const [attempt, setAttempt] = useState(0);
  useEffect(() => {
    let cancelled = false;
    setResult({ status: "loading", requests: [] });
    const source = id === null ? requestService.list() : requestService.getById(id).then((item) => item ? [item] : []);
    source
      .then((requests) => {
        if (!Array.isArray(requests)) throw new Error("Lista de chamados inválida");
        if (!cancelled) setResult({ status: "success", requests });
      })
      .catch((error) => {
        if (!cancelled) setResult({ status: "error", error: error.message, requests: [] });
      });
    return () => {
      cancelled = true;
    };
  }, [attempt, id]);
  return { ...result, retry: () => setAttempt((value) => value + 1) };
}

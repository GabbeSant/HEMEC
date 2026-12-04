export const demoMode = import.meta.env?.VITE_DATA_MODE === "demo";
const base = (import.meta.env?.VITE_API_BASE_URL || "/api").replace(/\/+$/, "");
const sessionKey = "hemec-session-v1";
export const sessionEvent = "hemec-session-change";

export function clearSession(reason = "") {
  sessionStorage.removeItem(sessionKey);
  window.dispatchEvent(new CustomEvent(sessionEvent, { detail: reason }));
}

export function readSession() {
  const raw = sessionStorage.getItem(sessionKey);
  if (!raw) return null;
  try {
    const saved = JSON.parse(raw);
    if (saved.token && saved.name && saved.base === base && saved.expiresAt > Date.now()) return saved;
  } catch { /* Uma sessão ilegível exige novo login. */ }
  clearSession("A sessão expirou. Entre novamente para continuar.");
  return null;
}

export class ApiError extends Error {
  constructor(status, message) {
    super(message);
    this.status = status;
  }
}

export async function api(path, { body, method = body === undefined ? "GET" : "POST", anonymous = false } = {}) {
  const session = anonymous ? null : readSession();
  if (!anonymous && !session) throw new ApiError(401, "Entre novamente para continuar.");
  const headers = { Accept: "application/json" };
  if (session) headers.Authorization = "Bearer " + session.token;
  if (body !== undefined) headers["Content-Type"] = "application/json";
  let response;
  try {
    response = await fetch(base + path, {
      method, headers,
      body: JSON.stringify(body), cache: "no-store", redirect: "error",
    });
  } catch {
    throw new ApiError(0, "Sem conexão com a API. Verifique se o servidor está disponível.");
  }
  if (!response.ok) {
    // Uma resposta atrasada da sessão anterior não deve encerrar o novo login.
    if (response.status === 401 && session && readSession()?.token === session.token) {
      clearSession("A sessão perdeu a validade. Entre novamente para continuar.");
    }
    const details = await response.json().catch(() => null);
    const fallback = { 401: "Entre novamente para continuar.", 403: "Acesso negado para esta conta." };
    throw new ApiError(response.status, details?.mensagens?.join(" ") || fallback[response.status] || `Falha na API (HTTP ${response.status}).`);
  }
  return response.status === 204 ? null : response.json();
}

export async function signIn(username, password) {
  const data = await api("/auth/login", { anonymous: true, body: { username, password } });
  if (typeof data.accessToken !== "string" || !data.accessToken || data.tokenType !== "Bearer" ||
      !Number.isFinite(data.expiresInSeconds) || data.expiresInSeconds <= 0) {
    throw new Error("Resposta de autenticação inválida.");
  }
  const session = { name: username, token: data.accessToken, base, expiresAt: Date.now() + data.expiresInSeconds * 1000 };
  sessionStorage.setItem(sessionKey, JSON.stringify(session));
  window.dispatchEvent(new Event(sessionEvent));
  return session;
}

// O contrato de criação recebe um Integer positivo atribuído pelo cliente.
export function newId() {
  const [random] = crypto.getRandomValues(new Uint32Array(1));
  return (random % 2147483647) + 1;
}

export async function getOne(collection, id) {
  if (!/^[1-9]\d*$/.test(String(id)) || Number(id) > 2147483647) return null;
  try {
    return await api(collection + "/" + id);
  } catch (error) {
    if (error.status === 404) return null;
    throw error;
  }
}

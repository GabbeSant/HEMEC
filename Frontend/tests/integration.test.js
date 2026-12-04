import { afterEach, beforeEach, test } from "node:test";
import assert from "node:assert/strict";
import { api, clearSession, getOne, readSession, signIn } from "../src/services/api.js";
import { equipmentService } from "../src/services/equipmentService.js";
import { requestService } from "../src/services/requestService.js";
import { workOrderService } from "../src/services/workOrderService.js";
import { evaluationService } from "../src/services/evaluationService.js";
import { filterWorkOrders } from "../src/utils/filterWorkOrders.js";

import { attendanceService } from "../src/services/attendanceService.js";

let calls;
const login = { accessToken: "fixture", tokenType: "Bearer", expiresInSeconds: 3600 };
function serve(routes) {
  globalThis.fetch = async (path, init) => {
    const body = init.body && JSON.parse(init.body);
    calls.push({ path, headers: init.headers, body, method: init.method });
    const route = routes[init.method + " " + path];
    assert.ok(route, "Rota inesperada: " + path);
    return Response.json(route.data ?? route, { status: route.code ?? 200 });
  };
}
beforeEach(() => {
  const data = new Map();
  Object.defineProperty(globalThis, "sessionStorage", { configurable: true, value: {
    getItem: (key) => data.get(key), setItem: (key, value) => data.set(key, value),
    removeItem: (key) => data.delete(key),
  } });
  globalThis.window = new EventTarget();
  calls = [];
  serve({ "POST /api/auth/login": login });
});
const realFetch = globalThis.fetch;
afterEach(() => { globalThis.fetch = realFetch; });

test("login envia o contrato real e usa Bearer apenas nas consultas", async () => {
  await signIn("operador", "ficticia");
  assert.deepEqual(calls[0].body, { username: "operador", password: "ficticia" });
  assert.equal(calls[0].headers.Authorization, undefined);
  serve({ "GET /api/equipamentos/7": { id: 7, numeroPatrimonial: "LAB-7", modelo: "Monitor", statusAtual: "DESCARTADO", setorId: 2 } });
  const item = await equipmentService.getById("7");
  assert.equal(calls[1].headers.Authorization, "Bearer fixture");
  assert.equal(item.status, "Descartado");
  assert.equal(item.id, "7");
  assert.equal(item.sector, "Setor #2");
  assert.equal(item.serial, "Não informado");
});

test("403 mantém a sessão e 401 encerra a sessão ativa", async () => {
  await signIn("demo", "ficticia");
  for (const status of [403, 401]) {
    serve({ "GET /api/chamados": { code: status, data: {} } });
    await assert.rejects(api("/chamados"), { status });
    assert.equal(Boolean(readSession()), status === 403);
  }
});

test("expiração e logout bloqueiam chamadas antes da rede", async () => {
  const session = await signIn("demo", "ficticia");
  sessionStorage.setItem("hemec-session-v1", JSON.stringify({ ...session, expiresAt: Date.now() - 1 }));
  await assert.rejects(api("/equipamentos"), { status: 401 });
  await signIn("demo", "ficticia");
  clearSession();
  assert.equal(readSession(), null);
  assert.equal(calls.length, 2);
});

test("falhas de rede e HTTP não viram registros de demonstração", async () => {
  await signIn("demo", "ficticia");
  serve({ "GET /api/equipamentos/15": { code: 404 }, "GET /api/equipamentos": { code: 500 } });
  assert.equal(await getOne("/equipamentos", "15"), null);
  await assert.rejects(equipmentService.list(), { status: 500 });
  globalThis.fetch = async () => { throw new TypeError("offline"); };
  await assert.rejects(requestService.list(), { status: 0 });
});

test("abertura, avaliação e OS usam apenas campos aceitos pelos controllers", async () => {
  await signIn("demo", "ficticia");
  serve({
    "POST /api/chamados": { id: 73 }, "POST /api/avaliacoes": { id: 42 },
    "POST /api/ordens-servico": { id: 28 },
  });
  assert.deepEqual(await requestService.create({ equipmentId: "7", description: " Alarme " }), { id: "73" });
  assert.deepEqual(calls[1].body, { id: calls[1].body.id, equipamentoId: 7, descricao: "Alarme" });
  assert.ok(calls[1].body.id > 0 && calls[1].body.id <= 2147483647);
  await evaluationService.create("73", false);
  assert.deepEqual(calls[2].body, { id: calls[2].body.id, chamadoId: 73, nivelUrgencia: false });
  await workOrderService.create("73", 42);
  assert.equal(calls[3].body.avaliacaoId, 42);
  assert.equal(calls[3].body.status, "PENDENTE");
});

test("OS usa o chamado, equipamento e avaliação vinculados e exclui canceladas dos alertas", async () => {
  await signIn("demo", "ficticia");
  serve({
    "GET /api/ordens-servico/28": { id: 28, chamadoId: 73, avaliacaoId: 42, dataGeracao: "2026-12-02T22:30:00", status: "CANCELADA" },
    "GET /api/chamados": [{ id: 73, equipamentoId: 7, usuarioId: 4, descricao: "Alarme" }],
    "GET /api/equipamentos": [{ id: 7, modelo: "Monitor", setorId: 9 }],
    "GET /api/avaliacoes": [{ id: 42, chamadoId: 73, nivelUrgencia: true }],
  });
  const order = await workOrderService.getById("28");
  assert.equal(order.description, "Alarme");
  assert.equal(order.equipment.name, "Monitor");
  assert.equal(order.sector, "Não informado");
  assert.equal(order.priority, "Urgente");
  assert.equal(order.openedAt, "2026-12-02");
  assert.equal(filterWorkOrders([order], { pending: true }).length, 0);
});

test("resposta 401 atrasada preserva um login mais recente", async () => {
  await signIn("primeira", "teste");
  let reply;
  globalThis.fetch = () => new Promise((resolve) => { reply = resolve; });
  const pending = api("/equipamentos");
  serve({ "POST /api/auth/login": { ...login, accessToken: "segunda-sessao" } });
  await signIn("segunda", "teste");
  reply(Response.json({}, { status: 401 }));
  await assert.rejects(pending, { status: 401 });
  assert.equal(readSession().name, "segunda");
});

test("nova tentativa do mesmo formulário preserva o ID após perda da resposta", async () => {
  await signIn("demo", "teste");
  const form = { id: 3821, equipmentId: "7", description: "Alarme" };
  globalThis.fetch = async () => { throw new TypeError("resposta interrompida"); };
  await assert.rejects(requestService.create(form), { status: 0 });
  serve({ "POST /api/chamados": { code: 409, data: { mensagens: ["ID de chamado já cadastrado"] } } });
  await assert.rejects(requestService.create(form), { status: 409 });
  assert.equal(calls.at(-1).body.id, form.id);
});

test("cadastro mantém identificação do equipamento e referências do servidor", async () => {
  await signIn("demo", "teste");
  const data = { id: 51, numeroPatrimonial: "LAB-51", modelo: "Modelo 51", nome: "Monitor", numeroSerie: "SR-51",
    statusAtual: "ATIVO", criticidade: "MEDIA", setorId: 1, fabricanteId: 2 };
  serve({ "POST /api/equipamentos": { ...data, setorNome: "Laboratório", fabricanteNome: "Fabricante didático" } });
  const item = await equipmentService.create(data);
  assert.deepEqual(calls.at(-1).body, data);
  assert.equal(item.brand, "Fabricante didático");
  assert.equal(item.sector, "Laboratório");
  assert.equal(item.serial, "SR-51");
});

test("atendimento COE exige empresa e registra reparo, minutos e OS na API", async () => {
  await signIn("demo", "teste");
  const form = { id: 53, orderId: "52", performedAt: "2026-12-04T11:00", sector: "Bancada",
    technician: "Técnico", description: "Reparo", classification: "COE", hours: 1, minutes: 10,
    tipo: "CORRETIVA", statusCorretiva: "CONCLUIDO", testesFinais: "Verificado" };
  await assert.rejects(attendanceService.create(form), /empresa/);
  const row = { id: 53, ordemServicoId: 52, dataExecucao: form.performedAt, tipo: "CORRETIVA",
    descricaoReparo: "Reparo", statusCorretiva: "CONCLUIDO", testesFinais: "Verificado",
    atendimento: { tecnico: "Técnico", setor: "Bancada", servico: "Reparo", minutos: 70,
      classificacao: "COE", empresa: "Empresa fictícia" } };
  serve({ "POST /api/manutencoes": row, "GET /api/manutencoes?ordemServicoId=52": [row] });
  const saved = await attendanceService.create({ ...form, company: "Empresa fictícia" });
  assert.deepEqual(calls.at(-1).body, row);
  assert.equal(saved.workedMinutes, 70);
  assert.deepEqual(await attendanceService.list("52"), [saved]);
});

test("alterações de situação enviam só o novo estado por PATCH", async () => {
  await signIn("demo", "teste");
  serve({ "PATCH /api/chamados/50/status": { status: "EM_ATENDIMENTO" },
    "PATCH /api/ordens-servico/52": { status: "EM_EXECUCAO" } });
  await requestService.setStatus("50", "EM_ATENDIMENTO");
  await workOrderService.setStatus("52", "EM_EXECUCAO");
  assert.deepEqual(calls.slice(1).map((call) => call.body), [{ status: "EM_ATENDIMENTO" }, { status: "EM_EXECUCAO" }]);
});

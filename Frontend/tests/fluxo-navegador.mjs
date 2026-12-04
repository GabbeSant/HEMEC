import assert from "node:assert/strict";
import { chromium } from "playwright-core";

// A URL é explícita porque este ensaio grava um fluxo inteiro no banco escolhido.
const origin = process.env.HEMEC_E2E_URL;
if (!origin) throw new Error("Defina HEMEC_E2E_URL com a URL do frontend de ensaio (perfil dev).");

const browser = await chromium.launch({ channel: process.env.HEMEC_BROWSER_CHANNEL || "chrome" });
try {
  const page = await browser.newPage({ viewport: { width: 1366, height: 850 } });
  const exceptions = [];
  const failures = [];
  const httpErrors = [];
  const consoleErrors = [];
  page.on("pageerror", (error) => exceptions.push(error.message));
  page.on("requestfailed", (request) => {
    if (request.failure()?.errorText !== "net::ERR_ABORTED") failures.push(request.url());
  });
  page.on("console", (message) => {
    if (message.type() === "error") consoleErrors.push(message.text());
  });
  page.on("response", (response) => {
    if (response.status() >= 400) httpErrors.push([new URL(response.url()).pathname, response.status()]);
  });

  const asset = "ENSAIO-" + Date.now();
  const field = (name) => page.locator(`[name="${name}"]`);
  const button = (name) => page.getByRole("button", { name, exact: true });
  const link = (name) => page.getByRole("link", { name, exact: true });
  const visible = (text) => page.getByText(text, { exact: true }).filter({ visible: true }).first().waitFor();

  await page.goto(new URL("/#/equipamentos", origin).href);
  await page.waitForURL(/#\/login/);
  await field("username").fill("demo");
  await field("password").fill("senha-incorreta");
  await button("Entrar").click();
  await visible("Usuário ou senha inválidos");
  await field("password").fill("demo-hemec");
  await button("Entrar").click();

  await button("Cadastrar equipamento").click();
  await field("numeroPatrimonial").fill("LAB-001");
  await field("modelo").fill("Modelo de ensaio");
  await field("nome").fill(asset);
  await field("numeroSerie").fill("SR-" + asset);
  await field("statusAtual").selectOption("ATIVO");
  await field("criticidade").selectOption("ALTA");
  for (const name of ["setorId", "tipoId", "fabricanteId"]) await field(name).selectOption("1");
  await button("Salvar equipamento").click();
  await visible("Número patrimonial já cadastrado");
  await field("numeroPatrimonial").fill(asset);
  await button("Salvar equipamento").click();
  await link("Consultar ficha").click();
  await visible("SR-" + asset);
  const equipmentId = page.url().split("/").at(-1);

  await link("Abrir chamado").click();
  assert.equal(await page.locator("#request-equipment").inputValue(), equipmentId);
  await page.getByLabel("Problema relatado").fill("Ensaio de bancada " + asset);
  await button("Registrar chamado").click();
  await link("Consultar chamado registrado").click();
  const requestId = page.url().split("/").at(-1);
  await page.getByLabel("Nova situação do chamado").selectOption("EM_ATENDIMENTO");
  await button("Atualizar situação").click();
  await visible("Situação atualizada.");
  await page.getByLabel("Urgência do chamado").selectOption("urgente");
  await button("Registrar avaliação").click();
  await button("Criar OS").click();
  await page.getByRole("link", { name: /Consultar OS-/ }).click();
  const orderId = page.url().split("/").at(-1);
  await page.getByLabel("Nova situação da OS").selectOption("EM_EXECUCAO");
  await button("Atualizar situação").click();
  await visible("Situação atualizada.");

  async function registrarManutencao(tipo, classificacao, minutos) {
    await field("tipo").selectOption(tipo);
    await field("technician").fill("Técnico fictício");
    await field("sector").fill("Bancada de ensaio");
    await field("classification").selectOption(classificacao);
    if (classificacao === "COE") await field("company").fill("Empresa fictícia");
    if (tipo === "CORRETIVA") {
      await field("statusCorretiva").selectOption("CONCLUIDO");
      await field("testesFinais").fill("Ensaio funcional");
    }
    if (tipo === "PREVENTIVA") {
      await field("statusSubstituicao").selectOption("PARCIAL");
      await field("checklistStatus").selectOption("APROVADO");
    }
    await field("minutes").fill(String(minutos));
    const descricao = `${tipo} · ${asset}`;
    await field("description").fill(descricao);
    await button("Salvar atendimento").click();
    await visible(descricao);
  }

  await registrarManutencao("CORRETIVA", "COE", 30);
  await registrarManutencao("PREVENTIVA", "COI", 25);
  await registrarManutencao("PREDITIVA", "COI", 15);
  await page.reload();
  for (const text of ["1 h 10 min", "Empresa fictícia", "Aprovado", "Ensaio funcional", "Em execução"]) await visible(text);

  await page.setViewportSize({ width: 390, height: 844 });
  assert.ok(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth));
  await link("CH-" + requestId).click();
  await visible("Em atendimento");
  await link("Ver ficha e histórico do equipamento").click();
  await visible("OS-" + orderId);
  await visible("CH-" + requestId);
  await link("Voltar ao inventário").click();
  await page.getByLabel("Buscar equipamento", { exact: true }).fill(asset);
  await link(asset).waitFor();
  assert.equal(await page.locator(".equipment-item").count(), 1);
  assert.ok(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth));
  await button("Menu").click();
  await link("Dashboard").click();
  await link("OS urgentes pendentes").click();
  await visible("OS-" + orderId);
  await button("Menu").click();
  await button("Sair").click();
  await page.goto(new URL("/#/os/" + orderId, origin).href);
  await page.waitForURL(/#\/login/);

  assert.deepEqual(exceptions, []);
  assert.deepEqual(failures, []);
  assert.deepEqual(httpErrors, [["/api/auth/login", 401], ["/api/equipamentos", 409]]);
  assert.deepEqual(consoleErrors.filter((value) => !/Failed to load resource:.*\b(401|409)\b/.test(value)), []);
  console.log(`Validado: ${asset}, CH-${requestId}, OS-${orderId}, 3 manutenções, 70 minutos.`);
} finally {
  await browser.close();
}

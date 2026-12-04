package com.example.mvphemec;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:h2:mem:integracao-http")
@ActiveProfiles("dev")
class IntegracaoHttpTest {
    @LocalServerPort int port;
    private final HttpClient client = HttpClient.newHttpClient();
    private final JsonMapper json = JsonMapper.builder().build();

    private HttpResponse<String> request(String path, String token, String body) throws Exception {
        return request(body == null ? "GET" : "POST", path, token, body);
    }

    private HttpResponse<String> request(String method, String path, String token, String body) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/api" + path));
        if (token != null) builder.header("Authorization", "Bearer " + token);
        if (body != null) builder.header("Content-Type", "application/json");
        builder.method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body));
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private JsonNode expect(int status, String path, String token, String body) throws Exception {
        var response = request(path, token, body);
        assertEquals(status, response.statusCode(), path);
        return json.readTree(response.body());
    }

    private String login() throws Exception {
        var result = expect(200, "/auth/login", null, """
                {"username":"demo","password":"demo-hemec"}
                """);
        assertEquals("Bearer", result.get("tokenType").asString());
        assertTrue(result.get("expiresInSeconds").asLong() > 0);
        return result.get("accessToken").asString();
    }

    @Test
    void autenticaEValidaSolicitanteNaApi() throws Exception {
        assertEquals(401, request("/equipamentos", null, null).statusCode());
        expect(401, "/auth/login", null, """
                {"username":"demo","password":"invalida"}
                """);
        String token = login();
        expect(403, "/chamados", token, """
                {"id":700,"descricao":"Teste","equipamentoId":1,"abertoPor":2}
                """);
        expect(400, "/chamados", token, """
                {"id":700,"descricao":"  ","equipamentoId":1}
                """);
        expect(404, "/chamados", token, """
                {"id":700,"descricao":"Teste","equipamentoId":999}
                """);
    }

    @Test
    void aberturaConcorrenteComMesmoIdPreservaUmUnicoChamado() throws Exception {
        String token = login();
        String path = "http://127.0.0.1:" + port + "/api/chamados";
        var post = HttpRequest.newBuilder(URI.create(path))
                .header("Authorization", "Bearer " + token).header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("""
                        {"id":888,"descricao":"Concorrência","equipamentoId":2}
                        """)).build();
        var primeiro = client.sendAsync(post, HttpResponse.BodyHandlers.discarding());
        var segundo = client.sendAsync(post, HttpResponse.BodyHandlers.discarding());
        var respostas = java.util.stream.Stream.of(primeiro.join(), segundo.join())
                .map(HttpResponse::statusCode).sorted().toList();
        assertEquals(java.util.List.of(201, 409), respostas);
        long total = expect(200, "/chamados", token, null).valueStream()
                .filter(item -> item.get("id").asInt() == 888).count();
        assertEquals(1, total);
    }

    @Test
    void consultaInventarioEGravaChamadoAvaliacaoEOrdem() throws Exception {
        String token = login();
        assertEquals(3, expect(200, "/equipamentos", token, null).size());
        assertEquals("LAB-001", expect(200, "/equipamentos/1", token, null).get("numeroPatrimonial").asString());
        String equipamento = """
                {"id":700,"numeroPatrimonial":" LAB-700 ","modelo":"Modelo didático","nome":"Monitor",
                 "numeroSerie":"SR-700","setorId":1,"tipoId":1,"fabricanteId":1,"statusAtual":"ATIVO","criticidade":"ALTA"}
                """;
        var referencias = expect(200, "/equipamentos/referencias", token, null);
        assertEquals(1, referencias.get("setores").get(0).get("id").asInt());
        expect(400, "/equipamentos", token, equipamento.replace(" LAB-700 ", " "));
        var cadastrado = expect(201, "/equipamentos", token, equipamento);
        assertEquals("LAB-700", cadastrado.get("numeroPatrimonial").asString());
        assertEquals("Laboratório didático", cadastrado.get("setorNome").asString());
        expect(409, "/equipamentos", token, equipamento.replace("\"id\":700", "\"id\":710"));
        assertEquals("SR-700", expect(200, "/equipamentos/700", token, null).get("numeroSerie").asString());
        String chamado = """
                {"id":701,"descricao":"Verificar o monitor","equipamentoId":700}
                """;
        var criado = expect(201, "/chamados", token, chamado);
        assertEquals(1, criado.get("usuarioId").asInt());
        assertEquals("Laboratório didático", criado.get("setorAbertura").asString());
        assertEquals("ABERTO", criado.get("status").asString());
        expect(409, "/chamados", token, chamado);
        assertTrue(expect(200, "/chamados", token, null).valueStream().anyMatch(item -> item.get("id").asInt() == 701));
        expect(201, "/avaliacoes", token, """
                {"id":702,"chamadoId":701,"nivelUrgencia":true}
                """);
        String ordem = """
                {"id":703,"dataGeracao":"2026-12-02T10:00:00","status":"PENDENTE","chamadoId":701,"avaliacaoId":702}
                """;
        expect(400, "/ordens-servico", token, ordem.replace("\"chamadoId\":701", "\"chamadoId\":1"));
        expect(201, "/ordens-servico", token, ordem);
        expect(409, "/ordens-servico", token, ordem.replace("\"id\":703", "\"id\":704"));
        var consulta = expect(200, "/ordens-servico/703", token, null);
        assertEquals(701, consulta.get("chamadoId").asInt());
        assertEquals(702, consulta.get("avaliacaoId").asInt());
        assertEquals("PENDENTE", consulta.get("status").asString());
        assertEquals(200, request("PATCH", "/ordens-servico/703", token, "{\"status\":\"EM_EXECUCAO\"}").statusCode());
        assertEquals(400, request("PATCH", "/chamados/701/status", token, "{\"status\":\"INVALIDO\"}").statusCode());
        assertEquals(200, request("PATCH", "/chamados/701/status", token, "{\"status\":\"EM_ATENDIMENTO\"}").statusCode());
        assertEquals("EM_ATENDIMENTO", expect(200, "/chamados/701", token, null).get("status").asString());
    }
    @Test
    void atendimentoTemDuracaoEmpresaEVinculoComOrdem() throws Exception {
        String token = login();
        String body = """
                {"id":850,"ordemServicoId":1,"tipo":"CORRETIVA","dataExecucao":"2026-12-04T11:00:00",
                 "statusCorretiva":"CONCLUIDO","descricaoReparo":"Reparo didático","testesFinais":"Teste funcional",
                 "atendimento":{"tecnico":"Técnico fictício","setor":"Laboratório","servico":"Reparo didático",
                                "minutos":35,"classificacao":"COE","empresa":"Empresa fictícia"}}
                """;
        expect(400, "/manutencoes", token, body.replace("Empresa fictícia", " "));
        expect(400, "/manutencoes", token, body.replace("\"minutos\":35", "\"minutos\":0"));
        expect(403, "/manutencoes", token, body.replace("\"id\":850", "\"id\":850,\"usuarioId\":2"));
        expect(404, "/manutencoes", token, body.replace("\"ordemServicoId\":1", "\"ordemServicoId\":899"));
        var salvo = expect(201, "/manutencoes", token, body);
        assertEquals(1, salvo.get("usuarioId").asInt());
        expect(409, "/manutencoes", token, body);
        assertEquals("Empresa fictícia", expect(200, "/manutencoes/850", token, null).get("atendimento").get("empresa").asString());
        assertTrue(expect(200, "/manutencoes?ordemServicoId=1", token, null).valueStream().anyMatch(row -> row.get("id").asInt() == 850));
        assertEquals(0, expect(200, "/manutencoes?ordemServicoId=899", token, null).size());
        expect(400, "/manutencoes?ordemServicoId=0", token, null);
        assertEquals(409, request("DELETE", "/ordens-servico/1", token, null).statusCode());
    }

    @Test
    void alteracaoConcorrentePreservaTipoDoChecklist() throws Exception {
        String token = login();
        String preventiva = """
                {"id":860,"ordemServicoId":1,"tipo":"PREVENTIVA","dataExecucao":"2026-12-04T12:00:00",
                 "statusSubstituicao":"PARCIAL","checklistStatus":"PENDENTE"}
                """;
        expect(201, "/manutencoes", token, preventiva);
        var base = "http://127.0.0.1:" + port + "/api";
        var novaManutencao = HttpRequest.newBuilder(URI.create(base + "/manutencoes/860"))
                .header("Authorization", "Bearer " + token).header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString("""
                        {"id":860,"ordemServicoId":1,"tipo":"PREDITIVA","dataExecucao":"2026-12-04T12:10:00"}
                        """)).build();
        var novoItem = HttpRequest.newBuilder(URI.create(base + "/checklists/itens"))
                .header("Authorization", "Bearer " + token).header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("""
                        {"id":861,"manutencaoId":860,"tipoTeste":"VISUAL","descricao":"Inspeção"}
                        """)).build();
        var alterar = client.sendAsync(novaManutencao, HttpResponse.BodyHandlers.discarding());
        var incluir = client.sendAsync(novoItem, HttpResponse.BodyHandlers.discarding());
        int statusAlteracao = alterar.join().statusCode();
        int statusInclusao = incluir.join().statusCode();
        if (statusAlteracao == 200) {
            assertEquals(400, statusInclusao);
            expect(404, "/checklists/itens/861", token, null);
        } else {
            assertEquals(409, statusAlteracao);
            assertEquals(201, statusInclusao);
            assertEquals("PREVENTIVA", expect(200, "/manutencoes/860", token, null).get("tipo").asString());
        }
    }

    @Test
    void checklistPreservaVinculoPreventivo() throws Exception {
        String token = login();
        String preventiva = """
                {"id":851,"ordemServicoId":1,"usuarioId":1,"tipo":"PREVENTIVA","dataExecucao":"2026-12-04T11:30:00",
                 "statusSubstituicao":"PARCIAL","checklistStatus":"PENDENTE"}
                """;
        expect(201, "/manutencoes", token, preventiva);
        String item = """
                {"id":852,"manutencaoId":851,"tipoTeste":"VISUAL","descricao":"Inspeção didática"}
                """;
        expect(201, "/checklists/itens", token, item);
        assertEquals(1, expect(200, "/checklists/itens/manutencao/851", token, null).size());
        String preditiva = """
                {"id":851,"ordemServicoId":1,"tipo":"PREDITIVA","dataExecucao":"2026-12-04T11:45:00"}
                """;
        assertEquals(409, request("PUT", "/manutencoes/851", token, preditiva).statusCode());
        assertEquals(409, request("DELETE", "/manutencoes/851", token, null).statusCode());
        assertEquals(204, request("DELETE", "/checklists/itens/852", token, null).statusCode());
        assertEquals(200, request("PUT", "/manutencoes/851", token, preditiva).statusCode());
        assertEquals("PREDITIVA", expect(200, "/manutencoes/851", token, null).get("tipo").asString());
        assertEquals(204, request("DELETE", "/manutencoes/851", token, null).statusCode());
    }
}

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
        var builder = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/api" + path));
        if (token != null) builder.header("Authorization", "Bearer " + token);
        if (body != null) builder.header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(body));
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
        String chamado = """
                {"id":701,"descricao":"Verificar o monitor","equipamentoId":1}
                """;
        var criado = expect(201, "/chamados", token, chamado);
        assertEquals(1, criado.get("usuarioId").asInt());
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
    }
}

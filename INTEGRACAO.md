# HEMEC · Histórico da integração do MVP

Este documento registra a validação de 02/12/2026. O ambiente persistente, os contratos e a validação final de 04/12/2026 estão no [README atual](README.md) e no [relatório da entrega](RELEASE_REPORT.md).

Entrega acadêmica de **04/12/2026**. Validação local realizada em **02/12/2026**, na branch `feature/integracao-mvp`. O fluxo validado começa no login, passa pelo equipamento e pelo chamado e termina na consulta da OS criada a partir da avaliação.

## Iniciar a apresentação

Pré-requisitos testados em Windows: JDK 21 e Node 24. O frontend declara Node ≥ 22.12. O repositório inclui o Maven Wrapper. A primeira instalação precisa de internet para obter as dependências.

No primeiro terminal PowerShell, a partir da raiz:

```powershell
cd HEMEC-BackEnd-MVP/MVP-HEMEC
.\mvnw.cmd verify
java -jar target/MVP-HEMEC-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
```

No segundo terminal, também a partir da raiz:

```powershell
cd Frontend
npm.cmd ci
npm.cmd run dev
```

Abra [o HEMEC local](http://localhost:5173). A conta fictícia do perfil **dev** usa o login **demo** e a senha **demo-hemec**. O backend atende em `127.0.0.1:8080`. No Linux/macOS, use `sh mvnw verify` e `npm` nos mesmos diretórios.

1. Entre no sistema. Com a carga inicial, a dashboard mostra zero chamados abertos, uma OS em execução, uma OS urgente pendente de conclusão e um equipamento inativo.
2. Acesse **Equipamentos**, busque **LAB-001**, abra a ficha e escolha **Abrir chamado**. Confira o equipamento já selecionado, descreva o problema e registre.
3. Use **Consultar chamado registrado**, selecione a urgência e clique em **Registrar avaliação**. A avaliação fica disponível para consulta ao recarregar.
4. Clique em **Criar OS** ao lado dessa avaliação. Abra a OS, confira o problema e siga o link de volta ao chamado. A dashboard reflete os novos registros ao retornar ou atualizar.

O perfil `dev` inicia H2 em memória com três equipamentos, um usuário e um chamado com avaliação e OS. Os registros da apresentação duram até o encerramento do processo Java. A chave de assinatura é gerada a cada inicialização. O seed usa as tabelas geradas pelo JPA no H2. O perfil `prod` continua usando MySQL e validação do esquema. A validação desta entrega usou exclusivamente H2.

## Diagnóstico e preservação

- A `main` local estava em `c0ea24a`, um commit à frente da referência então conhecida, com alterações em `Frontend/README.md` e `Frontend/src/App.jsx`. O primeiro commit da branch de trabalho, `51e907f`, preserva o conteúdo integral dessas duas edições.
- Após `git fetch origin`, a ponta de `origin/main` passou de `5296a58` para `adea5cb`. Os commits `1cdda5a` e `83fbad0` traziam fichas, relações entre páginas, atendimento técnico local e documentação. Foram incorporados à branch de trabalho, conciliando os dois conflitos com as edições locais.
- A ponta de `origin/BackEnd-MVP` passou de `ae65941` para `c4b9129`. O commit local `918b09f` incorporou fontes, testes, configuração, wrapper e `DB.sql` dessa revisão. O backend antigo em `origin/main:MVP-HEMEC`, arquivos de IDE e binários `target/` das branches remotas ficaram fora da importação. A aplicação Java desta entrega fica em `HEMEC-BackEnd-MVP/MVP-HEMEC`.
- O backend usa Spring Boot 4.1.1, JPA, autenticação de uma conta configurada e JWT HS256 com validade de uma hora. O controlador de chamados oferecia abertura e lista. A consulta individual existia para equipamentos e OS. Os services React forneciam dados de demonstração ou usavam armazenamento do navegador.

## Endpoints integrados

Os caminhos abaixo incluem o prefixo padrão `/api`. Os GETs e POSTs operacionais usam `Authorization: Bearer <token>`.

| Método e caminho | Uso e contrato |
| --- | --- |
| `POST /api/auth/login` | Envia `username`, `password`. Lê `accessToken`, `tokenType`, `expiresInSeconds`. |
| `GET /api/equipamentos`, `GET /api/equipamentos/{id}` | Inventário, busca, seleção e ficha. Exibe patrimônio, modelo, estado e referências de setor/fabricante quando presentes. |
| `POST /api/chamados` | Envia `id`, `descricao` (até 500 caracteres) e `equipamentoId`. O servidor determina o solicitante e preenche a abertura e o status. |
| `GET /api/chamados` | Lista, atividade recente, histórico do equipamento, vínculo da OS e detalhe por seleção do ID na coleção. |
| `GET /api/avaliacoes`, `POST /api/avaliacoes` | Consulta as avaliações vinculadas. A criação envia `id`, `chamadoId`, `nivelUrgencia` booleano. |
| `GET /api/ordens-servico`, `GET /api/ordens-servico/{id}` | Lista e ficha. Os adaptadores relacionam `chamadoId` e `avaliacaoId` aos registros correspondentes. |
| `POST /api/ordens-servico` | Envia `id`, `dataGeracao` como data/hora local, `status=PENDENTE`, `chamadoId` e `avaliacaoId`. Cada avaliação comporta uma OS pelo vínculo único do modelo. |

### Decisões de integração

- O modo padrão usa a API. O JWT fica em `sessionStorage` da aba, vinculado à URL base. A sessão sobrevive à recarga. O vencimento, o logout e o HTTP 401 encerram a sessão. O HTTP 403 apresenta o erro e mantém o login. O retorno preserva a rota interna solicitada.
- Para a conta única existente, `HEMEC_AUTH_USER_ID` associa o login configurado ao ID de um `Usuario`. O perfil dev já faz esse vínculo. O servidor compara o principal autenticado e o vínculo antes de abrir o chamado. O campo existente `abertoPor` passou a ser opcional. Clientes que o enviam devem informar o mesmo ID. Conta sem vínculo ou tentativa de atribuir outro solicitante recebe 403.
- Os contratos exigem IDs inteiros positivos nos POSTs. O cliente gera esses IDs e conserva o do chamado ao repetir o mesmo formulário. Em caso de falha, a tela oferece consulta para verificar se houve gravação. O JPA usa inserção para novos chamados, avaliações e OS. Colisões e conflitos de unicidade retornam 409. A criação de OS é uma ação separada, que pode ser retomada a partir de uma avaliação já salva.
- A dashboard conta chamados `ABERTO`, OS `EM_EXECUCAO`, OS urgentes em `PENDENTE` ou `EM_EXECUCAO` e equipamentos `INATIVO`. A urgência vem da avaliação vinculada. A criticidade do equipamento é outra grandeza. Equipamentos descartados e em manutenção têm filtros próprios.
- Nomes de setor e fabricante e número de série não vêm no DTO de equipamento. A lista usa o modelo como título, mostra IDs com rótulo quando disponíveis e identifica ausências. O setor histórico da abertura também não vem no DTO. A ficha mantém esse campo como “Não informado” para preservar o significado do histórico.
- O atendimento técnico anterior guarda técnico, setor, minutos, COI/COE e empresa da COE. A entidade Java `Manutencao` representa execução preventiva, corretiva ou preditiva, com campos próprios de checklist, reparo e testes finais. O modo demonstrativo preserva o formulário, a soma de horas e as chaves `hemec-requests-v1` e `hemec-attendances-v1`. A ficha de OS integrada informa essa limitação. A integração não grava em `/api/manutencoes`.

### Configuração do frontend

| Variável | Padrão | Efeito |
| --- | --- | --- |
| `VITE_API_BASE_URL` | `/api` | Base pública, incluindo o prefixo da API. Uma base relativa permite servir ambos na mesma origem. |
| `HEMEC_PROXY_TARGET` | `http://127.0.0.1:8080` | Destino Spring do proxy de desenvolvimento do Vite para `/api`. |
| `VITE_DATA_MODE` | API | O valor explícito `demo` seleciona o protótipo local. Erros do servidor no modo API são exibidos na tela. |

Defina as variáveis no terminal ou em `Frontend/.env.local` e reinicie o Vite. Para testar o protótipo, em outro terminal PowerShell:

```powershell
cd Frontend
$env:VITE_DATA_MODE = "demo"
npm.cmd run dev
```

O armazenamento local pertence à origem (incluindo a porta) do navegador. Para consultar registros antigos, use a origem em que foram criados. Em um build estático, a URL pública é definida durante o build. Servir `/api` na mesma origem exige encaminhamento no servidor que hospedar o frontend. O proxy usado em desenvolvimento dispensa alteração de CORS no Spring.

## Arquivos modificados

| Área | Arquivos da integração |
| --- | --- |
| Configuração e documentação | `INTEGRACAO.md`, `Frontend/README.md`, `Frontend/src/services/README.md`, `Frontend/package.json`, `Frontend/vite.config.js` |
| Serviços React em `Frontend/src/services/` | `api.js`, `adapters.js`, `displayOptions.js`, `equipmentService.js`, `requestService.js`, `workOrderService.js`, `evaluationService.js` |
| Hooks, rotas e filtros | `Frontend/src/App.jsx`, hooks `useEquipment.js`, `useRequests.js`, `useWorkOrders.js` e `utils/filterWorkOrders.js` |
| Páginas em `Frontend/src/pages/` | `AuthPage.jsx`, `EquipmentPage.jsx`, `EquipmentDetailPage.jsx`, `NewRequestPage.jsx`, `RequestsPage.jsx`, `RequestDetailPage.jsx`, `WorkOrdersPage.jsx`, `WorkOrderPage.jsx` |
| Componentes em `Frontend/src/components/` | `layout/OperationalLayout.jsx`, `dashboard/{DashboardIndicators,PriorityWorkOrders,RecentActivity}.jsx`, `requests/{RequestList,RequestEvaluation}.jsx`, `work-orders/WorkOrderList.jsx` |
| Backend, sobre a importação | Controllers `AuthController.java` e `ChamadoController.java`, `GlobalExceptionHandler.java`, modelos `Chamado.java`, `Avaliacao.java`, `OrdemServico.java` e `RegistroComIdAtribuido.java`, recursos `application.properties`, `application-dev.properties` e `dev/seed.sql` |
| Testes novos | `Frontend/tests/integration.test.js` e `HEMEC-BackEnd-MVP/MVP-HEMEC/src/test/java/com/example/mvphemec/IntegracaoHttpTest.java` |

O diff contra `918b09f` identifica os ajustes específicos da integração. O histórico anterior conserva o frontend remoto reconciliado e a origem dos arquivos Java. A integração reutiliza os componentes e estilos existentes, sem novas dependências de aplicação ou teste.

## Testes e resultados

| Verificação executada | Resultado |
| --- | --- |
| Frontend antes da integração | `npm.cmd run build` passou. O projeto ainda não tinha script de testes. |
| Backend importado, antes dos ajustes | `.\mvnw.cmd test` passou nos 25 testes existentes. |
| Instalação limpa do frontend | `npm.cmd ci` e build com o lockfile em uma cópia temporária passaram. |
| Protótipo histórico | Em cópia temporária de `hemec-react-prototipo-2semestre`, `npm ci` e `npm run build:standalone` passaram. O bundler emitiu avisos sobre a diretiva `use client` em `lucide-react`. |
| Frontend integrado | `npm.cmd test` passou nos 8 testes do cliente e dos adaptadores. `npm.cmd run build` gerou o bundle de produção. |
| Backend integrado | `.\mvnw.cmd verify` passou nos 28 testes, sem falhas, erros ou testes pulados. O wrapper gerou o JAR executável. |
| HTTP real com Spring e H2 | Três testes novos cobriram credenciais inválidas, acesso sem JWT, rejeição de outro solicitante, descrição inválida, equipamento inexistente, abertura concorrente com o mesmo ID, avaliação vinculada e unicidade da OS. |
| Chromium, React, proxy e Spring/H2 | Testados login inválido (401), login válido (200), filtro e ficha de equipamento, chamado (201), avaliação (201) e OS (201). O navegador recuperou avaliação e OS após recarregar. O link de origem abriu o chamado correto e a dashboard refletiu a nova OS urgente. |
| Sessão e indisponibilidade na interface | Respostas controladas 403, 401 e 503 na fronteira HTTP verificaram mensagem de permissão, retorno ao login, erro do inventário e recuperação por “Tentar novamente”. O temporizador também encerrou uma sessão com validade encurtada no navegador de teste. |
| Regressão de navegação e modo local | Chromium em 1366 × 850 e 390 × 844, menu móvel e inventário sem rolagem horizontal em 390 px. No modo demo, abertura com equipamento pré-selecionado e atendimento COE com empresa e 30 minutos persistiram. O fluxo demo fez zero chamadas a `/api`. |

Durante a validação, o primeiro reempacotamento concorrente com a execução do próprio JAR falhou no Windows ao tentar renomeá-lo. Os testes daquela execução passaram, mas o JAR em uso ficou impróprio para a verificação de navegador. A instância de teste foi encerrada, o pacote foi gerado novamente e o fluxo foi repetido com um arquivo de execução separado. Para recompilar durante uma apresentação, encerre antes o processo que usa o JAR de `target`.

## Pendências e próximas prioridades

1. **Compatibilizar JPA e MySQL antes de homologar em produção.** `DB.sql` usa três tabelas de manutenção, enquanto o JPA espera `MANUTENCAO`. O SQL grava estados com grafia própria e criticidade A/B/C. Entidades como `Equipamento`, `Chamado` e `OrdemServico` usam `@Enumerated(STRING)`, apesar da existência de conversores no projeto. É necessária uma migração acordada e validada em banco descartável compatível com MySQL. `DB.sql` foi analisado, sem execução em produção.
2. **Validar o modelo de atendimento e autorização com a equipe.** Definir persistência de horas, COI/COE, empresa, setor histórico, critérios de encerramento e papéis autorizados a avaliar ou gerar OS. A segurança atual autentica uma conta com configuração de ambiente. A API aceita operações de avaliação e OS de qualquer conta autenticada por esse mecanismo.
3. **Evoluir as consultas conforme o volume.** Há leituras de coleções completas para compor detalhes, histórico e indicadores. Priorizar detalhe de chamado por ID, filtros/paginação e campos de exibição de equipamento e solicitante em um contrato acordado. Registrar data/hora com fuso e IDs gerados no servidor são evoluções possíveis do contrato.

A entrega ficou local na branch de trabalho. A validação cobre o perfil H2 e o frontend servido pelo Vite.

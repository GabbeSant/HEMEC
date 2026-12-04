# HEMEC · Relatório da entrega acadêmica

**04/12/2026 · Branch `feature/integracao-mvp`.** O fluxo de cadastro de equipamento até o histórico de manutenção passou pelo navegador, pela API Java e pelos bancos H2 e MySQL. A apresentação usa o perfil `demo`, com H2 em arquivo e dados fictícios. A carga inicial contém três equipamentos e um chamado com avaliação e OS.

## Auditoria e correções

A auditoria partiu do commit `ca1b9a0`, com a árvore de trabalho limpa. Foram examinados os módulos React e Spring, rotas e serviços, entidades, repositórios, controladores, SQL, configurações, testes, documentação e arquivos de instalação. Na base inicial, os oito testes do frontend, o build Vite e os 28 testes Java já passavam. Faltava cobertura do cadastro e do atendimento técnico integrado.

| Prioridade | Problema encontrado | Resultado |
| --- | --- | --- |
| P0 | O cadastro existia na API, mas o operador não conseguia cadastrar um equipamento pela interface. | O inventário grava patrimônio, modelo, situação, criticidade e campos opcionais. Setores, tipos e fabricantes vêm da API. A ficha recupera os dados salvos. |
| P0 | A OS integrada terminava em consulta. O registro técnico COI/COE dependia do protótipo local. | A ficha grava manutenção preventiva, corretiva e preditiva por OS. O histórico mostra executor informado, setor, serviço, duração e campos específicos. COE exige empresa. A API vincula a gravação à conta autenticada. |
| P0 | O perfil usado para apresentar perdia as gravações ao encerrar o processo. O SQL fornecido divergia do JPA em tabelas, vínculos e valores de enumeração. | O perfil `demo` mantém o H2 em disco e carrega os exemplos uma vez. O esquema MySQL para instalações novas passou na validação do Hibernate e no fluxo completo de gravação. |
| P1 | Faltavam atualização de situação pela interface, consulta direta de chamado e setor histórico da abertura. | O operador atualiza chamado e OS pelas fichas. O chamado preserva o setor conhecido no momento da abertura. A OS usa esse vínculo para mostrar a origem. |
| P1 | IDs atribuídos pelo cliente podiam seguir o caminho de atualização do JPA em criações concorrentes. A edição da manutenção podia invalidar o tipo associado ao checklist. | Equipamento, manutenção e item de checklist passaram a usar a estratégia de inserção do projeto. A edição de tipo e a vinculação de itens coordenam o acesso ao registro. O teste concorrente verifica o estado final. |
| P1 | Um registro inicial com hora civil 09h no banco aparecia às 06h com a configuração MySQL anterior. | A leitura JDBC preserva o `LocalDateTime`. Os perfis H2 e MySQL devolveram `2026-12-01T09:00:00` para o chamado 1. |
| P1 | O README principal não permitia reproduzir a entrega. O navegador também requisitava um favicon ausente. | O README reúne instalação, apresentação, perfis e ensaio. O build inclui o ícone. A interface informa falha de conexão, preserva o formulário no conflito de patrimônio e permite nova tentativa. |

## Evidências de execução

Ambiente de validação Windows, Temurin 21.0.12.1, Node 24.22.0, npm 11.19.1, Vite 8.3.4, Chrome 158.0.8127.108 e MySQL 8.4.13. A compilação final usou uma exportação Git dos commits de implementação em diretório novo, com o cache Maven da máquina.

| Verificação | Evidência observada |
| --- | --- |
| Frontend limpo | `npm ci`, `npm test` e `npm run build` passaram. **11 testes aprovados**, zero falhas ou pulados. O Vite gerou `dist/index.html` e os recursos de produção. |
| Backend limpo | `mvnw.cmd verify` recompilou e empacotou o JAR executável. **31 testes aprovados**, zero falhas, erros ou pulados. A suíte inclui requisições HTTP em porta real com JWT e H2, conflitos, vínculos, validações e concorrência. |
| Chrome com H2 em memória | O teste versionado `npm run test:e2e` passou na prévia do build. Gerou CH-432073570 e OS-361752112. |
| Chrome com MySQL | O mesmo teste passou no perfil `prod` contra um MySQL local isolado iniciado a partir de uma base vazia. Gerou CH-643630199 e OS-2067391711. |
| Contratos HTTP reais | Login válido retornou 200. Equipamento, chamado, avaliação, OS e cada manutenção retornaram 201. Os dois PATCH de situação retornaram 200. Login incorreto retornou 401 e patrimônio duplicado retornou 409. Os testes Java também verificaram 400, 403 e 404. |
| Histórico e persistência | Em ambas as bases persistentes, o ensaio registrou 30 min de corretiva externa, 25 min de preventiva interna e 15 min de preditiva interna. Após reiniciar o Java e autenticar novamente, o H2 recuperou a OS-270374368 e o MySQL recuperou a OS-906515881 com **três registros e 70 minutos** cada. Uma consulta SQL independente confirmou os minutos por modalidade no MySQL. |
| Navegação e console | O navegador percorreu cadastro, ficha, chamado pré-selecionado, avaliação, OS, histórico de equipamento, dashboard e logout. A lista e a OS couberam em 390 px sem rolagem horizontal. Também foi verificada a OS em 1366 × 850. O percurso registrou zero exceções JavaScript e zero falhas inesperadas de rede. As mensagens HTTP de erro no console corresponderam aos testes intencionais de 401 e 409. |
| Falha e recuperação | Ao colocar o navegador offline, o inventário exibiu a falha. Ao restabelecer a rede, **Tentar novamente** recuperou os dados da API. O reinício do perfil local invalidou o JWT anterior. O login seguinte devolveu o operador à rota solicitada. |
| Proxy e origem | O frontend servido pelo Vite acessou `/api` na própria origem com JWT. As operações de leitura, POST e PATCH passaram sem erro de CORS. Na instância de apresentação, a porta 5173 retornou 200 e a API por esse mesmo endereço devolveu os três equipamentos, o chamado e a OS iniciais. |
| Protótipo histórico | Com `VITE_DATA_MODE=demo` explícito, um atendimento COE de 20 min sobreviveu à recarga e permaneceu isolado na sua OS. O navegador fez zero requisições a `/api` nesse cenário. |
| Credenciais | A revisão dos arquivos rastreados e a busca por chaves privadas e formatos conhecidos de tokens não identificaram segredos reais na versão entregue. O perfil MySQL recebe credenciais e chave JWT pelo ambiente. Arquivos de ambiente e do H2 estão ignorados. A conta pública de exemplo está identificada na documentação dos perfis locais. |

## Executar e repetir

Na raiz, abra dois terminais. No primeiro, entre em `HEMEC-BackEnd-MVP/MVP-HEMEC`, execute `.\mvnw.cmd verify` e depois `java -jar target/MVP-HEMEC-0.0.1-SNAPSHOT.jar --spring.profiles.active=demo`. No segundo, entre em `Frontend`, execute `npm.cmd ci`, `npm.cmd run build` e `npm.cmd run preview -- --host 127.0.0.1 --port 5173 --strictPort`. Acesse a porta 5173 com a conta fictícia **demo / demo-hemec**. O README inclui o roteiro para a banca, o ensaio automatizado em portas isoladas e a configuração do MySQL. [Instruções completas](README.md)

## Limitações e prioridades seguintes

- **Uso acadêmico.** A autenticação usa uma conta configurada. Papéis individuais, aprovação clínica de encerramento e critérios de liberação de equipamento precisam de definição institucional. As situações do chamado e da OS são decisões explícitas do operador.
- **Bases anteriores.** O SQL foi validado para instalação nova. Migrar uma base já populada com as três tabelas históricas de manutenção exige mapear os registros, estados e horários dessa instalação. Os testes utilizaram somente bancos de ensaio.
- **P2 · Escala.** A dashboard, os históricos e a lista de OS ainda combinam coleções no cliente. Paginação e consultas agregadas ficam para uma etapa com volumes representativos.
- **P2 · Abrangência.** A interface registra o resultado do checklist preventivo. A gestão de itens individuais está disponível na API. A validação visual cobriu Chrome desktop e viewport móvel emulado. Outros navegadores, dispositivos físicos e leitor de tela ficaram fora do ensaio.
- **Dados locais anteriores.** O protótipo preserva os registros do navegador no seu modo explícito. A apresentação integrada usa o banco da API. A migração do armazenamento histórico do navegador fica pendente.
- **Execução local.** A validação usou Windows e serviços locais. Hospedagem pública, TLS, testes de carga e operação hospitalar ficaram fora desta entrega.

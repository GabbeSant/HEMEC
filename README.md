# HEMEC

[![CI](https://github.com/GabbeSant/HEMEC/actions/workflows/ci.yml/badge.svg?branch=feature%2Fdocker-entrega)](https://github.com/GabbeSant/HEMEC/actions/workflows/ci.yml?query=branch%3Afeature%2Fdocker-entrega)

Sistema acadêmico de gestão da manutenção de equipamentos médico-hospitalares. O fluxo liga o patrimônio ao chamado, à avaliação de urgência, à ordem de serviço (OS) e ao histórico técnico. A interface usa React e Vite. A API usa Java, Spring Boot e JPA.

## Apresentar com Docker

Com o Docker em execução no modo de containers Linux, o Docker Compose instalado e a porta local 8080 livre, execute na raiz do repositório. O primeiro build baixa as imagens e dependências, testa o projeto e gera o JAR e o bundle React.

```sh
docker compose config
docker compose up --build -d
docker compose ps
```

Quando `backend` aparecer como `healthy` e `frontend` estiver em execução, entre com o usuário **demo** e a senha **demo-hemec**. A conta e os registros são fictícios. Siga o roteiro para a banca abaixo. [Abrir a demonstração](http://localhost:8080)

O Nginx serve a interface e encaminha as requisições `/api/` ao Spring pela rede interna do Compose. Apenas o Nginx publica uma porta no computador. O backend usa o perfil `dev`, com `SERVER_ADDRESS=0.0.0.0` dentro do container. A configuração de demonstração já está incluída nas imagens.

**Os registros desta opção duram enquanto o processo Java estiver em execução.** O H2 está em memória. Reiniciar o backend restaura os três equipamentos e o chamado com avaliação e OS da carga inicial, descarta os registros adicionados e exige um novo login. Para guardar o histórico entre apresentações, use a execução convencional com o perfil `demo`, descrita a seguir.

```sh
docker compose logs --tail=60 backend frontend
docker compose down
docker compose up -d
```

Para repetir o ensaio automatizado no Chrome contra os containers, use o PowerShell na raiz. O teste cria registros identificados por `ENSAIO-`.

```powershell
cd Frontend
npm.cmd ci
$env:HEMEC_E2E_URL = "http://localhost:8080"
npm.cmd run test:e2e
```

## Executar a apresentação sem Docker

Use o JDK 21 e o Node.js 22.12 ou superior com npm. A entrega foi testada no Windows com JDK 21 e Node 24. A primeira instalação precisa de acesso aos repositórios do Maven e do npm.

**Terminal 1 · API e banco.** Abra o PowerShell na raiz do repositório.

```powershell
cd HEMEC-BackEnd-MVP/MVP-HEMEC
.\mvnw.cmd verify
java -jar target/MVP-HEMEC-0.0.1-SNAPSHOT.jar --spring.profiles.active=demo
```

**Terminal 2 · interface.** Abra outro PowerShell na raiz.

```powershell
cd Frontend
npm.cmd ci
npm.cmd test
npm.cmd run build
npm.cmd run preview -- --host 127.0.0.1 --port 5173 --strictPort
```

Abra a aplicação e entre com **demo** e **demo-hemec**. Essa conta e os registros `LAB-001`, `LAB-002` e `LAB-003` são fictícios. O acesso também inclui um chamado já avaliado com a OS 1. [Abrir o HEMEC local](http://127.0.0.1:5173)

O perfil `demo` cria o banco H2 em `data/hemec.mv.db`, relativo ao diretório de execução do Java. A carga inicial acontece uma vez. Encerre os dois terminais com Ctrl+C e use o mesmo diretório ao reiniciar para recuperar o histórico. A assinatura JWT local muda a cada inicialização e o operador entra novamente. Para começar outra apresentação em um banco separado, use outro nome de arquivo.

```powershell
java -jar target/MVP-HEMEC-0.0.1-SNAPSHOT.jar --spring.profiles.active=demo --spring.datasource.url=jdbc:h2:file:./data/turma-b
```

No Linux/macOS, nos mesmos diretórios, use `sh mvnw verify` e `npm` no lugar dos comandos `.cmd`. Durante o desenvolvimento, `npm run dev` serve a interface com atualização automática. O Vite encaminha `/api` para `http://127.0.0.1:8080` tanto no desenvolvimento quanto na prévia local do build.

## Roteiro para a banca

1. Entre em **Equipamentos → Cadastrar equipamento**. Informe um patrimônio novo, modelo, situação e criticidade. Vincule o setor **Laboratório didático**. Após salvar, abra **Consultar ficha**.
2. Na ficha, clique em **Abrir chamado**. Confira o equipamento selecionado, descreva o problema, registre e abra **Consultar chamado registrado**.
3. No chamado, selecione a urgência e registre a avaliação. Clique em **Criar OS** e no link da OS criada. A ficha mostra o problema de origem, o setor da abertura e a urgência.
4. Selecione **Em execução** na OS e confirme em **Atualizar situação**. Em **Registrar atendimento**, escolha a modalidade e informe técnico, setor, data, serviço e tempo trabalhado. A corretiva exige resultado e testes finais. A preventiva exige o estado da substituição e do checklist. O atendimento externo (COE) exige a empresa.
5. Recarregue a página. Confira os registros e o total de minutos. Use o link do chamado e o histórico na ficha do equipamento para percorrer os vínculos. A dashboard reflete as situações gravadas.

A situação do chamado e a da OS são atualizadas pelo operador nas respectivas fichas. O registro técnico mantém a situação vigente. A aplicação contabiliza o tempo de trabalho informado por atendimento.

## Testes

A integração contínua roda em Ubuntu a cada push e pull request. Os Dockerfiles executam os testes e compilam o frontend e o backend. O Compose inicia essas mesmas imagens, e o workflow verifica a página React, o login JWT e a consulta ao inventário pelo Nginx antes de encerrar os serviços.

O Maven Wrapper compila, executa a suíte Java e empacota o JAR. `npm test` executa os testes do cliente e dos contratos HTTP. Para o ensaio em navegador, instale o Google Chrome e use a mesma interface com uma API de ensaio no perfil **dev**. Esse perfil inclui os exemplos em H2 em memória. Cada ensaio cria um patrimônio identificado por `ENSAIO-` e os respectivos registros.

Por exemplo, para executar em paralelo à apresentação, use portas dedicadas. Em um terminal no diretório do backend, execute o primeiro comando. Em outro terminal em `Frontend`, configure o destino e inicie a prévia. Em um terceiro, também em `Frontend`, execute o teste.

```powershell
# Backend de ensaio
java -jar target/MVP-HEMEC-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev --server.port=8081
```

```powershell
# Interface de ensaio, após npm ci e npm run build
$env:HEMEC_PROXY_TARGET = "http://127.0.0.1:8081"
npm.cmd run preview -- --host 127.0.0.1 --port 5174 --strictPort
```

```powershell
# Ensaio automatizado contra essa interface
$env:HEMEC_E2E_URL = "http://127.0.0.1:5174"
npm.cmd run test:e2e
```

O ensaio usa Playwright com o Chrome instalado e cobre login, duplicidade de patrimônio, cadastro, chamado, avaliação, OS, as três modalidades de manutenção, recarga, navegação móvel e saída. Os resultados obtidos em 04/12/2026 e as limitações estão no [relatório da entrega](RELEASE_REPORT.md).

## MySQL e configuração

O perfil `prod` usa MySQL e valida o esquema na inicialização. O [DB.sql](DB.sql) destina-se a **uma base nova e vazia**. Para uma instalação nova, crie um schema com `utf8mb4` e execute `SOURCE DB.sql` no cliente MySQL aberto a partir da raiz, com o schema selecionado. A carga acadêmica é opcional e pode ser importada **uma vez** em um banco de ensaio vazio, após o esquema, com `SOURCE HEMEC-BackEnd-MVP/MVP-HEMEC/src/main/resources/dev/seed.sql`.

| Variável do backend | Valor esperado no perfil `prod` |
| --- | --- |
| `HEMEC_DB_URL` | URL JDBC da base. Exemplo local `jdbc:mysql://127.0.0.1:3306/hemec` |
| `HEMEC_DB_USERNAME`, `HEMEC_DB_PASSWORD` | Credenciais do usuário MySQL provisionado para a aplicação |
| `HEMEC_AUTH_USERNAME`, `HEMEC_AUTH_PASSWORD_HASH` | Login da conta e hash BCrypt da senha |
| `HEMEC_AUTH_USER_ID` | ID existente em `usuario` associado à conta que registra chamados e manutenções. O exemplo acadêmico usa 1 |
| `HEMEC_JWT_SECRET` | Segredo aleatório privado de pelo menos 32 bytes, mantido entre reinícios |
| `HEMEC_AUTH_ROLE` | Escopo incluído no token. O padrão é `ADMIN`. O MVP usa uma conta configurada |

Forneça esses valores ao processo Java pelo ambiente. Com o schema e o usuário cadastrados, execute `java -jar target/MVP-HEMEC-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod`. A API requer um JWT Bearer nas rotas operacionais. O login é `POST /api/auth/login` com os campos `username` e `password`. As credenciais reais pertencem ao ambiente do servidor.

| Opção do frontend | Uso |
| --- | --- |
| `VITE_API_BASE_URL` | Base pública da API no momento do build. O padrão é `/api` |
| `HEMEC_PROXY_TARGET` | Destino do proxy Vite. Reinicie o Vite após alterar |
| `VITE_DATA_MODE=demo` | Ativa o protótipo histórico, com inventário fictício e registros no navegador. Para a apresentação integrada, deixe a variável ausente ao desenvolver ou compilar |

Uma hospedagem estática de `Frontend/dist` precisa encaminhar `/api` ao Spring na mesma origem. Em caso de falha de conexão local, verifique as portas, o destino do proxy e o perfil informado ao Java. No Windows, encerre o processo que usa o JAR de `target` antes de reempacotar nesse diretório.

## Equipe

Arthur Reis de Oliveira · Bruno Gomes Santana · Gabriel Santoni Espindola · Elias Martins de Almeida.

<div align="center">

# HEMEC

**Gestão da manutenção de equipamentos médico-hospitalares**

Do patrimônio ao histórico técnico, acompanhe chamados, avaliações e ordens de serviço em um só lugar.

[![CI da main](https://github.com/GabbeSant/HEMEC/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/GabbeSant/HEMEC/actions/workflows/ci.yml?query=branch%3Amain)
![React](https://img.shields.io/badge/React-19-0f1b65?style=flat)
![Java](https://img.shields.io/badge/Java-21-0f1b65?style=flat)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4-0f1b65?style=flat)
![Docker Compose](https://img.shields.io/badge/Docker-Compose-0f1b65?style=flat)

</div>

![Painel do HEMEC com indicadores, ordens que requerem atenção e atividade recente](docs/telas/dashboard.png)

## O projeto

Quando o inventário, o relato de falha e o registro do reparo ficam separados, a equipe precisa reconstruir o histórico para responder a perguntas simples. Qual equipamento apresentou a falha? Quem abriu o chamado? Que serviço foi executado e quanto tempo consumiu?

O HEMEC é um projeto acadêmico que reúne esses registros pelo número de patrimônio. Da ficha do equipamento, o operador abre um chamado com o item já selecionado. Uma avaliação registra a urgência e dá origem à OS, onde ficam os atendimentos e o tempo trabalhado.

## Quick start com Docker Compose

Com o Docker em modo de containers Linux e a porta 8080 livre, execute na raiz do repositório:

```sh
docker compose up --build -d
docker compose ps
```

Quando o backend estiver `healthy`, entre com o usuário **`demo`** e a senha **`demo-hemec`**. A carga fictícia inclui três equipamentos e uma OS em execução. [Abrir o HEMEC](http://localhost:8080)

Para encerrar, execute `docker compose down`. **O Compose usa H2 em memória.** Reiniciar o backend restaura os exemplos e descarta os registros criados na sessão. Para conservar os dados entre apresentações, consulte o [perfil com H2 em arquivo](docs/SETUP.md#executar-a-apresentação-sem-docker).

## Percurso pela aplicação

### Inventário e ficha do equipamento

Cadastre o patrimônio, modelo, situação e criticidade. A busca e os filtros ajudam a localizar o equipamento, consultar chamados e ordens anteriores ou registrar uma nova falha.

![Inventário com os equipamentos da unidade acadêmica, filtros e acesso às fichas](docs/telas/inventario.png)

### Chamado e avaliação de urgência

O chamado registra problema, solicitante, equipamento e setor de abertura quando disponível. O operador acompanha a situação, registra a avaliação e consulta a OS vinculada.

![Ficha do chamado de falha no alarme de teste, com o equipamento, o problema e a avaliação](docs/telas/chamado.png)

### Ordem de serviço e histórico técnico

A ficha da OS reúne o problema de origem e os atendimentos preventivos, corretivos ou preditivos. Cada atendimento informa técnico, setor, data, serviço e duração. A manutenção externa (COE) também identifica a empresa. O histórico soma os minutos informados, e o operador atualiza a situação da OS.

![Ordem de serviço da bomba de treinamento com situação, urgência e link para o chamado de origem](docs/telas/ordem-servico.png)

As capturas mostram a aplicação em execução com a carga de demonstração.

## Arquitetura da demonstração

```mermaid
flowchart LR
    U["Navegador"] -->|"localhost:8080"| N["Nginx"]
    N -->|"Entrega o build React"| U
    N -->|"/api · proxy HTTP"| A["Spring Boot"]
    A -->|"JPA"| D[("H2 em memória")]
```

| Responsabilidade | Tecnologia |
| --- | --- |
| Interface e build | React, JavaScript, CSS e Vite com Node.js 24 no Docker |
| API e autenticação | Java 21, Spring Boot, Spring Security e JWT Bearer |
| Persistência | Spring Data JPA e Hibernate. H2 nos perfis de demonstração e MySQL no perfil `prod` |
| Execução | Nginx para os arquivos estáticos e o proxy da API. Docker Compose para os dois serviços |
| Verificação | Testes Java com Maven Wrapper, testes do cliente com Node.js e ensaio de navegador com Playwright e Chrome |

## Integração contínua

A cada push e pull request, o GitHub Actions valida o Compose em Ubuntu e usa os Dockerfiles para executar os testes e compilar a aplicação. Em seguida, inicia as imagens, aguarda o healthcheck, solicita a página React e verifica pelo Nginx a rejeição da consulta anônima, o login JWT e o acesso autenticado ao inventário. Em caso de falha, o workflow exibe os logs. [Workflow de CI](.github/workflows/ci.yml)

## Estrutura do repositório

```text
Frontend/                       Interface React, testes e configuração do Nginx
HEMEC-BackEnd-MVP/MVP-HEMEC/     API Spring utilizada na entrega e testes Java
MVP-HEMEC/                      Versão histórica do backend
.github/workflows/ci.yml        Integração contínua
compose.yaml                    Ambiente de demonstração
DB.sql                          Esquema para uma instalação MySQL nova
docs/                           Guia de execução e capturas da aplicação
```

## Documentação complementar

- Instalação com e sem Docker, perfis de banco, configuração de ambiente, testes e roteiro para a banca. [Guia de execução](docs/SETUP.md)
- Funcionalidades verificadas, evidências de execução e limitações da entrega acadêmica. [Relatório da entrega](RELEASE_REPORT.md)
- Contratos e decisões da etapa de integração entre o frontend e a API. [Histórico de integração](INTEGRACAO.md)

## Equipe

Arthur Reis de Oliveira · Bruno Gomes Santana · Gabriel Santoni Espindola · Elias Martins de Almeida

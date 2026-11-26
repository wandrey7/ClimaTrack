# ClimaTrack

Sistema de gestão para técnicos autônomos de ar-condicionado, feito para dar **previsibilidade de
receita por meio da manutenção preventiva**. O técnico cadastra clientes e equipamentos, o sistema
calcula quando cada aparelho deve ser atendido e monta uma **fila de contato diária** com os
equipamentos vencidos e a vencer — evitando que o cliente chame a concorrência quando o aparelho
quebra.

Trabalho da disciplina de Programação Orientada a Objetos (ADS), com foco em abstração, herança,
polimorfismo, encapsulamento e arquitetura hexagonal pragmática.

## Stack

- Java 21, Spring Boot 3.4 (Maven)
- Spring Web + Thymeleaf + Bootstrap 5 (CDN), HTMX não usado
- Spring Data JPA + PostgreSQL
- Spring Security (login por formulário, BCrypt, CSRF)
- Bean Validation, Flyway, Docker Compose
- Testes: JUnit 5, AssertJ, ArchUnit, MockMvc e H2 em modo PostgreSQL

## Como rodar

Pré-requisitos: Java 21, Docker e Docker Compose.

```bash
# 1. Banco de desenvolvimento
docker compose up -d

# 2. Aplicação (perfil dev por padrão)
./mvnw spring-boot:run
```

Acesse <http://localhost:8080> e entre com o usuário de demonstração:

| E-mail | Senha |
|--------|-------|
| `tecnico@climatrack.com` | `climatrack123` |

O Postgres é exposto na porta **5433** do host por padrão, para não conflitar com outros Postgres
locais (a 5432 é a convenção, mas costuma estar ocupada). Se quiser usar a 5432:

```bash
POSTGRES_PORT=5432 docker compose up -d
POSTGRES_PORT=5432 ./mvnw spring-boot:run
```

O primeiro start com o banco vazio executa as migrations do Flyway e o **seed de demonstração**
(`DevSeedConfig`, perfil `dev`): 1 técnico, 15 clientes e 19 equipamentos dos três tipos, com datas
variadas para a fila já ter vencidos, itens a vencer e itens em dia.

### Testes

```bash
./mvnw test
```

Cobrem domínio (por subclasse e bordas de data), serviços de aplicação com fakes das portas de saída
(sem Spring), regras de arquitetura (ArchUnit) e integração com segurança + H2/Flyway (isolamento
entre técnicos, CSRF e login real).

## Funcionalidades do MVP

1. Cadastro de clientes (nome, telefone/WhatsApp, endereço) e equipamentos vinculados.
2. Cálculo automático da próxima manutenção de cada equipamento.
3. Fila de contato "Hoje": vencidos e a vencer nos próximos N dias (padrão 15, configurável e
   ajustável na tela), ordenada por urgência, com botão **Contatar** que abre o `wa.me` com mensagem
   pronta citando cliente e equipamento (sem integração com a API do WhatsApp).
4. Checklists dinâmicos definidos pelo tipo de equipamento.
5. Execução de serviço: checklist, valor, observações e finalização.
6. Histórico consolidado, garantia calculada na finalização e reinício do ciclo de manutenção.
7. Login/logout e isolamento total: cada técnico só enxerga os próprios dados.

Dashboard com vencidas, a vencer e serviços finalizados no mês.

## Diagrama de classes (domínio)

```mermaid
classDiagram
    class Tecnico {
        +Long id
        +String nome
        +String email
        +String senhaHash
    }

    class Cliente {
        +String nome
        +String telefone
        +String endereco
        +telefoneParaWhatsapp() String
    }

    class Equipamento {
        <<abstract>>
        +periodicidade() Period
        +checklist() List~ItemChecklist~
        +tipo() TipoEquipamento
        +proximaManutencao() LocalDate
        +estaVencido(LocalDate) boolean
        +diasParaVencer(LocalDate) long
        +registrarManutencao(LocalDate)
    }

    class Split {
        periodicidade() 6 meses
    }
    class Cassete {
        periodicidade() 4 meses
    }
    class PisoTeto {
        periodicidade() 3 meses
    }

    class ItemChecklist {
        +String descricao
        +boolean executado
    }

    class Servico {
        +LocalDate dataServico
        +BigDecimal valor
        +String observacoes
        +garantia
        +garantiaVigenteEm(LocalDate) boolean
        +quantidadeItensExecutados() long
    }

    class Garantia {
        <<embeddable>>
        +LocalDate inicio
        +LocalDate fim
        +vigenteEm(LocalDate) boolean
    }

    Tecnico "1" --> "*" Cliente
    Cliente "1" --> "*" Equipamento
    Equipamento <|-- Split
    Equipamento <|-- Cassete
    Equipamento <|-- PisoTeto
    Servico "*" --> "1" Equipamento
    Servico "*" --> "1" Tecnico
    Servico *-- "*" ItemChecklist
    Servico *-- "1" Garantia
```

## Arquitetura hexagonal (ports & adapters)

```mermaid
flowchart LR
    U[Usuário/Técnico] --> W[adapter.in.web<br/>Controllers + Thymeleaf]
    W --> PI[application.port.in<br/>*UseCase]
    PI --> S[application.service<br/>orquestração]
    S --> PO[application.port.out<br/>*RepositoryPort]
    PO --> P[adapter.out.persistence<br/>Adapters + JPA]
    P --> DB[(PostgreSQL)]
    S --> D[domain.model<br/>regras de negócio]
    C[config<br/>Security, Clock, seed] -.-> W
    C -.-> P
    C -.-> S
```

Fluxo da fila de contato: `FilaContatoController` → `ConsultarFilaContatoUseCase` →
`FilaContatoService` → `EquipamentoRepositoryPort` → o **domínio** decide quem está vencido e há
quantos dias; o service apenas filtra e ordena.

Regras de dependência verificadas por `ArquiteturaTest` em todo `./mvnw test`:

- `domain` não usa Spring, nem `application`, `adapter` ou `config` (só Java + `jakarta.persistence`).
- `application` não depende de `adapter` nem de `config`.
- `adapter.in` não depende de `adapter.out`.
- Controllers não dependem dos `*Service` concretos, só das interfaces `*UseCase`.

### Estrutura de pastas

```
src/main/java/br/com/climatrack
├── domain/model, domain/exception
├── application/port/in, application/port/out, application/service
├── adapter/in/web (+ form), adapter/out/persistence (+ repository)
├── config (SecurityConfig, BeanConfig, DevSeedConfig)
└── ClimaTrackApplication.java
```

## Onde cada pilar de POO aparece

A regra que guia o domínio: **o que muda por tipo de equipamento fica dentro do tipo; o resto do
sistema conversa só com `Equipamento`**. Cada pilar sustenta uma parte dessa regra.

### Abstração — um contrato para três tipos

`Equipamento` (`domain/model/Equipamento.java`) é abstrata e declara o que todo equipamento sabe
responder:

```java
public abstract Period periodicidade();
public abstract List<ItemChecklist> checklist();
public abstract TipoEquipamento tipo();
```

Services, controllers e templates trabalham com `Equipamento`; nenhum código de produção fora de
`domain` importa `Split`, `Cassete` ou `PisoTeto` para tratar um equipamento. Trocar a regra de um
tipo não muda assinatura nenhuma fora do domínio.

### Herança — o que é comum fica na base

`Split`, `Cassete` e `PisoTeto` estendem `Equipamento` e sobrescrevem apenas o que muda: o intervalo
(`Period.ofMonths(6/4/3)`) e a lista de verificação. Tudo o que é igual — marca, modelo, BTUs, local,
datas, cliente e a validação de manutenção — fica na classe base, escrito uma vez só.

As três são persistidas na mesma tabela (`@Inheritance(SINGLE_TABLE)` + `@DiscriminatorColumn`), e a
coluna `tipo_equipamento` guarda `SPLIT`, `CASSETE` ou `PISO_TETO`. Como nenhum tipo tem atributo
próprio, tabelas separadas só criariam joins sem benefício.

### Polimorfismo — quem chama não pergunta o tipo

Não existe `instanceof`/`switch` por tipo em `application` nem em `adapter`: a chamada é sempre na
abstração, e o Java executa a implementação do objeto real.

- **Fila:** `FilaContatoService` chama `equipamento.diasParaVencer(hoje)` e `estaVencido(hoje)`.
  Esses métodos vivem em `Equipamento` e chegam a `periodicidade()` via `proximaManutencao()`. A fila
  não sabe (nem precisa saber) que um Split vence em 6 meses e um Piso-teto em 3.
- **Execução:** `Servico.registrar(...)` chama `equipamento.checklist()` para copiar o checklist do
  tipo para o serviço, marcando o que foi executado. `ServicoController` usa o mesmo método para
  montar o formulário.
- **Histórico:** não recalcula nada em tempo de leitura — mostra o snapshot gravado em
  `Servico.itensChecklist` no momento da execução. Assim, o que foi feito continua registrado mesmo
  se o checklist do tipo mudar depois.
- **Criação:** `TipoEquipamento.doCodigo(codigo).novoEquipamento()` devolve a subclasse certa (o enum
  guarda um `Supplier<Equipamento>`), então `EquipamentoService` também não tem `if` por tipo.

### Encapsulamento — o dado e a regra andam juntos

As entidades não expõem setters públicos: o estado só muda por métodos que validam a regra.

- `Cliente.atualizarDados(...)` valida nome/telefone e normaliza os textos; `adicionarEquipamento`
  mantém os dois lados da relação consistentes (`vincularCliente` é package-private, visível só no
  domínio).
- `Equipamento.atualizarDados(...)` recusa instalação no futuro ou posterior à última manutenção;
  `registrarManutencao(...)` recusa data anterior à instalação.
- `Garantia` é um objeto de valor (`@Embeddable`): nasce por `aPartirDe(data, dias)` e responde
  `vigenteEm(hoje)`; ninguém altera `inicio`/`fim` de fora.
- `ItemChecklist.comExecucao(...)` devolve uma nova instância em vez de alterar a existente, então o
  template do checklist do equipamento não é contaminado pelo serviço recém-registrado.

O resultado prático: controller e template só orquestram e exibem; cálculo de vencimento, garantia e
validação ficam no domínio, testáveis sem Spring.

## Decisões de arquitetura

1. **Hexagonal pragmática, com JPA direto nas entidades de domínio.** Não existem entidades de
   persistência separadas nem mappers. O ganho é muito menos código e nenhum mapeamento duplicado; o
   trade-off aceito é o domínio conhecer `jakarta.persistence`. As regras de negócio continuam nas
   entidades e o acesso ao mundo externo continua por portas — as dependências proibidas são
   verificadas pelo ArchUnit.
2. **Garantia como `@Embeddable` dentro de `Servico`** (`garantia_inicio`/`garantia_fim`), em vez de
   uma tabela própria: é um objeto de valor de um único serviço, então uma tabela extra não traria
   benefício. O prazo é fixo e configurável em `app.garantia.dias` (padrão 90), contado a partir da
   data de finalização; `Garantia.vigenteEm(hoje)` considera o último dia válido.
3. **Serviço é criado já finalizado.** A tela de execução reúne checklist, valor e observações e
   grava o serviço finalizado em uma transação, junto com o reinício do ciclo (`ultima_manutencao`) do
   equipamento. Isso evita um estado "em andamento" que o MVP não precisa (e que a fase 1 não pede).
4. **Prazo de manutenção por tipo**: Split 6 meses (residencial), Cassete 4 meses (comercial/uso
   intenso) e Piso-teto 3 meses (ambientes grandes com operação contínua). É uma decisão de domínio,
   não de tela.
5. **Sem manutenção anterior, o ciclo começa na data de instalação** (`baseDoCiclo()`), inclusive nos
   casos de fim de mês (ex.: 31/08 + 6 meses = 28/02, regra do `java.time`).
6. **Fila sem job agendado**: a lista é calculada a cada acesso com `LocalDate` de um `Clock` injetado.
   A janela padrão fica em `app.fila.janela-dias` (15) e pode ser alterada na própria tela.
7. **Escopo por técnico no repositório**: toda consulta filtra por `tecnico_id` (via cliente no caso de
   equipamentos). Acesso a registro de outro técnico responde **404**, sem revelar existência.
8. **Seed só em `dev`** e só quando a carteira do técnico demo está vazia, para não duplicar dados.
9. **Mensagem de WhatsApp montada a partir do domínio** (`Equipamento.mensagemContato`) e codificada
   no controller; nenhuma integração com a API do WhatsApp, conforme o escopo.
10. **HTMX não entrou**: as telas renderizadas no servidor resolvem o fluxo com formulários e PRG.
11. **Configuração sem vazar para `application`**: `BeanConfig` fornece o `Clock`; os valores
    `app.garantia.dias` e `app.fila.janela-dias` são lidos com `@Value` nos próprios services (e o
    padrão da janela também é exibido nas telas), evitando que a camada `application` importe
    `config` — regra garantida pelo ArchUnit.

## Decisões de escopo

- Edição de equipamento não altera o tipo (a subclasse) nem o cliente; para trocar, cadastre outro
  equipamento. Isso mantém o modelo de herança simples e evita migrar histórico entre tipos.
- Excluir cliente exige que ele não tenha equipamentos; excluir equipamento exige que não tenha
  serviços no histórico.
- Login por e-mail; o principal do Spring Security carrega o id do técnico, então os controllers não
  consultam o banco só para descobrir quem está logado.

## Fase 2 (fora do escopo)

Mensagens automáticas de WhatsApp, orçamentos em PDF, acesso multi-técnicos e assinatura digital.

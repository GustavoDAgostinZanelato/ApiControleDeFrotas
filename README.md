# API de Controle de Frotas

> API REST para uma empresa de logística gerenciar sua frota: veículos, motoristas e as viagens realizadas.

Projeto final da disciplina de Backend, Engenharia de Software.

## Tema

**Logística e Transporte**

## Integrantes

| Nome                       | Papel                                       |
|----------------------------|---------------------------------------------|
| Gustavo D'Agostin Zanelato | Desenvolvedor (projeto individual) |

## Problema e domínio

Uma empresa de logística precisa saber quais veículos possui, quais motoristas estão habilitados e quais viagens estão agendadas, em andamento ou concluídas. Sem esse controle, é comum alocar um veículo ou motorista em duas viagens ao mesmo tempo, ou designar um motorista sem a habilitação adequada.

A API centraliza esses dados e expõe operações REST para cadastrar, consultar, atualizar e remover cada recurso.

## Tecnologias

- Java 17
- Spring Boot 4.1.1
  - Spring Web MVC (API REST)
  - Spring Data JPA (persistência)
  - Bean Validation (validação de entrada)
- PostgreSQL (banco relacional; H2 em memória apenas nos testes)
- Swagger UI (springdoc-openapi) em `/swagger-ui.html`
- Maven (via Maven Wrapper, não precisa instalar)

## Entidades

| Entidade | Descrição | Campos principais |
|---|---|---|
| `Veiculo` | Veículo da frota | placa (única), modelo, ano de fabricação, capacidade (kg), status, data de cadastro |
| `Motorista` | Motorista da empresa | nome, CPF (único), CNH (única), categoria da CNH, validade da CNH, ativo, data de cadastro |
| `Rota` | Trajeto cadastrado entre dois pontos, reutilizável por várias viagens | origem, destino, distância (km), duração estimada (h), ativa |
| `Viagem` | Execução de uma rota por um motorista com um veículo | carga (kg), data de saída, data de chegada prevista, data de chegada, status, rota, veículo, motorista |

Relacionamentos:

- `Veiculo` 1:N `Viagem`: um veículo realiza várias viagens.
- `Motorista` 1:N `Viagem`: um motorista realiza várias viagens.
- `Rota` 1:N `Viagem`: uma rota pode ser percorrida em várias viagens.

A combinação origem + destino identifica uma rota (não pode haver duas iguais).

Os ids de todas as entidades são numéricos e gerados automaticamente pelo banco (autoincremento); nunca são enviados nos `POST`.

Observação sobre as datas da `Viagem`: `dataChegadaPrevista` é informada no agendamento, antes da jornada começar. `dataChegada` é a chegada real e só é preenchida quando a viagem é concluída (fica vazia até lá).

Enums:

- `StatusVeiculo`: `DISPONIVEL`, `EM_VIAGEM`, `EM_MANUTENCAO`, `INATIVO`
- `StatusViagem`: `AGENDADA`, `EM_ANDAMENTO`, `CONCLUIDA`, `CANCELADA`
- `CategoriaCnh`: `B`, `C`, `D`, `E`

### Diagrama UML

```mermaid
classDiagram
    class Veiculo {
        Long id
        String placa
        String modelo
        Integer anoFabricacao
        Double capacidadeKg
        StatusVeiculo status
        LocalDate dataCadastro
    }
    class Motorista {
        Long id
        String nome
        String cpf
        String cnh
        CategoriaCnh categoriaCnh
        LocalDate validadeCnh
        Boolean ativo
        LocalDate dataCadastro
    }
    class Rota {
        Long id
        String origem
        String destino
        Double distanciaKm
        Double duracaoEstimadaHoras
        Boolean ativa
    }
    class Viagem {
        Long id
        Double cargaKg
        LocalDateTime dataSaida
        LocalDateTime dataChegadaPrevista
        LocalDateTime dataChegada
        StatusViagem status
    }
    class StatusVeiculo {
        <<enumeration>>
        DISPONIVEL
        EM_VIAGEM
        EM_MANUTENCAO
        INATIVO
    }
    class StatusViagem {
        <<enumeration>>
        AGENDADA
        EM_ANDAMENTO
        CONCLUIDA
        CANCELADA
    }
    class CategoriaCnh {
        <<enumeration>>
        B
        C
        D
        E
    }
    Veiculo "1" --> "0..*" Viagem : realiza
    Motorista "1" --> "0..*" Viagem : conduz
    Rota "1" --> "0..*" Viagem : percorrida em
    Veiculo --> StatusVeiculo
    Viagem --> StatusViagem
    Motorista --> CategoriaCnh
```

### Regras de negócio da API base

| Situação | Código HTTP |
|---|---|
| Placa, CPF ou CNH já cadastrados | 409 |
| Rota com a mesma origem e destino já cadastrada | 409 |
| Excluir rota, veículo ou motorista que já possui viagens | 409 |
| Rota inativa usada em uma viagem | 422 |
| Carga acima da capacidade do veículo | 422 |
| Motorista inativo ou com CNH vencida | 422 |
| Veículo em manutenção ou inativo | 422 |
| Chegada prevista anterior à data de saída | 422 |
| Data de chegada real informada em viagem que não está `CONCLUIDA`, ou anterior à saída | 422 |
| Rota, veículo, motorista ou viagem inexistente | 404 |
| URL inexistente | 404 |
| Método HTTP não permitido na URL | 405 |
| Campo obrigatório vazio ou formato inválido (corpo, id ou filtro) | 400 |
| Erro inesperado no servidor | 500 |

Observações sobre a `Viagem`:

- As regras de rota, veículo e motorista (rota ativa, veículo disponível, carga dentro da capacidade, motorista ativo e com CNH válida) valem para viagens `AGENDADA` e `EM_ANDAMENTO`. Viagens `CONCLUIDA` ou `CANCELADA` são histórico e não são revalidadas contra o estado atual desses cadastros.
- Se o status não for informado na criação, a viagem nasce `AGENDADA`.

## Endpoints

Todos os recursos têm o mesmo conjunto de operações. A documentação interativa (Swagger UI) fica em `http://localhost:8080/swagger-ui.html`.

| Método | URL | Descrição | Sucesso |
|---|---|---|---|
| `GET` | `/{recurso}` | Lista com paginação, filtros e ordenação | 200 |
| `GET` | `/{recurso}/{id}` | Busca um registro | 200 |
| `POST` | `/{recurso}` | Cria um registro | 201 |
| `PUT` | `/{recurso}/{id}` | Atualiza um registro | 200 |
| `DELETE` | `/{recurso}/{id}` | Remove um registro | 204 |

Onde `{recurso}` é `motoristas`, `veiculos`, `rotas` ou `viagens`.

No Swagger UI cada endpoint tem descrição, parâmetros e os códigos de resposta possíveis, e as requisições podem ser executadas direto pela página (botão **Try it out**).

## DTOs de entrada e saída

Cada entidade tem um DTO de entrada (`...RequestDto`, usado no `POST` e no `PUT`) e um de saída (`...ResponseDto`). As entidades JPA nunca são expostas diretamente. Todos são `record`s Java, e a conversão fica em classes `Mapper`.

### Motorista

| Entrada (`MotoristaRequestDto`) | Regra |
|---|---|
| `nome` | obrigatório, 2 a 100 caracteres |
| `cpf` | obrigatório, 11 dígitos numéricos, único |
| `cnh` | obrigatório, 11 dígitos numéricos, única |
| `categoriaCnh` | obrigatório: `B`, `C`, `D` ou `E` |
| `validadeCnh` | obrigatório, data `AAAA-MM-DD` |
| `ativo` | opcional (padrão `true`; no `PUT` só é alterado se informado) |

Saída (`MotoristaResponseDto`): `id`, `nome`, `cpf`, `cnh`, `categoriaCnh`, `validadeCnh`, `ativo`, `dataCadastro`.

### Veículo

| Entrada (`VeiculoRequestDto`) | Regra |
|---|---|
| `placa` | obrigatória, formato `ABC1234` ou `ABC1D23` (gravada em maiúsculas), única |
| `modelo` | obrigatório, 2 a 100 caracteres |
| `anoFabricacao` | obrigatório, mínimo 1950 |
| `capacidadeKg` | obrigatória, maior que zero |
| `status` | opcional (padrão `DISPONIVEL`; no `PUT` só é alterado se informado) |

Saída (`VeiculoResponseDto`): `id`, `placa`, `modelo`, `anoFabricacao`, `capacidadeKg`, `status`, `dataCadastro`.

### Rota

| Entrada (`RotaRequestDto`) | Regra |
|---|---|
| `origem` | obrigatória, 2 a 100 caracteres |
| `destino` | obrigatório, 2 a 100 caracteres (origem + destino é único, sem diferenciar maiúsculas) |
| `distanciaKm` | obrigatória, maior que zero |
| `duracaoEstimadaHoras` | obrigatória, maior que zero |
| `ativa` | opcional (padrão `true`; no `PUT` só é alterado se informado) |

Saída (`RotaResponseDto`): `id`, `origem`, `destino`, `distanciaKm`, `duracaoEstimadaHoras`, `ativa`.

### Viagem

| Entrada (`ViagemRequestDto`) | Regra |
|---|---|
| `rotaId`, `veiculoId`, `motoristaId` | obrigatórios, ids de registros existentes |
| `cargaKg` | obrigatória, maior que zero |
| `dataSaida` | obrigatória, `AAAA-MM-DDThh:mm:ss` |
| `dataChegadaPrevista` | obrigatória, não pode ser anterior à saída |
| `dataChegada` | opcional, só aceita com status `CONCLUIDA` |
| `status` | opcional (padrão `AGENDADA`; no `PUT` só é alterado se informado) |

Saída (`ViagemResponseDto`): `id`, `cargaKg`, `dataSaida`, `dataChegadaPrevista`, `dataChegada`, `status`, `rotaId`, `origem`, `destino`, `veiculoId`, `placa`, `motoristaId`, `motoristaNome`.

Exemplo de `POST /viagens` e da resposta (201):

```json
{
  "rotaId": 1,
  "veiculoId": 1,
  "motoristaId": 1,
  "cargaKg": 12000,
  "dataSaida": "2027-01-10T08:00:00",
  "dataChegadaPrevista": "2027-01-10T16:00:00"
}
```

```json
{
  "id": 7,
  "cargaKg": 12000.0,
  "dataSaida": "2027-01-10T08:00:00",
  "dataChegadaPrevista": "2027-01-10T16:00:00",
  "dataChegada": null,
  "status": "AGENDADA",
  "rotaId": 1,
  "origem": "São Paulo",
  "destino": "Rio de Janeiro",
  "veiculoId": 1,
  "placa": "ABC1234",
  "motoristaId": 1,
  "motoristaNome": "Carlos Almeida"
}
```

## Validação e erros HTTP

Os dados de entrada são validados com Bean Validation (`@Valid` + anotações nos DTOs) e as regras de negócio no `Service`. Todos os erros são tratados em um único `ApiExceptionHandler` e devolvidos no formato `ProblemDetail` (RFC 9457), com `status`, `title`, `detail` e `instance`.

**400 – Campos inválidos** (`POST /rotas` sem destino e com distância negativa). O campo `errors` traz uma mensagem por campo:

```json
{
  "title": "Erro de validação",
  "status": 400,
  "detail": "Um ou mais campos são inválidos",
  "instance": "/rotas",
  "errors": {
    "destino": "O destino é obrigatório",
    "distanciaKm": "A distância deve ser maior que zero"
  }
}
```

O 400 também é devolvido para JSON malformado, enum ou data inválidos, id da URL que não é número (`GET /rotas/abc`), filtro com valor inválido (`GET /veiculos?status=VOANDO`) e `sort` por campo inexistente (`GET /rotas?sort=xyz`).

**404 – Registro inexistente** (`GET /rotas/99999`):

```json
{
  "title": "Recurso não encontrado",
  "status": 404,
  "detail": "Registro de Rota não encontrado: id 99999",
  "instance": "/rotas/99999"
}
```

**409 – Conflito** (rota com a mesma origem e destino):

```json
{
  "title": "Conflito de dados",
  "status": 409,
  "detail": "Já existe uma rota de Recife para Salvador",
  "instance": "/rotas"
}
```

O 409 também ocorre para placa, CPF ou CNH repetidos, para a exclusão de rota, veículo ou motorista que já tem viagens e para violações de integridade do banco (por exemplo, duas requisições simultâneas cadastrando a mesma placa).

**422 – Regra de negócio violada** (carga acima da capacidade do veículo):

```json
{
  "title": "Regra de negócio violada",
  "status": 422,
  "detail": "A carga de 1000.0 kg excede a capacidade do veículo (650.0 kg)",
  "instance": "/viagens"
}
```

Outros 422: rota inativa, veículo em manutenção ou inativo, motorista inativo, CNH vencida, chegada prevista anterior à saída.

**500 – Erro inesperado:** devolve uma mensagem genérica ao cliente e registra o erro completo no log do servidor.

## Paginação, filtros e ordenação

Todos os `GET /{recurso}` devolvem uma página (`Page` do Spring Data). Os parâmetros abaixo são opcionais e podem ser combinados:

| Parâmetro | Descrição | Padrão |
|---|---|---|
| `page` | número da página, começando em 0 | `0` |
| `size` | itens por página | `10` |
| `sort` | `campo,asc` ou `campo,desc` (pode repetir o parâmetro) | veja a tabela abaixo |

| Recurso | Filtros | Ordenação padrão |
|---|---|---|
| `/motoristas` | `nome` (parcial, sem diferenciar maiúsculas), `ativo` (`true`/`false`) | `nome` |
| `/veiculos` | `placa` (parcial), `modelo` (parcial), `status` (`DISPONIVEL`, `EM_VIAGEM`, `EM_MANUTENCAO`, `INATIVO`) | `placa` |
| `/rotas` | `origem` (parcial), `destino` (parcial), `ativa` (`true`/`false`) | `origem` |
| `/viagens` | `status`, `rotaId`, `veiculoId`, `motoristaId`, `saidaDe` e `saidaAte` (período da data de saída, `AAAA-MM-DD`, inclusivos) | `dataSaida` |

O `sort` aceita qualquer campo da própria entidade (em `/viagens`: `cargaKg`, `dataSaida`, `dataChegadaPrevista`, `dataChegada`, `status`). Campo inexistente devolve 400.

Exemplos:

```http
GET /rotas?size=2&sort=distanciaKm,desc
GET /veiculos?status=DISPONIVEL&modelo=volvo
GET /motoristas?nome=an&ativo=true&page=0&size=5&sort=nome,desc
GET /viagens?status=AGENDADA&saidaDe=2026-12-01&saidaAte=2026-12-31&sort=dataSaida,desc
```

Resposta de `GET /rotas?size=2&sort=distanciaKm,desc` (200):

```json
{
  "content": [
    { "id": 7, "origem": "Porto Alegre", "destino": "Curitiba", "distanciaKm": 710.0, "duracaoEstimadaHoras": 10.0, "ativa": false },
    { "id": 5, "origem": "Belo Horizonte", "destino": "São Paulo", "distanciaKm": 590.0, "duracaoEstimadaHoras": 8.0, "ativa": true }
  ],
  "pageable": {
    "offset": 0, "pageNumber": 0, "pageSize": 2, "paged": true, "unpaged": false,
    "sort": { "empty": false, "sorted": true, "unsorted": false }
  },
  "totalElements": 8,
  "totalPages": 4,
  "size": 2,
  "number": 0,
  "numberOfElements": 2,
  "first": true,
  "last": false,
  "empty": false,
  "sort": { "empty": false, "sorted": true, "unsorted": false }
}
```

Os itens estão em `content`; `totalElements` e `totalPages` permitem montar a navegação entre páginas.

## Como executar

### Pré-requisitos

- JDK 17 ou superior
- Git

### Passo a passo

```bash
# 1. Clonar o repositório
git clone https://github.com/GustavoDAgostinZanelato/ApiControleDeFrotas
cd ApiControleDeFrotas

# 2. Subir a aplicação (Windows)
.\mvnw.cmd spring-boot:run

# 2. Subir a aplicação (Linux/macOS)
./mvnw spring-boot:run
```

A API ficará disponível em `http://localhost:8080` e a documentação Swagger em `http://localhost:8080/swagger-ui.html`. Os endereços também são exibidos no terminal quando a aplicação termina de subir.

### Banco de dados

O projeto usa o **PostgreSQL**. Antes de subir a aplicação:

1. Instale o PostgreSQL (versão 14 ou superior) e deixe-o rodando na porta 5432.
2. Crie o banco e as tabelas com o script [`db/schema.sql`](db/schema.sql). Conectado ao banco `postgres`, rode `CREATE DATABASE "ApiControleDeFrotas";`; depois, conectado ao banco `ApiControleDeFrotas`, rode o restante do arquivo.
3. Crie o arquivo `application-local.properties` na raiz do projeto (ele é ignorado pelo git) com a senha do seu usuário:

```properties
spring.datasource.password=SUA_SENHA
```

Na primeira execução, a aplicação insere dados de exemplo (motoristas, veículos, rotas e viagens) se as tabelas estiverem vazias.

### Variáveis de ambiente

Todas são opcionais; os valores padrão estão em `src/main/resources/application.properties`.

| Variável | Padrão | Descrição |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/ApiControleDeFrotas` | URL JDBC do banco |
| `DB_USER` | `postgres` | Usuário do banco |
| `DB_PASSWORD` | _(vazio)_ | Senha do banco (alternativa ao `application-local.properties`) |

### Executar os testes

Os testes usam um H2 em memória e não dependem do PostgreSQL.

```bash
.\mvnw.cmd test
```

## Carta-desafio: cache HTTP (ETag) para veículos e motoristas

### História de usuário

> Como **sistema de despacho que consulta a frota o tempo todo**, quero **reaproveitar os dados de veículos e motoristas que mudam pouco**, para que eu **monte viagens com menos tráfego e latência**.

Antes, cada consulta devolvia o corpo completo, mesmo quando nada havia mudado desde a última leitura.

### Critérios de aceite

- [x] `GET /veiculos`, `GET /veiculos/{id}`, `GET /motoristas` e `GET /motoristas/{id}` retornam `ETag` e `Cache-Control`.
- [x] O cliente envia `If-None-Match`; se o recurso não mudou, a resposta é `304 Not Modified` sem corpo.
- [x] Criar, atualizar ou excluir um veículo (ou motorista) muda o `ETag` correspondente.

Issue: [#1](https://github.com/GustavoDAgostinZanelato/ApiControleDeFrotas/issues/1) · Pull request: [#2](https://github.com/GustavoDAgostinZanelato/ApiControleDeFrotas/pull/2)

### Implementação

Abordagem escolhida: **ETag + If-None-Match** (cache HTTP, sem Redis e sem cache de aplicação). Tudo está em `config/HttpCacheConfig.java`, que registra dois filtros restritos às URLs `/veiculos/**` e `/motoristas/**`:

| Filtro | Função |
|---|---|
| `ShallowEtagHeaderFilter` (Spring) | Calcula um hash (MD5) do corpo da resposta de cada GET e o envia no cabeçalho `ETag`. Se o cliente mandou `If-None-Match` com o mesmo valor, troca a resposta por `304` sem corpo. |
| `cacheControlFilter` | Define `Cache-Control: no-cache` nos GETs: o cliente pode guardar a resposta, mas deve validá-la com o servidor (`If-None-Match`) antes de reutilizá-la. |

Como o ETag é derivado do conteúdo, **qualquer POST, PUT ou DELETE que altere os dados muda o ETag** na leitura seguinte, sem código de invalidação. O ETag da lista também muda quando um registro é criado ou excluído. Os métodos de escrita não recebem ETag.

Decisões e limitações:

- `no-cache` (e não `max-age`) foi escolhido de propósito: com `max-age` o cliente poderia usar um veículo desatualizado sem perguntar ao servidor, o que contradiria o critério de que a escrita invalida o ETag.
- O servidor **ainda consulta o banco** a cada GET para calcular o hash. A economia é de tráfego (o `304` não tem corpo), não de leitura no banco. Evoluir para um ETag calculado a partir de um contador de versão evitaria também a ida ao banco.
- Os endpoints de rotas e viagens não foram alterados.

### Endpoints afetados

| Tipo | Endpoints | Comportamento |
|---|---|---|
| Leitura | `GET /veiculos`, `GET /veiculos/{id}`, `GET /motoristas`, `GET /motoristas/{id}` | `200` com `ETag` e `Cache-Control: no-cache`; `304` sem corpo se `If-None-Match` for igual ao ETag atual |
| Escrita (invalida) | `POST`, `PUT /{id}` e `DELETE /{id}` em `/veiculos` e `/motoristas` | Mudam o ETag da leitura seguinte |

O `304` também está documentado no Swagger (`/swagger-ui.html`).

### Como testar

Primeira leitura (`200`, guarde o valor do `ETag`):

```bash
curl -i http://localhost:8080/veiculos/1
```

Segunda leitura enviando o ETag (`304`, sem corpo):

```bash
curl -i -H 'If-None-Match: "<ETag recebido>"' http://localhost:8080/veiculos/1
```

Alteração e nova leitura (`200` com ETag **diferente**):

```bash
curl -i -X PUT http://localhost:8080/veiculos/1   -H 'Content-Type: application/json'   -d '{"placa":"ABC1D23","modelo":"Modelo atualizado","anoFabricacao":2022,"capacidadeKg":5000}'
curl -i http://localhost:8080/veiculos/1
```

Testes automatizados (`VeiculoCacheHttpTest` e `MotoristaCacheHttpTest`, H2 em memória): `.\mvnw.cmd test`.

### Evidências

Evidência manual feita no Swagger com `GET /veiculos/1` (os demais endpoints estão cobertos pelos testes automatizados).

| Passo | Resultado esperado | Imagem |
|---|---|---|
| 1. Primeira leitura | `200` com `ETag` e `Cache-Control` | ![Request sem ETag](docs/img/cache1%20-%20Request%20sem%20Etag.png) |
| 2. Leitura com `If-None-Match` | `304 Not Modified`, sem corpo | ![Request com ETag](docs/img/cache2%20-%20Request%20com%20Etag.png) |
| 3. Alteração do veículo (`PUT`) | `200` com os dados atualizados | ![Alterado status do veículo](docs/img/cache3%20-%20Alterado%20Status%20do%20Veiculo.png) |
| 4. Nova leitura após o `PUT` | `200` com `ETag` **diferente** | ![ETag novo](docs/img/cache4%20-%20Etag%20Novo.png) |
| 5. Testes automatizados | `VeiculoCacheHttpTest` e `MotoristaCacheHttpTest` passando | ![Execução dos testes](docs/img/Execucao%20dos%20Testes.png) |

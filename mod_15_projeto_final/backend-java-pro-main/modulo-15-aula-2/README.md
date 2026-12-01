# Memelandia — Microsserviços

Projeto final do curso EBAC Backend Java PRO.

API REST para cadastro e consulta de usuários, categorias de memes e memes,
organizada em três aplicações Spring Boot independentes. 

## Tecnologias

- Java 11
- Spring Boot 2.7.7 e Spring Cloud 2021.0.5
- MongoDB para usuários
- MySQL para memes e categorias
- Apache Kafka para comunicação assíncrona
- ZooKeeper para descoberta de serviços
- OpenFeign para chamadas REST entre serviços
- Spring Boot Actuator, Sleuth e Zipkin para monitoramento e tracing
- Docker Compose para os serviços de infraestrutura

## Estrutura

| Projeto | Responsabilidade | Porta | Banco de dados |
| --- | --- | --- | --- |
| `usuario-service` | API e persistência de usuários | `8082` | MongoDB |
| `categoria-service` | API e persistência de categorias | `8083` | MySQL |
| `meme-service` | API e persistência de memes; valida usuário e categoria | `8084` | MySQL |

Cada diretório contém seu próprio `pom.xml`, wrapper Maven e configuração
`application.properties`. Os serviços podem ser iniciados e testados
individualmente. MongoDB, MySQL, Kafka, ZooKeeper e Zipkin são dependências
externas compartilhadas; o Compose não inicia as aplicações Java.

## Executar localmente

Requisitos: JDK 11, Docker com Compose e portas locais disponíveis.

Na raiz deste projeto, suba os serviços de infraestrutura:

```bash
docker compose up -d
```

Inicie cada microsserviço em um terminal separado, a partir da raiz:

```powershell
cd .\usuario-service
.\mvnw.cmd spring-boot:run
```

```powershell
cd .\categoria-service
.\mvnw.cmd spring-boot:run
```

```powershell
cd .\meme-service
.\mvnw.cmd spring-boot:run
```

Para executar os testes de um serviço, entre em seu diretório e rode:

```powershell
.\mvnw.cmd test
```

Para interromper a infraestrutura:

```bash
docker compose down
```

Os dados dos bancos e do Kafka ficam em volumes Docker e são preservados ao
parar os containers. Para removê-los junto com os containers, use
`docker compose down -v`.

## Comunicação e fluxo dos dados

O serviço de usuários publica os tópicos `cria-usuario` e `deleta-usuario`.
O serviço de categorias consome a criação em `cria-categoria` e recebe a
exclusão em `deleta-usuario`. O serviço de memes consome `cria-meme` e
`deleta-usuario`. Assim, as criações de usuário, categoria e meme são
processadas de forma assíncrona pelos respectivos consumidores Kafka.

Ao criar um meme, o `meme-service` verifica por chamadas REST se o usuário e a
categoria existem antes de publicar a mensagem. Ao excluir um usuário, o
`usuario-service` remove o registro e publica um evento para os demais serviços
atualizarem os dados relacionados.

```mermaid
flowchart LR
    Cliente[Cliente HTTP] --> U[usuario-service :8082]
    Cliente --> C[categoria-service :8083]
    Cliente --> M[meme-service :8084]
    U --> Mongo[(MongoDB)]
    C --> MySQL[(MySQL)]
    M --> MySQL
    M -. valida usuário .-> U
    M -. valida categoria .-> C
    U --> K[Kafka]
    C --> K
    M --> K
    K --> U
    K --> C
    K --> M
    U -. descoberta .-> Z[ZooKeeper]
    C -. descoberta .-> Z
    M -. descoberta .-> Z
    U -. traces .-> Zipkin[Zipkin]
    C -. traces .-> Zipkin
    M -. traces .-> Zipkin
```

## APIs REST

Todos os endpoints recebem e retornam JSON. Os exemplos de URL usam os
endereços locais padrão.

### Usuários — `http://localhost:8082`

Base: `/usuario`

| Método | Caminho | Descrição |
| --- | --- | --- |
| `GET` | `/usuario/usuarios` | Lista os usuários. |
| `POST` | `/usuario/usuarios` | Valida nome e e-mail e publica a criação no Kafka. |
| `GET` | `/usuario/usuarios/{id}` | Consulta um usuário pelo ID. |
| `GET` | `/usuario/usuarios/{id}/existe` | Verifica se o usuário existe. |
| `DELETE` | `/usuario/usuarios/{id}` | Exclui o usuário e publica evento para atualização dos demais serviços. |

Exemplo de corpo para `POST /usuario/usuarios`:

```json
{
  "nome": "Ana",
  "email": "ana@example.com",
  "dataCadastro": "2026-12-01"
}
```

O ID é gerado pelo MongoDB. O POST retorna uma mensagem de sucesso quando os
dados passam pela validação ou HTTP `400` quando são inválidos. A persistência
é assíncrona: a resposta confirma a publicação, não a gravação final.

### Categorias — `http://localhost:8083`

Base: `/categoria_meme`

| Método | Caminho | Descrição |
| --- | --- | --- |
| `GET` | `/categoria_meme/categorias` | Lista as categorias. |
| `POST` | `/categoria_meme/categorias` | Publica a criação da categoria no Kafka. |
| `GET` | `/categoria_meme/categoria/{id}` | Consulta uma categoria pelo ID. |
| `GET` | `/categoria_meme/categoria/{id}/existe` | Verifica se a categoria existe. |
| `DELETE` | `/categoria_meme/categoria/{id}` | Exclui a categoria pelo ID. |

Exemplo de corpo para `POST /categoria_meme/categorias`:

```json
{
  "nome": "Clássicos",
  "descricao": "Memes clássicos",
  "dataCadastro": "2026-12-01",
  "usuario": "ID_DO_USUARIO"
}
```

A criação é processada de forma assíncrona pelo consumidor Kafka.

### Memes — `http://localhost:8084`

Base: `/meme`

| Método | Caminho | Descrição |
| --- | --- | --- |
| `GET` | `/meme/memes` | Lista os memes. |
| `POST` | `/meme/memes` | Valida usuário e categoria e publica a criação no Kafka. |
| `GET` | `/meme/memes/{id}` | Consulta um meme pelo ID. |
| `DELETE` | `/meme/memes/{id}` | Exclui o meme; retorna `true` se encontrado, `false` caso contrário. |

Exemplo de corpo para `POST /meme/memes`:

```json
{
  "nome": "Exemplo",
  "descricao": "Descrição do meme",
  "dataCadastro": "2026-12-01",
  "usuario": "ID_DO_USUARIO",
  "categoriaMeme": {
    "id": 1
  }
}
```

O POST retorna sucesso quando usuário e categoria existem, ou HTTP `400`
quando alguma referência é inválida. A gravação acontece de forma assíncrona
via Kafka.

## Actuator e observabilidade

Cada serviço expõe os endpoints Actuator `health`, `info` e `metrics`:

| Serviço | Health |
| --- | --- |
| Usuários | `http://localhost:8082/actuator/health` |
| Categorias | `http://localhost:8083/actuator/health` |
| Memes | `http://localhost:8084/actuator/health` |

O Zipkin fica disponível em `http://localhost:9411`. A URL padrão de tracing
é `http://localhost:9411`; pode ser alterada pela variável de ambiente
`ZIPKIN_BASE_URL`. A amostragem padrão é `1.0` e pode ser configurada com
`SLEUTH_SAMPLER_PROBABILITY`.

## Serviços de infraestrutura e portas

| Serviço | Porta | Utilização |
| --- | --- | --- |
| MongoDB | `27017` | Banco de usuários; credenciais locais `admin` / `admin`. |
| MySQL | `3306` | Banco `memelandia` para memes e categorias; credenciais locais `admin` / `admin`. |
| Kafka | `9092` | Eventos de criação e exclusão. |
| ZooKeeper | `2181` | Descoberta de serviços. |
| Zipkin | `9411` | Coleta e visualização de traces. |

As credenciais e configurações do Compose são somente para desenvolvimento
local. Para outros ambientes, configure credenciais e endereços apropriados
fora do código-fonte.

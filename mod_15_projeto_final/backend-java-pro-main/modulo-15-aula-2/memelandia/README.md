# Memelandia

Projeto final do curso da EBAC Backend Java PRO 

API REST para cadastro e consulta de usuários, categorias de memes e memes.
O projeto usa Java 11, Spring Boot 2.7.7,MongoDB, MySQL, Kafka, ZooKeeper e Zipkin e executa localmente na porta `8081`.

## Executar localmente

Suba as dependências:

```bash
docker compose up -d
```

Inicie a aplicação na raiz do projeto:

```bash
./mvnw spring-boot:run
```

No Windows PowerShell, use `.\mvnw.cmd spring-boot:run`.

Base URL da API: `http://localhost:8081`.

O Compose inicia MongoDB, MySQL, Kafka, ZooKeeper e Zipkin; a aplicação Spring
é executada separadamente. As configurações locais e credenciais dos bancos
estão em `src/main/resources/application.properties` e `docker-compose.yml`.

## Endpoints REST

Os endpoints recebem e retornam JSON. Os exemplos de data usam o formato
`YYYY-MM-DD`.

### Usuários

Base: `/usuario`

| Método | Caminho | Descrição |
| --- | --- | --- |
| `GET` | `/usuario/usuarios` | Lista os usuários cadastrados. |
| `POST` | `/usuario/usuarios` | Valida nome e e-mail únicos e publica a criação no Kafka. |
| `GET` | `/usuario/usuarios/{id}` | Consulta um usuário pelo ID. |
| `GET` | `/usuario/usuarios/{id}/existe` | Retorna `true` ou `false` conforme o usuário exista. |
| `DELETE` | `/usuario/usuarios/{id}` | Exclui o usuário e publica um evento para atualizar memes e categorias relacionados. |

Exemplo de corpo para `POST /usuario/usuarios`:

```json
{
  "nome": "Ana",
  "email": "ana@example.com",
  "dataCadastro": "2026-12-01"
}
```

O ID do usuário é gerado pelo MongoDB. O POST retorna uma mensagem de sucesso
ou HTTP `400` quando o nome ou o e-mail já está cadastrado. A persistência é
assíncrona: a resposta confirma a publicação da mensagem, não a gravação final.

### Categorias de memes

Base: `/categoria_meme`

| Método | Caminho | Descrição |
| --- | --- | --- |
| `GET` | `/categoria_meme/categorias` | Lista as categorias. |
| `POST` | `/categoria_meme/categorias` | Publica a criação de uma categoria no Kafka. |
| `GET` | `/categoria_meme/categoria/{id}` | Consulta uma categoria pelo ID. |
| `GET` | `/categoria_meme/categoria/{id}/existe` | Retorna `true` ou `false` conforme a categoria exista. |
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

### Memes

Base: `/meme`

| Método | Caminho | Descrição |
| --- | --- | --- |
| `GET` | `/meme/memes` | Lista os memes. |
| `POST` | `/meme/memes` | Confere se usuário e categoria existem e publica o meme no Kafka. |
| `GET` | `/meme/memes/{id}` | Consulta um meme pelo ID. |
| `DELETE` | `/meme/memes/{id}` | Exclui o meme; retorna `true` se foi encontrado e removido, ou `false` caso contrário. |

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

O POST retorna uma mensagem de sucesso quando as referências são válidas, ou
HTTP `400` quando o usuário ou a categoria não existe. A gravação acontece de
forma assíncrona via Kafka.

## Actuator e observabilidade

O Actuator usa o prefixo `/actuator`. Os endpoints HTTP expostos pela aplicação
são:

| Método | Caminho | Descrição |
| --- | --- | --- |
| `GET` | `/actuator/health` | Estado de saúde da aplicação. |
| `GET` | `/actuator/info` | Informações da aplicação. |
| `GET` | `/actuator/metrics` | Lista métricas disponíveis. |
| `GET` | `/actuator/metrics/{nome-da-metrica}` | Consulta uma métrica específica. |

As rotas podem ser acessadas, por exemplo, em
`http://localhost:8081/actuator/health`. As propriedades atuais também excluem
endpoints operacionais como `env`, `beans`, `loggers`, `threaddump` e `heapdump`.

O Zipkin recebe traces distribuídos e disponibiliza a interface web em
`http://localhost:9411`. A URL padrão configurada para a aplicação é
`http://localhost:9411`; pode ser alterada com `ZIPKIN_BASE_URL`. A amostragem
padrão é `1.0` (100%) e pode ser alterada com `SLEUTH_SAMPLER_PROBABILITY`.

## Ferramentas e portas locais

| Ferramenta | Porta | Uso |
| --- | --- | --- |
| MongoDB | `27017` | Armazena usuários. |
| MySQL | `3306` | Armazena memes e categorias. |
| Kafka | `9092` | Transporta eventos de criação e exclusão. |
| ZooKeeper | `2181` | Descoberta de serviços usada pelo Spring Cloud. |
| Zipkin | `9411` | Interface web e coleta de traces. |

MongoDB, MySQL, Kafka e ZooKeeper são serviços de infraestrutura, não endpoints
HTTP da API. O ZooKeeper e o Kafka são usados pela aplicação local via
`localhost`.

## Arquitetura

```mermaid
flowchart LR
    C[Cliente HTTP] --> API[Controllers REST - Spring Boot]
    API --> S[Serviços]
    S --> R[Repositórios Spring Data]
    R --> SQL[(MySQL: memes e categorias)]
    R --> NOSQL[(MongoDB: usuários)]
    API --> K[Kafka: eventos de criação e exclusão]
    K --> S
    S --> Z[ZooKeeper: descoberta]
    S --> F[Feign: consulta usuário/categoria]
    API --> A[Actuator]
    API --> T[Sleuth]
    T --> ZIP[Zipkin]
```

A aplicação é um serviço Spring Boot organizado em controllers, serviços e
repositórios. Memes e categorias são entidades JPA armazenadas no MySQL;
usuários são documentos MongoDB. O Kafka desacopla a publicação da criação
dos registros de sua persistência e propaga a exclusão de usuários para a
limpeza dos dados relacionados. OpenFeign e ZooKeeper são usados para descobrir
e consultar recursos; Sleuth instrumenta as requisições e envia traces ao
Zipkin. O Actuator fornece saúde e métricas.

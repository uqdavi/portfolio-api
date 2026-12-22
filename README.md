# Portfolio API

API REST desenvolvida com **Java** e **Spring Boot** para armazenar e servir os projetos exibidos no meu portfólio, junto com as tecnologias usadas em cada um (relacionamento muitos-para-muitos), em um banco **PostgreSQL**.

Este é um **projeto de estudo**: foi criado para praticar arquitetura em camadas e boas práticas de back-end, e não como um sistema pronto para produção.

> **Aviso:** a versão publicada roda em planos gratuitos de hospedagem. Se o link ficar um tempo sem acesso, a primeira requisição pode demorar cerca de **1 minuto** para responder, enquanto o servidor "acorda".

## Demonstração

Listagem pública de projetos (lembre-se do aviso acima sobre a demora na primeira requisição):

**https://portfolio-api-1hcr.onrender.com/api/projects**

## Tecnologias

- **Java 25** (LTS) e **Spring Boot 4.2**
- **Spring Web**, **Spring Data JPA** (Hibernate) e **Bean Validation**
- **Spring Security** (HTTP Basic)
- **PostgreSQL 17** com migrações versionadas via **Flyway**
- **Maven** (com Maven Wrapper)
- **JUnit 5**, **Mockito**, **AssertJ**, **MockMvc** e **Testcontainers**
- **Docker** e **Docker Compose**
- Deploy no **Render** (API) e **Neon** (banco)

## Funcionalidades e regras de negócio

- CRUD completo de **projetos** e de **tecnologias**.
- Leitura (`GET`) **pública**; escrita (`POST`, `PUT`, `DELETE`) protegida por autenticação.
- Nomes de tecnologias são **únicos**, sem diferenciar maiúsculas de minúsculas (`React` e `react` conflitam).
- Uma tecnologia que está em uso por algum projeto **não pode ser apagada** (`409 Conflict`).
- Ao criar ou editar um projeto, todos os `technologyIds` precisam existir (`400 Bad Request` caso contrário).
- URLs de imagem, repositório e demonstração só aceitam `http://` ou `https://`.
- Projetos são listados por `displayOrder` e, em caso de empate, por `id`.
- `createdAt` e `updatedAt` são mantidos automaticamente. O `updatedAt` também é atualizado quando **apenas as tecnologias** do projeto mudam.
- O `PUT` **substitui o recurso inteiro**: campos opcionais omitidos voltam ao valor padrão ou a `null`.

## Modelo de dados

```mermaid
erDiagram
    PROJECTS ||--o{ PROJECT_TECHNOLOGIES : possui
    TECHNOLOGIES ||--o{ PROJECT_TECHNOLOGIES : "é usada em"

    PROJECTS {
        bigint id PK
        varchar title
        text description
        varchar image_url
        varchar repo_url
        varchar live_url
        boolean vibecoded
        int display_order
        timestamptz created_at
        timestamptz updated_at
    }

    TECHNOLOGIES {
        bigint id PK
        varchar name UK
    }

    PROJECT_TECHNOLOGIES {
        bigint project_id PK, FK
        bigint technology_id PK, FK
    }
```

- Apagar um projeto remove os vínculos dele (`ON DELETE CASCADE`), mas **não** apaga as tecnologias.
- Apagar uma tecnologia em uso é recusado pelo banco (`ON DELETE RESTRICT`) e traduzido para `409` pela API.

## Endpoints

| Método | Rota | Descrição | Requer login |
|---|---|---|---|
| `GET` | `/api/technologies` | Lista as tecnologias (ordem alfabética) | Não |
| `GET` | `/api/technologies/{id}` | Busca uma tecnologia | Não |
| `POST` | `/api/technologies` | Cria uma tecnologia (`201`) | Sim |
| `PUT` | `/api/technologies/{id}` | Renomeia uma tecnologia | Sim |
| `DELETE` | `/api/technologies/{id}` | Remove uma tecnologia (`204`) | Sim |
| `GET` | `/api/projects` | Lista os projetos com suas tecnologias | Não |
| `GET` | `/api/projects/{id}` | Busca um projeto | Não |
| `POST` | `/api/projects` | Cria um projeto (`201`) | Sim |
| `PUT` | `/api/projects/{id}` | Substitui um projeto | Sim |
| `DELETE` | `/api/projects/{id}` | Remove um projeto (`204`) | Sim |

### Corpo para criar/editar um projeto

| Campo | Tipo | Obrigatório | Regras |
|---|---|---|---|
| `title` | texto | Sim | até 150 caracteres |
| `description` | texto | Sim | não pode ser vazio |
| `imageUrl` | texto | Não | URL `http(s)`, até 500 caracteres |
| `repoUrl` | texto | Sim | URL `http(s)`, até 500 caracteres |
| `liveUrl` | texto | Não | URL `http(s)`, até 500 caracteres |
| `vibecoded` | booleano | Não | padrão `false` |
| `displayOrder` | inteiro | Não | maior ou igual a 0 (padrão `0`) |
| `technologyIds` | lista de ids | Sim | pode ser vazia (`[]`) |

## Autenticação e CORS

- **Autenticação:** HTTP Basic, sem sessão (*stateless*). Há um único usuário administrador, definido por variáveis de ambiente. A senha é codificada com BCrypt na memória e nunca fica no código. Em produção, use sempre **HTTPS**, já que o Basic só codifica as credenciais (não as criptografa).
- **CORS:** apenas as origens listadas em `CORS_ALLOWED_ORIGINS` podem ler a API pelo navegador, e somente com os métodos `GET`, `HEAD` e `OPTIONS`. Escritas são feitas por ferramentas como Insomnia ou `curl`, que não são afetadas pelo CORS.

## Como rodar

### Pré-requisitos

- [Git](https://git-scm.com/)
- [Docker](https://www.docker.com/) (com Docker Compose)
- JDK 25, apenas se for rodar a API fora do Docker

### Opção A: tudo no Docker (API + banco)

```bash
git clone https://github.com/SEU-USUARIO/portfolio-api.git
cd portfolio-api

# crie o arquivo de variáveis a partir do modelo
cp .env.example .env          # no PowerShell: Copy-Item .env.example .env

# edite o .env e defina uma senha em ADMIN_PASSWORD

docker compose up -d --build
```

A API ficará disponível em `http://localhost:8080/api/projects`.

Comandos úteis:

| Comando | O que faz |
|---|---|
| `docker compose logs -f api` | acompanha os logs da API |
| `docker compose down` | desliga tudo, **mantendo os dados** |
| `docker compose down -v` | desliga e **apaga o banco** |

### Opção B: desenvolvimento (API na IDE, banco no Docker)

```bash
docker compose up -d db
./mvnw spring-boot:run        # no Windows: .\mvnw.cmd spring-boot:run
```

Com isso, a API usa o PostgreSQL do container (exposto em `localhost:5433`) e lê as credenciais do administrador do arquivo `.env` na raiz do projeto. Se a API também estiver rodando no Docker, pare-a antes com `docker compose stop api` para liberar a porta 8080.

## Variáveis de ambiente

| Variável | Descrição | Padrão |
|---|---|---|
| `DB_URL` | URL JDBC do PostgreSQL | `jdbc:postgresql://localhost:5433/portfolio` |
| `DB_USERNAME` | usuário do banco | `portfolio` |
| `DB_PASSWORD` | senha do banco | `portfolio` |
| `ADMIN_USERNAME` | usuário administrador da API | `admin` |
| `ADMIN_PASSWORD` | senha do administrador | **obrigatória** (a aplicação não sobe sem ela) |
| `CORS_ALLOWED_ORIGINS` | origens autorizadas, separadas por vírgula e sem espaços | `http://localhost:5173` |

Os valores padrão de banco servem **apenas para desenvolvimento local**. Em produção, defina todas as variáveis explicitamente. O arquivo `.env` está no `.gitignore` e nunca deve ser versionado.

## Autor

Desenvolvido por **uqdavi** como projeto de estudo.

- GitHub: [@uqdavi](https://github.com/uqdavi)
- Portfólio: [https://portfolio-uqdavi.vercel.app/](https://portfolio-uqdavi.vercel.app/)
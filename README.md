# QuickLink

API REST desenvolvida em **Java 21 e Spring Boot** para encurtamento de URLs.

O QuickLink permite transformar endereços longos em links curtos, armazenar as informações no banco de dados e redirecionar os acessos para a URL original.

## Funcionalidades

- Criação de links curtos a partir de URLs originais.
- Geração automática de códigos alfanuméricos.
- Validação dos dados recebidos.
- Verificação de unicidade dos códigos.
- Tratamento de colisões durante a geração dos códigos.
- Redirecionamento para a URL original.
- Tratamento de URLs não encontradas.
- Respostas padronizadas para erros.
- Documentação da API com Swagger.
- Testes unitários e de integração.
- Persistência de dados com H2.

## Tecnologias

- Java 21
- Spring Boot
- Spring Data JPA
- Hibernate
- H2 Database
- Maven
- JUnit
- Mockito
- Swagger / OpenAPI
- Docker
- Docker Compose

## Executando o projeto com Docker

O projeto possui configuração para execução em container Docker, sem necessidade de instalar Java ou Maven na máquina.

### Pré-requisitos

- Docker Desktop instalado e em execução.

### Inicialização

Clone o repositório:

```bash
git clone https://github.com/GuihAlmeida/quickLink.git
```

Entre na pasta do projeto:

```bash
cd quickLink
```

Execute a aplicação:

```bash
docker compose up --build
```

O Docker irá construir a imagem, configurar o container e iniciar a aplicação.

Para executar em segundo plano:

```bash
docker compose up --build -d
```

### Acessos

Após a inicialização, a aplicação estará disponível em:

| Serviço | Endereço |
|---|---|
| API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| H2 Console | http://localhost:8080/h2-console |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |

## Banco de dados e persistência

O projeto utiliza o banco de dados **H2 em modo arquivo**, com persistência gerenciada pelo Spring Data JPA e Hibernate.

A configuração do banco utiliza:

```properties
spring.datasource.url=jdbc:h2:file:./data/quicklink
spring.datasource.username=sa
spring.datasource.password=
```

O Docker Compose configura um volume nomeado para armazenar os arquivos do banco:

```yaml
volumes:
  - quicklink-data:/app/data
```

Dessa forma, os dados permanecem armazenados mesmo quando o container é parado ou recriado.

### Acessando o H2 Console

Utilize as seguintes configurações:

| Campo | Valor |
|---|---|
| JDBC URL | `jdbc:h2:file:./data/quicklink` |
| User Name | `sa` |
| Password | Deixar em branco |

### Parando a aplicação

```bash
docker compose down
```

Para iniciar novamente:

```bash
docker compose up -d
```

**Importante:** evite utilizar `docker compose down -v` caso queira preservar os dados, pois esse comando também remove os volumes associados ao projeto.

## Endpoints

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/urls` | Cria um link curto |
| GET | `/{shortCode}` | Redireciona para a URL original |

### Exemplo de criação de URL

Requisição:

```http
POST /urls
Content-Type: application/json
```

Corpo:

```json
{
  "originalUrl": "https://www.google.com"
}
```

A resposta contém os dados do link curto criado.

## Testes

O projeto possui testes unitários e de integração para validar:

- Criação de URLs.
- Geração de códigos curtos.
- Tratamento de colisões.
- Busca de URLs.
- Redirecionamentos.
- Validação e tratamento de erros.

Para executar os testes utilizando o Maven Wrapper:

```bash
./mvnw test
```

## Estrutura e execução local

Também é possível executar o projeto localmente utilizando Java 21 e Maven Wrapper:

```bash
./mvnw spring-boot:run
```
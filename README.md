# QuickLink

API REST desenvolvida em Java e Spring Boot para encurtamento de URLs.

O projeto permite transformar endereços longos em links curtos, armazenando as informações e possibilitando o redirecionamento para a URL original.

## Funcionalidades implementadas

- Criação de links curtos a partir de URLs originais.
- Geração automática de códigos alfanuméricos.
- Validação dos dados recebidos.
- Verificação de unicidade dos códigos.
- Tratamento de colisões durante a geração dos códigos.
- Redirecionamento para a URL original.
- Tratamento de URLs não encontradas.
- Respostas padronizadas para erros.
- Testes unitários e de integração.

## Tecnologias

- Java 21
- Spring Boot
- Spring Data JPA
- Hibernate
- H2 Database
- Maven
- JUnit
- Mockito

## Endpoints

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/urls` | Cria um link curto |
| GET | `/{shortCode}` | Redireciona para a URL original |

## Persistência de dados

O projeto utiliza o banco de dados H2 em memória, com persistência gerenciada pelo Spring Data JPA e Hibernate.

## Testes

Foram implementados testes automatizados para validar:

- Criação de URLs.
- Geração de códigos curtos.
- Tratamento de colisões.
- Busca de URLs.
- Redirecionamentos.
- Validação e tratamento de erros.

Para executar os testes:

```bash
mvn test
```

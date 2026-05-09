# Desafio técnico

Implementação da API de cupons em Java com Spring Boot, H2, Swagger, Docker e testes cobrindo as regras de negócio principais.

## Tecnologias

- Java 17
- Spring Boot
- Spring Web MVC
- Spring Data JPA
- H2 Database
- Springdoc OpenAPI
- JUnit 5, Mockito e MockMvc
- JaCoCo
- Docker e Docker Compose

## Arquitetura

O projeto foi organizado para atender ao requisito de nível pleno:

- Regras de negócio encapsuladas no objeto de domínio `Coupon`
- Camada de aplicação para orquestrar casos de uso
- Camada de API para contratos HTTP e tratamento de erros
- Persistência com JPA sobre banco H2 em memória
- Soft delete com preservação dos dados

## Regras implementadas

- `code`, `description`, `discountValue` e `expirationDate` são obrigatórios
- `code` aceita caracteres especiais na entrada, mas é normalizado para um valor alfanumérico com exatamente 6 caracteres
- `discountValue` deve ser maior ou igual a `0.5`
- `expirationDate` não pode estar no passado
- O cupom pode nascer publicado
- Exclusão é lógica, alterando o status para `DELETED`
- Um cupom já deletado não pode ser deletado novamente

## Endpoints

### `POST /coupon`

Cria um cupom.

Exemplo de payload:

```json
{
  "code": "ABC-123",
  "description": "Cupom promocional",
  "discountValue": 0.8,
  "expirationDate": "2026-12-31T23:59:59Z",
  "published": true
}
```

### `GET /coupon/{id}`

Busca um cupom pelo identificador.

### `DELETE /coupon/{id}`

Realiza o soft delete do cupom.

## Como executar

### Localmente

```bash
./mvnw spring-boot:run
```

### Rodando os testes

```bash
./mvnw verify
```

### Docker

Gerar o artefato:

```bash
./mvnw clean package
```

Subir com Compose:

```bash
docker compose up --build
```

## Documentação e utilitários

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/api-docs`
- H2 Console: `http://localhost:8080/h2-console`

### Como conectar no H2 Console

Com a aplicação em execução, utilize os seguintes parâmetros na tela do H2 Console:

- Driver Class: `org.h2.Driver`
- JDBC URL: `jdbc:h2:mem:cupomdb`
- User Name: `sa`
- Password: deixar em branco

Se necessário, também pode ser usada a URL completa configurada pela aplicação:

```text
jdbc:h2:mem:cupomdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
```

## Observações

- Banco H2 em memória configurado em `application.properties`
- Cobertura mínima configurada com JaCoCo em `80%`

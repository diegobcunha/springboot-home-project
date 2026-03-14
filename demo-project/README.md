# Spring Boot Product CRUD Demo

## Arquitetura

O projeto segue arquitetura camadas (Clean/Hexagonal simplificado):
- `entity` (JPA Entity)
- `repository` (Spring Data JPA)
- `service` (lógica de domínio + conversão DTO/Entity)
- `controller` (entrada REST)
- `exception` (`ResourceNotFoundException` + `GlobalExceptionHandler`)

### Tecnologias
- Java 21
- Spring Boot 4.0.3
- Spring Data JPA
- H2 em memória (runtime)
- Spring Validation
- Lombok
- Springdoc OpenAPI (Swagger UI)
- JaCoCo (coverage)

---

## Rotas REST (CRUD)

| Método | Rota | Descrição |
|---|---|---|
| GET | `/products` | Lista todos os produtos |
| GET | `/products/{id}` | Busca produto por ID |
| POST | `/products` | Cria um produto |
| PUT | `/products/{id}` | Atualiza um produto |
| DELETE | `/products/{id}` | Exclui um produto |

### Exemplo de payload (`POST`/`PUT`)

```json
{
  "sku": "SKU-123",
  "name": "Produto Exemplo",
  "description": "Descrição do produto",
  "price": 99.90,
  "quantity": 10,
  "active": true
}
```

---

## Swagger / OpenAPI

### Endpoints automáticos (após `spring-boot:run`)
- API doc JSON: `http://localhost:8080/v3/api-docs`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`

### Arquivo de contrato estático
- `openapi.yaml` (contém rotas, schemas e exemplos)

---

## Como executar

```bash
./mvnw test
./mvnw jacoco:report
./mvnw spring-boot:run
```

Acesse o Swagger UI: `http://localhost:8080/swagger-ui/index.html`

---

## Cobertura
- JaCoCo gera relatório em `target/site/jacoco/index.html`
- Meta: **>= 80%** do package `product` (service tests + integração)

---

## Uso com `curl`

### Criar

```bash
curl -X POST http://localhost:8080/products \
  -H "Content-Type: application/json" \
  -d '{"sku":"SKU-AAA","name":"X","description":"..","price":10.0,"quantity":1,"active":true}'
```

### Listar

```bash
curl http://localhost:8080/products
```

### Buscar

```bash
curl http://localhost:8080/products/1
```

---

## Observações
- `ResourceNotFoundException` retorna 404 com JSON
- Validações de entrada aparecem no 400 quando `@Valid` ativo (futuro)

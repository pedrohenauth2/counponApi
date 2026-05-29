# Coupon API

API REST para gerenciamento de cupons de desconto, desenvolvida com Java 21, Spring Boot 3 e arquitetura Clean Architecture.

---

## Tecnologias

- Java 21
- Spring Boot 3.2.5
- Spring Data JPA
- H2 (banco em memória)
- Springdoc OpenAPI (Swagger)
- Docker / Docker Compose
- JUnit 5 + MockMvc

---

## Estrutura do projeto

```
src/main/java/challenge/couponApi/
├── domain/
│   ├── model/          # Entidades e regras de negócio (Coupon, CouponStatus)
│   ├── exception/      # Exceções de domínio
│   ├── usecase/        # Um use case por intenção (Create, Get, Delete) + Commands
│   └── port/
│       ├── in/         # Interfaces de entrada (CreateCouponPort, GetCouponPort, DeleteCouponPort)
│       └── out/        # Interface de saída (CouponRepository)
├── infrastructure/
│   └── persistence/    # JPA entity, repositório Spring Data, adapter
└── entrypoint/
    ├── controller/     # CouponController
    ├── dto/            # Request e Response
    └── handler/        # GlobalExceptionHandler
```

---

## Endpoints

| Método | Rota            | Descrição                  |
|--------|-----------------|----------------------------|
| POST   | `/coupon`       | Cria um novo cupom         |
| GET    | `/coupon/{id}`  | Busca um cupom pelo ID     |
| DELETE | `/coupon/{id}`  | Soft delete de um cupom    |

---

## Rodando com Docker (recomendado)

### Pré-requisitos
- [Docker Desktop](https://www.docker.com/products/docker-desktop/) instalado e rodando

### Subir a aplicação

```bash
docker-compose up --build
```

O Docker vai compilar o projeto internamente (não precisa de Java instalado na máquina) e subir a aplicação na porta `8080`.

### Derrubar a aplicação

```bash
docker-compose down
```

---

## Rodando via Application (local)

### Pré-requisitos
- Java 21 instalado
- Maven 3.8+ instalado (ou usar o `mvnw` incluso no projeto)

### Verificar versão do Java

```bash
java -version
# deve exibir: java version "21.x.x"
```

### Compilar e rodar os testes

```bash
mvn clean install
```

### Subir a aplicação

```bash
mvn spring-boot:run
```

Ou usando o wrapper do Maven (não precisa do Maven instalado):

```bash
# Windows
.\mvnw.cmd spring-boot:run

# Linux / Mac
./mvnw spring-boot:run
```

---

## Acessando após subir

| Recurso       | URL                                          |
|---------------|----------------------------------------------|
| Swagger UI    | http://localhost:8080/swagger-ui/index.html  |
| API Docs JSON | http://localhost:8080/api-docs               |
| H2 Console    | http://localhost:8080/h2-console             |

**Configuração do H2 Console:**
- JDBC URL: `jdbc:h2:mem:coupondb`
- User: `sa`
- Password: *(vazio)*

---

## Exemplos de uso

### Criar cupom

```bash
curl -X POST http://localhost:8080/coupon \
  -H "Content-Type: application/json" \
  -d '{
    "code": "ABC-123",
    "description": "Cupom de desconto de verão",
    "discountValue": 0.8,
    "expirationDate": "2027-11-04T17:14:45.180Z",
    "published": false
  }'
```

### Buscar cupom

```bash
curl http://localhost:8080/coupon/{id}
```

### Deletar cupom

```bash
curl -X DELETE http://localhost:8080/coupon/{id}
```

---

## Regras de negócio

- O código do cupom é alfanumérico com exatamente **6 caracteres** — caracteres especiais são removidos automaticamente
- O valor de desconto mínimo é **0.5**
- A data de expiração deve ser **futura**
- Um cupom pode ser criado já como **publicado** (`published: true`)
- O delete é um **soft delete** — o registro é mantido no banco com status `DELETED`
- Não é possível deletar um cupom que já está com status `DELETED`

---

## Rodando os testes

```bash
mvn test
```

28 testes cobrindo regras de domínio e integração dos endpoints.

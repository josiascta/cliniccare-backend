# ClinicCare API

API REST para gestão de clínicas médicas desenvolvida com **Java 17** e **Spring Boot**. O projeto gerencia médicos, pacientes, agendamento de consultas, emissão de prontuários, upload de documentos no **AWS S3** e processamento assíncrono via **AWS Lambda** (emulados localmente com **LocalStack**).

## Tecnologias

- **Java 17** & **Spring Boot 4**
- **Spring Security** + **JWT** (`Auth0`) + **BCrypt**
- **Spring Data JPA** & **PostgreSQL 15**
- **AWS SDK v2** (S3 e Lambda) + **LocalStack**
- **Bean Validation** & **Lombok**
- **Swagger / OpenAPI 3** (`SpringDoc`)
- **JUnit 5** & **Mockito**
- **Docker** & **Docker Compose**

## O que tem no projeto

- **Autenticação e Permissões:** Login stateless via JWT e controle de acesso por perfis (`ADMIN`, `MEDICO`, `PACIENTE`).
- **Consultas e Regras de Negócio:** Validação de conflito de horário, listagem de consultas futuras, cálculo de faturamento mensal do médico e agrupamento de pacientes por faixa etária.
- **Prontuário e AWS Lambda:** Finalização de consulta gerando prontuário (diagnóstico e prescrição) e disparando assincronamente a função Lambda `ProcessarFaturamento`.
- **Upload de Arquivos (AWS S3):** Envio de exames e documentos de pacientes (`multipart/form-data`) para o bucket `cliniccare-files`.
- **Padrão Strategy:** Implementação desacoplada para meios de pagamento (`PIX`, `CARTAO`) e canais de notificação (`EMAIL`, `SMS`, `WHATSAPP`).
- **Tratamento Global de Erros:** Respostas padronizadas de exceções de negócio e validação com `@RestControllerAdvice`.

---

## Endpoints da API

> Nas rotas protegidas, envie o header `Authorization: Bearer <SEU_TOKEN_JWT>`.

### Autenticação e Usuários

| Método | Rota | Descrição | Acesso |
| :---: | :--- | :--- | :---: |
| `POST` | `/auth/login` | Autentica usuário e retorna o token JWT | Público |
| `POST` | `/usuarios` | Cadastra um novo usuário informando e-mail, senha e role | `ADMIN` |

### Médicos

| Método | Rota | Descrição | Acesso |
| :---: | :--- | :--- | :---: |
| `POST` | `/medicos` | Cadastra um médico e cria automaticamente seu usuário | Público |
| `GET` | `/medicos` | Lista médicos de forma paginada (`?page=0&size=10`) | `ADMIN` |
| `GET` | `/medicos/mais-requisitados` | Filtra médicos com mais de `quantidade` consultas em determinado `status` | `ADMIN` |
| `GET` | `/medicos/id` | Retorna os dados cadastrais do médico autenticado | `MEDICO` |
| `PATCH` | `/medicos` | Atualiza parcialmente nome, CRM, especialidade ou valor da consulta | `MEDICO` |
| `DELETE` | `/medicos/id` | Remove o registro do médico autenticado | `MEDICO` |

### Pacientes e Documentos

| Método | Rota | Descrição | Acesso |
| :---: | :--- | :--- | :---: |
| `POST` | `/pacientes` | Cadastra um paciente e cria seu usuário vinculado | Público |
| `GET` | `/pacientes` | Lista pacientes de forma paginada | `ADMIN` |
| `GET` | `/pacientes/faixaEtaria` | Agrupa pacientes por faixa etária (`Menores de 18`, `18 a 60`, `Acima de 60`) | `ADMIN` |
| `GET` | `/pacientes/me` | Retorna os dados do paciente autenticado | `PACIENTE` |
| `PATCH` | `/pacientes/me` | Atualiza parcialmente os dados do paciente autenticado | `PACIENTE` |
| `DELETE` | `/pacientes/me` | Remove o cadastro do paciente autenticado | `PACIENTE` |
| `POST` | `/pacientes/{id}/documentos` | Faz upload (`multipart/form-data`, campo `file`) de exame/documento para o S3 | `PACIENTE`, `MEDICO` |

### Consultas e Prontuários

| Método | Rota | Descrição | Acesso |
| :---: | :--- | :--- | :---: |
| `POST` | `/consultas` | Agenda uma nova consulta validando disponibilidade de horário | `PACIENTE`, `ADMIN` |
| `GET` | `/consultas/{id}` | Busca detalhes completos de uma consulta (com médico e paciente) | `MEDICO`, `PACIENTE` |
| `GET` | `/consultas/medico/me/futuras` | Lista as próximas consultas agendadas do médico autenticado | `MEDICO` |
| `GET` | `/consultas/medico/me/faturamentoMensal` | Calcula o faturamento total do mês vigente para o médico autenticado | `MEDICO` |
| `GET` | `/consultas/paciente/me/maisCara` | Retorna a consulta de maior valor histórico do paciente autenticado | `PACIENTE` |
| `POST` | `/consultas/{id}/finalizar` | Finaliza a consulta, salva o prontuário e aciona a Lambda `ProcessarFaturamento` | `MEDICO` |
| `POST` | `/consultas/{idConsulta}/realizarPagamento` | Processa o pagamento da consulta (`PIX` ou `CARTAO`) | `PACIENTE` |

---

## Como Executar

### Pré-requisitos
- **Java 17+** e **Docker** (com Docker Compose)

### Passo a passo

1. Suba o PostgreSQL e o LocalStack (já cria o bucket S3 automaticamente):
   ```bash
   docker compose up database localstack -d
   ```

2. Execute a API:
   ```bash
   ./mvnw spring-boot:run
   ```

- **API:** `http://localhost:8080`
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`

## Testes

Para rodar os testes unitários:

```bash
./mvnw test
```

## Licença

Licença MIT — veja o arquivo [LICENSE](LICENSE).

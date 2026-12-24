# ClinicFlow API 🏥

API REST para gerenciamento de uma clínica médica, desenvolvida com **Java 21 e Spring Boot**.

O **ClinicFlow** é um projeto de portfólio desenvolvido com o objetivo de aplicar conceitos de desenvolvimento backend, arquitetura de aplicações, segurança, persistência de dados e construção de APIs REST, simulando as principais necessidades de gerenciamento de uma clínica médica.

O sistema conta com autenticação, controle de acesso por perfil, gerenciamento de pacientes, médicos, especialidades, disponibilidades e agendamentos.

## 🌐 Demonstração

- **Aplicação:** https://clinicflow-web.devluizjardel.workers.dev
- **API:** https://clinicflow-api-3d61.onrender.com
- **Swagger UI:** https://clinicflow-api-3d61.onrender.com/swagger
- **Documentação OpenAPI:** https://clinicflow-api-3d61.onrender.com/api-docs

> **Observação:** a API está hospedada no Render. No plano gratuito, o serviço pode entrar em suspensão após períodos de inatividade, aumentando o tempo da primeira requisição.

## 🛠️ Tecnologias

- **Java 21**
- **Spring Boot**
- **Spring Data JPA**
- **Spring Security**
- **JWT**
- **PostgreSQL**
- **Flyway**
- **Docker**
- **Maven**
- **Bean Validation**
- **Swagger / OpenAPI**
- **JUnit 5**
- **Mockito**

## ⚙️ Funcionalidades implementadas

### 👤 Gestão de usuários e autenticação

- Autenticação utilizando JWT.
- Criptografia de senhas com BCrypt.
- Controle de acesso baseado em funções (Role-Based Access Control).
- Perfis de acesso: ADMIN, RECEPTIONIST, DOCTOR e PATIENT.
- Inicialização automática do administrador por variáveis de ambiente.

### 🧑‍🤝‍🧑 Gestão de pacientes

- Cadastro de pacientes.
- Consulta de pacientes por identificador.
- Listagem de pacientes ativos.
- Atualização de informações.
- Desativação e reativação de pacientes.
- Validação de e-mail e telefone únicos.
- Validação de dados de entrada.

### 🩺 Gestão de médicos

- Cadastro e gerenciamento de médicos.
- Associação de médicos a usuários do sistema.
- Associação com especialidades.
- Identificação profissional por CRM.

### 🏥 Gestão de especialidades

- Cadastro e gerenciamento de especialidades médicas.
- Consulta de especialidades.
- Controle de especialidades ativas.

### 📅 Gestão de disponibilidades

- Cadastro de horários de atendimento dos médicos.
- Definição de dia da semana, horário inicial, horário final e duração das consultas.
- Consulta de disponibilidades ativas.
- Controle de acesso conforme o perfil do usuário.

### 🗓️ Gestão de agendamentos

- Criação de reservas temporárias de consultas.
- Confirmação e cancelamento de agendamentos.
- Reagendamento de consultas.
- Controle de status dos agendamentos:
  - PENDING
  - CONFIRMED
  - CANCELLED
  - COMPLETED
  - EXPIRED
- Expiração automática de reservas após 30 minutos.
- Prazo de 24 horas para resposta a solicitações de reagendamento.
- Verificação de conflitos de horários.
- Utilização de bloqueios pessimistas para ajudar a evitar reservas simultâneas conflitantes.

### 🔐 Segurança e validações

- Proteção de endpoints com Spring Security.
- Autenticação stateless com JWT.
- Autorização por perfil de usuário.
- Validação de dados com Bean Validation.
- Tratamento global de exceções.
- Respostas padronizadas para erros da aplicação.

## 🏗️ Arquitetura e organização

O projeto utiliza uma organização por domínio, separando responsabilidades em camadas:

- **Controller:** recebe as requisições HTTP e disponibiliza os endpoints.
- **Service:** concentra as regras de negócio.
- **Repository:** realiza o acesso e a persistência dos dados.
- **Domain:** contém as entidades e os modelos do domínio.
- **DTO:** define os objetos utilizados na comunicação da API.
- **Config:** concentra as configurações da aplicação.
- **Shared:** reúne componentes compartilhados, como tratamento de exceções.

Os principais domínios da aplicação são:

- `auth`
- `user`
- `patient`
- `doctor`
- `specialty`
- `doctoravailability`
- `appointment`
- `shared`

## 🗄️ Banco de dados

O projeto utiliza **PostgreSQL** como banco de dados relacional.

As migrações e o versionamento do esquema são gerenciados pelo **Flyway**, permitindo controlar a evolução da estrutura do banco de dados.

O Hibernate utiliza a configuração `ddl-auto=validate`, validando o mapeamento das entidades em relação à estrutura existente no banco.

## ▶️ Como executar o projeto

### Pré-requisitos

- Java 21
- Docker e Docker Compose
- Git

### 1. Clone o repositório

```bash
git clone https://github.com/luizjardel/clinicflow-api.git
```

Entre na pasta do repositório:

```bash
cd clinicflow-api
```

### 2. Configure as variáveis de ambiente

Copie o arquivo de exemplo:

```powershell
copy .env.example .env
```

Configure no `.env` os valores necessários para o Docker Compose, especialmente a senha do PostgreSQL.

A aplicação Spring Boot também precisa receber as seguintes variáveis de ambiente:

| Variável | Descrição |
|---|---|
| `POSTGRES_PASSWORD` | Senha do usuário do PostgreSQL |
| `JWT_SECRET` | Chave secreta Base64 para assinatura dos tokens JWT |
| `CLINICFLOW_ADMIN_EMAIL` | E-mail do administrador inicial |
| `CLINICFLOW_ADMIN_PASSWORD` | Senha do administrador inicial |

**Importante:** o arquivo `.env` é utilizado pelo Docker Compose, mas não é carregado automaticamente pelo Maven ao executar a aplicação. Por isso, configure as variáveis no terminal antes de iniciar o Spring Boot.

Exemplo no PowerShell:

```powershell
$env:POSTGRES_PASSWORD = "sua_senha"
$env:CLINICFLOW_ADMIN_EMAIL = "admin@clinicflow.com"
$env:CLINICFLOW_ADMIN_PASSWORD = "uma_senha_forte"
```

Gere uma chave JWT aleatória com 32 bytes e codificada em Base64:

```powershell
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$bytes = New-Object byte[] 32
$rng.GetBytes($bytes)
$rng.Dispose()

$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
```

### 3. Inicie o PostgreSQL

Na raiz do repositório, execute:

```bash
docker compose up -d
```

Isso iniciará o banco PostgreSQL em um container Docker, disponibilizando a conexão na porta `5433` do computador.

### 4. Execute a aplicação

Entre na pasta da aplicação:

```powershell
cd clinicflow-api
```

Execute o projeto:

```powershell
.\mvnw.cmd spring-boot:run
```

A API estará disponível em:

```text
http://localhost:8080
```

## 📖 Documentação da API

A documentação interativa é disponibilizada pelo Swagger UI.

- **Swagger UI:** http://localhost:8080/swagger
- **OpenAPI JSON:** http://localhost:8080/api-docs

Por meio do Swagger, é possível visualizar os endpoints, consultar os contratos da API e realizar requisições para testar as funcionalidades.

## 🧪 Testes

O projeto utiliza **JUnit 5 e Mockito** para testes automatizados.

Para executar a suíte de testes:

```powershell
.\mvnw.cmd test
```

Os testes utilizam uma configuração específica de aplicação e um banco de dados separado (`clinicflow_test`), evitando utilizar o banco principal durante sua execução.

## 🚀 Melhorias futuras

- Ampliação da cobertura de testes automatizados.
- Evolução das regras de segurança e autorização.
- Melhorias na observabilidade e no monitoramento da aplicação.
- Aprimoramento contínuo da documentação técnica.

## 👨‍💻 Autor

**Luiz Jardel**

Estudante de Análise e Desenvolvimento de Sistemas, com foco em desenvolvimento Backend e Engenharia de Software.

- GitHub: https://github.com/luizjardel

---

Projeto desenvolvido para fins de estudo, prática e construção de portfólio.
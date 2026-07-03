# 📬 Microsserviços com RabbitMQ — Estudo de Exchanges

Projeto de estudo com **dois microsserviços Spring Boot** comunicando-se de forma assíncrona via **RabbitMQ**. O objetivo é demonstrar, na prática, os **cinco tipos de roteamento** do RabbitMQ: `default`, `direct`, `fanout`, `topic` e `headers`.

O fluxo é simples: ao cadastrar um usuário, o serviço **`user`** publica uma mensagem no broker; o serviço **`email`** consome essa mensagem e dispara um e-mail de boas-vindas informando **por qual exchange** a mensagem foi roteada.

<p align="left">
  <img src="https://img.shields.io/badge/Java-21-orange" alt="Java 21">
  <img src="https://img.shields.io/badge/Spring%20Boot-4.1.0-brightgreen" alt="Spring Boot 4.1.0">
  <img src="https://img.shields.io/badge/RabbitMQ-AMQP-ff6600" alt="RabbitMQ">
  <img src="https://img.shields.io/badge/MySQL-8-blue" alt="MySQL">
  <img src="https://img.shields.io/badge/Maven-build-red" alt="Maven">
</p>

---

## 🏗️ Arquitetura

```mermaid
flowchart LR
    Client([Cliente / Postman]) -->|POST /default, /direct,<br/>/topic, /fanout, /headers| USER

    subgraph MS_USER["🧑 ms-user (produtor) :8080"]
        USER[UserController → UserService → UserProducer]
    end

    subgraph BROKER["🐇 RabbitMQ (CloudAMQP)"]
        EX{{Exchanges:<br/>default · direct · fanout · topic · headers}}
        Q[(Filas)]
        EX --> Q
    end

    subgraph MS_EMAIL["📧 ms-email (consumidor) :8082"]
        EMAIL[EmailConsumer → EmailService → JavaMailSender]
    end

    USER -->|publish| EX
    Q -->|consume| EMAIL
    EMAIL -->|SMTP| GMAIL([✉️ Gmail])

    USER -.->|JPA| DBU[(MySQL db_ms_user)]
    EMAIL -.->|JPA| DBE[(MySQL db_ms_email)]
```

**Padrão:** o produtor nunca escreve direto na fila — ele publica em uma **exchange**, que decide em quais **filas** a mensagem cai, com base no seu **tipo** e nos **bindings**.

---

## 🔀 Tipos de Exchange demonstrados

| Endpoint | Exchange | Como roteia | Routing key / regra |
|---|---|---|---|
| `POST /default` | *default* (`""`) | Entrega para a fila cujo **nome é igual** à routing key | `default.email` |
| `POST /direct` | `direct.exchange` | **Igualdade exata** entre routing key e binding key | `email.direct` |
| `POST /topic` | `topic.exchange` | **Padrão** com curingas `*` (uma palavra) e `#` (zero+ palavras) | `email.topic` |
| `POST /fanout` | `fanout.exchange` | **Ignora** a routing key e envia para **todas** as filas ligadas (broadcast) | — |
| `POST /headers` | `headers.exchange` | Roteia pelos **headers** da mensagem (`x-match: all/any`) | header `email-type = cadastro` |

---

## 🧰 Tecnologias

- **Java 21** · **Spring Boot 4.1.0**
- **Spring AMQP** (RabbitMQ) · **Spring Data JPA** · **Spring Web MVC** · **Bean Validation**
- **Spring Mail** (SMTP Gmail) — apenas no `ms-email`
- **MySQL 8** (um banco por serviço)
- **Lombok** · **Maven**
- **RabbitMQ** hospedado no **CloudAMQP** (compatível com LavinMQ)

---

## 📁 Estrutura do projeto

```
RabbitMQ/
├── user/                     # Microsserviço PRODUTOR (:8080)
│   ├── src/main/java/com/ms/user/
│   │   ├── controllers/      # UserController — expõe os 5 endpoints
│   │   ├── services/         # UserService
│   │   ├── producers/        # UserProducer — publica nas exchanges
│   │   ├── configs/          # RabbitMQConfig (message converter)
│   │   ├── dtos/ · model/ · repository/
│   │   └── UserApplication.java
│   ├── src/main/resources/application.yml
│   └── docker-compose.yml    # MySQL do user (porta 3307)
│
└── email/                    # Microsserviço CONSUMIDOR (:8082)
    ├── src/main/java/com/ms/email/
    │   ├── consumer/          # EmailConsumer — @RabbitListener de cada fila
    │   ├── service/           # EmailService — envia via JavaMailSender
    │   ├── configs/           # RabbitMQConfig — Queues, Exchanges e Bindings
    │   ├── dtos/ · model/ · enums/ · repository/
    │   └── EmailApplication.java
    ├── src/main/resources/application.yaml
    └── docker-compose.yml     # MySQL do email (porta 3306)
```

---

## ✅ Pré-requisitos

- **JDK 21**
- **Maven** (ou o wrapper `./mvnw` incluído)
- **Docker** + **Docker Compose** (para os bancos MySQL)
- Uma instância de **RabbitMQ** (ex.: conta gratuita no [CloudAMQP](https://www.cloudamqp.com/))
- Uma conta **Gmail** com **verificação em 2 etapas** e uma **App Password** ([como gerar](https://myaccount.google.com/apppasswords))

---

## 🔐 Variáveis de ambiente

As credenciais **não** ficam no código. Configure estas variáveis (na sua IDE, em *Run Configuration → Environment variables*, ou no ambiente do sistema):

| Variável | Serviço | Descrição |
|---|---|---|
| `DB_USERNAME` | ambos | Usuário do MySQL (ex.: `root`) |
| `DB_PASSWORD` | ambos | Senha do MySQL (ex.: `root`) |
| `RABBITMQ_ADDRESSES` | ambos | URL AMQP completa, **com vhost**: `amqps://user:senha@host/vhost` |
| `MAIL_USERNAME` | email | Seu e-mail completo (ex.: `voce@gmail.com`) |
| `MAIL_PASSWORD` | email | **App Password** de 16 caracteres do Gmail (sem espaços) |

> ⚠️ **Nunca commite** essas credenciais no repositório.

---

## ▶️ Como rodar

**1. Suba os bancos MySQL** (cada serviço tem o seu):

```bash
# banco do user (porta 3307)
cd user && docker compose up -d

# banco do email (porta 3306)
cd ../email && docker compose up -d
```

**2. Configure as variáveis de ambiente** (seção acima) para os dois serviços.

**3. Inicie os microsserviços** (em terminais separados):

```bash
# terminal 1 — produtor
cd user && ./mvnw spring-boot:run

# terminal 2 — consumidor
cd email && ./mvnw spring-boot:run
```

O `user` sobe em **http://localhost:8080** e o `email` em **http://localhost:8082**.
Os schemas (`db_ms_user`, `db_ms_email`) e as filas/exchanges são criados automaticamente no start.

---

## 📡 Endpoints da API (`ms-user`)

Todos recebem o mesmo corpo e retornam **`201 Created`**:

```http
POST http://localhost:8080/{default|direct|topic|fanout|headers}
Content-Type: application/json

{
  "name": "Bruno Alves",
  "email": "destino@gmail.com"
}
```

| Método | Rota | Exchange usada |
|---|---|---|
| `POST` | `/default` | default (`""`) |
| `POST` | `/direct`  | `direct.exchange` |
| `POST` | `/topic`   | `topic.exchange` |
| `POST` | `/fanout`  | `fanout.exchange` |
| `POST` | `/headers` | `headers.exchange` |

Ao chamar qualquer rota, um e-mail chega em `email` com o texto indicando **por qual exchange** a mensagem passou. O status de cada envio é persistido na tabela `tb_emails` (`SEND` ou `ERROR`) do `db_ms_email`.

---

## 🛠️ Troubleshooting (dores comuns deste setup)

<details>
<summary><strong>RabbitMQ: <code>ACCESS_REFUSED</code> ao conectar</strong></summary>

Credencial/vhost inválidos. No CloudAMQP, a URL precisa terminar com o **vhost** (que no plano free é igual ao usuário): `amqps://user:senha@host/user`. Copie a **AMQP URL completa** do painel em vez de montar à mão.
</details>

<details>
<summary><strong>SMTP: <code>535 Username and Password not accepted</code></strong></summary>

O Gmail não aceita a senha normal da conta. Ative a **verificação em 2 etapas** e gere uma **App Password** de 16 caracteres — cole em `MAIL_PASSWORD` **sem espaços**. Confira também que `MAIL_USERNAME` é o e-mail **completo**.
</details>

<details>
<summary><strong>SMTP: <code>PKIX path building failed / certificate_unknown</code></strong></summary>

Antivírus (ex.: **Avast Mail Shield**) interceptando a conexão TLS. A JVM não confia no certificado injetado por ele. Desative a **varredura de conexões seguras (SSL)** do antivírus, ou importe o certificado-raiz dele no `cacerts` da JDK.
</details>

<details>
<summary><strong>Publica com 201 mas o e-mail não chega e não dá erro</strong></summary>

A mensagem está sendo **descartada** por falta de **binding**, ou a fila não tem consumidor. Verifique no painel do RabbitMQ (aba *Queues*) se a fila existe, está **bindada** à exchange correta e possui um consumer ativo.
</details>

---

## 📄 Licença

Projeto de estudo, livre para uso e adaptação.

---

<p align="center">Feito com ☕ e 🐇 para estudar mensageria assíncrona com RabbitMQ.</p>

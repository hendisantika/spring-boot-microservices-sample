# spring-boot-microservices-sample

[![CI](https://github.com/hendisantika/spring-boot-microservices-sample/actions/workflows/ci.yml/badge.svg)](https://github.com/hendisantika/spring-boot-microservices-sample/actions/workflows/ci.yml)
[![Dependabot](https://img.shields.io/badge/dependabot-enabled-025e8c?logo=dependabot)](.github/dependabot.yml)
![Java](https://img.shields.io/badge/Java-25-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-6db33f?logo=springboot)
![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2026.0.0-6db33f?logo=spring)
![Gradle](https://img.shields.io/badge/Gradle-9.9.3-02303a?logo=gradle)

Sample microservices architecture built with **Spring Boot** and **Spring Cloud**: a service registry,
a centralized config server, an OAuth2 authorization server and an API gateway.

## Architecture

```
                 ┌──────────────────┐
   client ─────▶ │   api-gateway    │  :8001  Spring Cloud Gateway (WebMVC) + OAuth2 login / TokenRelay
                 └────────┬─────────┘
                          │ lb://<service>
        ┌─────────────────┼──────────────────────┐
        ▼                 ▼                      ▼
┌───────────────┐ ┌────────────────┐   ┌──────────────────┐
│  auth-server  │ │ config-server  │   │ service-registry │
│     :8002     │ │     :8888      │   │      :8761       │
│ Spring Auth.  │ │ Spring Cloud   │   │  Eureka Server   │
│ Server + MySQL│ │ Config (Git)   │   │                  │
└───────────────┘ └────────────────┘   └──────────────────┘
```

| Module             | Port | Description                                                                                       |
|--------------------|------|---------------------------------------------------------------------------------------------------|
| `service-registry` | 8761 | Netflix Eureka server, every other service registers here.                                        |
| `config-server`    | 8888 | Spring Cloud Config server backed by a Git repository.                                            |
| `auth-server`      | 8002 | OAuth2 / OpenID Connect provider (Spring Authorization Server), clients & users stored in MySQL. |
| `api-gateway`      | 8001 | Spring Cloud Gateway Server WebMVC, OAuth2 login against `auth-server` and token relay.           |

## Tech Stack

- Java **25** (Gradle toolchain)
- Spring Boot **4.2.0**
- Spring Cloud **2026.0.0** (Gateway Server WebMVC, Netflix Eureka, Config)
- Spring Security 7 / Spring Authorization Server
- Gradle **9.9.3** (wrapper per module)
- MySQL (auth-server), H2 for tests
- JUnit 5
- GitHub Actions & Dependabot

## Prerequisites

- JDK 25 (e.g. [Eclipse Temurin](https://adoptium.net/) or Amazon Corretto)
- MySQL 8+ running on `localhost:3306` (user `root` / `root`) for `auth-server`
- Docker (optional)

## Build & Test

Each module is a standalone Gradle build:

```bash
cd service-registry && ./gradlew build
cd config-server    && ./gradlew build
cd auth-server      && ./gradlew build
cd api-gateway      && ./gradlew build
```

Or build everything at once:

```bash
for m in service-registry config-server auth-server api-gateway; do (cd "$m" && ./gradlew build) || break; done
```

The tests do not need any external service (Eureka is disabled and `auth-server` uses an in-memory H2 database).

## Run Locally

Start the services in this order:

```bash
cd service-registry && ./gradlew bootRun   # http://localhost:8761
cd config-server    && ./gradlew bootRun   # http://localhost:8888
cd auth-server      && ./gradlew bootRun   # http://localhost:8002
cd api-gateway      && ./gradlew bootRun   # http://localhost:8001
```

### OAuth2 / OIDC

On start-up `auth-server` creates its tables (`schema.sql`) and seeds:

| Type   | Id     | Secret / Password | Details                                                                        |
|--------|--------|-------------------|--------------------------------------------------------------------------------|
| Client | `acme` | `acmesecret`      | `authorization_code`, `refresh_token`, `client_credentials`; scopes `openid profile` |
| User   | `dave` | `secret`          | `ROLE_USER`                                                                    |
| User   | `anil` | `password`        | `ROLE_ADMIN`, `ROLE_USER`                                                      |

Useful endpoints:

- OIDC discovery: http://localhost:8002/.well-known/openid-configuration
- JWK set: http://localhost:8002/oauth2/jwks
- Client credentials token:

  ```bash
  curl -u acme:acmesecret -d grant_type=client_credentials -d scope=profile http://localhost:8002/oauth2/token
  ```

Open http://localhost:8001 to be redirected to the `auth-server` login page (OAuth2 login). Requests to
`http://localhost:8001/uaa/**` are routed to `auth-server` through Eureka with the access token relayed downstream.

## Docker

Each module contains a `src/main/docker/Dockerfile` based on `eclipse-temurin:25-jre-alpine`.

## CI/CD

- **GitHub Actions** – [`.github/workflows/ci.yml`](.github/workflows/ci.yml) builds and tests every module on JDK 25
  (matrix build, Gradle caching, test reports uploaded on failure, jars uploaded as artifacts).
- **Dependabot** – [`.github/dependabot.yml`](.github/dependabot.yml) checks weekly for updates of the Gradle
  dependencies of every module (Spring Boot & Spring Cloud grouped), GitHub Actions and Docker base images.

## Author

**Hendi Santika**

- Email: hendisantika@gmail.com
- Telegram: [@hendisantika34](https://t.me/hendisantika34)
- Link: [s.id/hendisantika](https://s.id/hendisantika)

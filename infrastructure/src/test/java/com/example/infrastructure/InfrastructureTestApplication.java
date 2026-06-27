package com.example.infrastructure;

import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe minima so para os testes de integracao da infra terem um contexto Spring Boot.
 * Em producao, quem boota a aplicacao e o modulo `api` (esta classe nunca vai pra producao,
 * vive apenas em src/test). O @SpringBootApplication aqui:
 *   - faz component-scan de com.example.infrastructure -> registra ProductRepositoryImpl (@Repository)
 *     e ProductPersistenceMapper (@Component);
 *   - liga a auto-config de JPA -> acha ProductJpaEntity (@Entity) e ProductJpaRepository (Spring Data);
 *   - liga a auto-config do Flyway -> roda as migrations em db/migration no startup.
 */
@SpringBootApplication
public class InfrastructureTestApplication {
}

plugins {
    java
    id("org.springframework.boot") version "3.2.1"
    id("io.spring.dependency-management") version "1.1.4"
}

group = "psc.pixservice"
version = "1.0-SNAPSHOT"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

repositories {
    mavenCentral()
}

dependencies {

    /* ===============================
       Spring Boot Core
       =============================== */
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")

    /* ===============================
       Database
       =============================== */
    runtimeOnly("org.postgresql:postgresql")

    // 🔹 MIGRAÇÕES (ESSENCIAL EM PRODUÇÃO)
    implementation("org.flywaydb:flyway-core")

    /* ===============================
       Observability
       =============================== */
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("io.micrometer:micrometer-registry-prometheus")

    /* ===============================
       OpenAPI / Swagger
       =============================== */
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.3.0")

    /* ===============================
       Testes
       =============================== */
    testImplementation("org.springframework.boot:spring-boot-starter-test")

    // 🔹 Testcontainers (Postgres real em testes)
    testImplementation("org.testcontainers:junit-jupiter")
    testImplementation("org.testcontainers:postgresql")
}

tasks.test {
    useJUnitPlatform()
}

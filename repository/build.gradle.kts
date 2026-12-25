plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.spring)
    alias(libs.plugins.kotlin.jpa)
}

// O JPA precisa das entidades abertas para só buscar um relacionamento quando ele é usado.
allOpen {
    annotation("jakarta.persistence.Entity")
}

dependencies {
    implementation(project(":output"))

    implementation(platform(libs.spring.boot.bom))
    implementation(libs.spring.boot.starter.data.jpa)
    implementation(libs.spring.boot.starter.flyway)
    runtimeOnly(libs.h2)

    // Para migrar para o PostgreSQL: tirar o H2 e descomentar estas linhas, as do libs.versions.toml e as do application.yml.
    // runtimeOnly(libs.flyway.postgresql)
    // runtimeOnly(libs.postgresql)
}

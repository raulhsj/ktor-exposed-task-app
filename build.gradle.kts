java {
    toolchain {
        // Usa tu JDK 25 (GraalCE) para ejecutar el compilador de Java
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

// Configura las tareas de compilación de Java
tasks.withType<JavaCompile>().configureEach {
    // Genera bytecode compatible con Java 24 (para alinearse con Kotlin)
    options.release.set(24)
}

kotlin {
    // Configura el Toolchain para todas las tareas de Kotlin (ejecuta el compilador con JDK 25)
    jvmToolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

// Configura las tareas de compilación de Kotlin (¡Aquí está el cambio!)
tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    // --- NUEVO BLOQUE: Usando compilerOptions DSL ---
    compilerOptions {
        // Establece el target del bytecode a 24, resolviendo el conflicto de compatibilidad
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_24)
    }
    // --- FIN del NUEVO BLOQUE ---
}

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.ktor)
    alias(libs.plugins.kotlin.plugin.serialization)
    id("com.avast.gradle.docker-compose") version "0.17.7"
}

dockerCompose {
    useComposeFiles.set(listOf("docker-compose.yml"))
    startedServices.set(listOf("postgres"))
    isRequiredBy(tasks.named("run"))
}


group = "com.example"
version = "0.0.1"

application {
    mainClass = "io.ktor.server.netty.EngineMain"
}

dependencies {
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.ktor.server.content.negotiation)
    implementation(libs.postgresql)
    implementation(libs.h2)
    implementation(libs.exposed.core)
    implementation(libs.exposed.jdbc)
    implementation(libs.ktor.server.host.common)
    implementation(libs.ktor.server.status.pages)
    implementation(libs.ktor.server.netty)
    implementation(libs.logback.classic)
    implementation(libs.ktor.server.config.yaml)
    implementation(libs.exposed.dao)
    testImplementation(libs.ktor.server.test.host)
    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.ktor.client.content.negotiation)
}

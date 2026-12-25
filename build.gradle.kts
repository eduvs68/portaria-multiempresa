import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension
import org.jlleitschuh.gradle.ktlint.KtlintExtension

plugins {
    alias(libs.plugins.kotlin.jpa) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.spring) apply false
    alias(libs.plugins.spring.boot) apply false
    alias(libs.plugins.ktlint) apply false
}

val javaVersion =
    libs.versions.java
        .get()
        .toInt()
val ktlintPlugin =
    libs.plugins.ktlint
        .get()
        .pluginId
val ktlintVersion =
    libs.versions.ktlint.cli
        .get()

allprojects {
    apply(plugin = ktlintPlugin)

    extensions.configure<KtlintExtension> {
        version.set(ktlintVersion)
    }
}

subprojects {
    group = "com.portariamultiempresa"
    version = "0.0.1-SNAPSHOT"

    plugins.withId("org.jetbrains.kotlin.jvm") {
        extensions.configure<KotlinJvmProjectExtension> {
            jvmToolchain(javaVersion)
            compilerOptions {
                freeCompilerArgs.add("-Xjsr305=strict")
            }
        }
        dependencies {
            "testImplementation"(kotlin("test"))
        }
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
    }
}

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.spring)
    alias(libs.plugins.spring.boot)
}

dependencies {
    implementation(project(":domain"))
    implementation(project(":input"))
    implementation(project(":output"))
    implementation(project(":service"))
    implementation(project(":usecases"))
    implementation(project(":repository"))
    implementation(project(":web"))
    implementation(project(":authentication"))
    implementation(project(":configuration"))

    implementation(platform(libs.spring.boot.bom))
    implementation(libs.spring.boot.starter.actuator)
    implementation(kotlin("reflect"))

    testImplementation(libs.spring.boot.starter.webmvc.test)
}

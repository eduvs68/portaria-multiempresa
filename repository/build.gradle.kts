plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.spring)
}

dependencies {
    implementation(project(":output"))

    implementation(platform(libs.spring.boot.bom))
    implementation(libs.spring.boot.starter)
}

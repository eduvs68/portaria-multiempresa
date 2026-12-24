plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.spring)
}

dependencies {
    implementation(project(":domain"))
    implementation(project(":input"))
    implementation(project(":output"))
    implementation(project(":service"))

    implementation(platform(libs.spring.boot.bom))
    implementation(libs.spring.boot.starter)
}

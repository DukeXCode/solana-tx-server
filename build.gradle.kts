val kotlin_version: String by project
val logback_version: String by project
val mockkVersion: String by project

plugins {
    kotlin("jvm") version "2.5.0"
    id("io.ktor.plugin") version "3.6.3"
    id("org.jetbrains.kotlin.plugin.serialization") version "2.5.0"
}

group = "ch.dukex"
version = "0.0.1"

application {
    mainClass.set("ch.dukex.ApplicationKt")

    val isDevelopment: Boolean = project.ext.has("development")
    applicationDefaultJvmArgs = listOf("-Dio.ktor.development=$isDevelopment")
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("io.ktor:ktor-server-core-jvm")
    implementation("io.ktor:ktor-server-content-negotiation-jvm")
    implementation("io.ktor:ktor-serialization-kotlinx-json-jvm")
    implementation("io.ktor:ktor-server-websockets-jvm")
    implementation("io.ktor:ktor-server-netty-jvm")
    implementation("ch.qos.logback:logback-classic:$logback_version")
    implementation("org.sol4k:sol4k:0.9.0")
    implementation("io.ktor:ktor-client-core")
    implementation("io.ktor:ktor-client-cio-jvm")
    implementation("io.ktor:ktor-client-logging")
    implementation("io.ktor:ktor-client-content-negotiation")
    implementation("io.ktor:ktor-serialization-kotlinx-json")
    implementation("org.ktorm:ktorm-core:4.2.1")
    implementation("org.ktorm:ktorm-support-postgresql:4.2.1")
    implementation("org.postgresql:postgresql:42.7.15")
    implementation("com.zaxxer:HikariCP:7.1.0")

    testImplementation("io.ktor:ktor-server-test-host-jvm")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit:$kotlin_version")
    testImplementation("io.mockk:mockk:${mockkVersion}")
}

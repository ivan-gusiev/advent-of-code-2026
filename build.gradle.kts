plugins {
    kotlin("jvm") version "2.4.0"
    id("com.diffplug.spotless") version "8.12.0"
    application
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.xenomachina:kotlin-argparser:2.0.7")
    implementation(kotlin("reflect"))
    implementation("org.jline:jline:4.7.1")
    implementation("guru.nidi:graphviz-java:0.18.1")
    runtimeOnly("org.slf4j:slf4j-nop:1.7.36") // silences graphviz-java logging

    implementation(platform("org.http4k:http4k-bom:6.61.0.0"))
    implementation("org.http4k:http4k-core")
    implementation("org.http4k:http4k-client-apache")
    implementation("org.http4k:http4k-server-undertow")

    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(25)
}

application {
    mainClass = "MainKt"
    // JLine uses the FFM API to talk to the terminal.
    applicationDefaultJvmArgs = listOf("--enable-native-access=ALL-UNNAMED")
}

spotless {
    ratchetFrom = "origin/main"
    kotlin {
        ktfmt().kotlinlangStyle()
    }
    kotlinGradle {
        target("*.gradle.kts")
        ktfmt().kotlinlangStyle()
    }
}

tasks.named<JavaExec>("run") {
    workingDir = rootDir
    standardInput = System.`in`
}

tasks.test {
    useJUnitPlatform()
}

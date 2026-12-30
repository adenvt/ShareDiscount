plugins {
    java
    id("xyz.jpenilla.run-paper") version "3.2.0"
}

group = "dev.adenvt"
version = "1.0.0"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    val paperApi = "26.4.1.build.94-beta"

    compileOnly("io.papermc.paper:paper-api:$paperApi")
    testImplementation("io.papermc.paper:paper-api:$paperApi")

    testImplementation("org.junit.jupiter:junit-jupiter:5.14.5")
    testImplementation("org.mockito:mockito-core:5.25.0")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.14.5")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

tasks.test {
    useJUnitPlatform()
}

tasks.runServer {
    minecraftVersion("26.4.1")
    javaLauncher = javaToolchains.launcherFor {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
    systemProperty("com.mojang.eula.agree", true)
}

plugins {
    id("java-library")
    id("maven-publish")
    id("de.espirit.firstspirit-module") version "7.0.0"
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.release.set(Integer.parseInt(project.property("java.languageLevel") as String))
}

group = project.property("groupId") ?: error("groupId not set")

repositories {
    maven(url = "https://artifactory.e-spirit.hosting/artifactory/repo/") {
        credentials {
            // Do NOT edit these lines since the credentials will be read from the local Gradle configuration.
            username = property("artifactory_hosting_username") as String
            password = property("artifactory_hosting_password") as String
        }
    }
}

val fsRuntimeVersion = project.property("firstSpirit.version") as String

dependencies {
    compileOnly(group = "de.espirit.firstspirit", name = "fs-isolated-runtime", version = fsRuntimeVersion)
    fsModuleCompile(group = "com.fasterxml.jackson.core", name = "jackson-databind", version = "2.20.0")
}

/*
 * FirstSpirit Module Plugin configuration
 */

firstSpiritModule {
    moduleName = project.property("firstSpiritModule.moduleName") as String
    displayName = project.property("firstSpiritModule.displayName") as String
    description = project.property("firstSpiritModule.description") as String
    vendor = project.property("firstSpiritModule.vendor") as String
}

/**
 * Ensure compliance with FirstSpirit Module build
 */
tasks.check {
    dependsOn(tasks.checkCompliance)
}

/*
 * Verify gradle.properties values
 */
listOf("firstSpiritModule.moduleName", "firstSpiritModule.displayName", "firstSpiritModule.vendor").forEach {
    if (!project.hasProperty(it) || (project.property(it) as String).isBlank()) {
        throw GradleException("Property '$it' in gradle.properties must not be empty!")
    }
}
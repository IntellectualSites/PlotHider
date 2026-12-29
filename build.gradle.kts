import net.minecrell.pluginyml.bukkit.BukkitPluginDescription
import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import com.diffplug.gradle.spotless.SpotlessPlugin

plugins {
    java
    `java-library`

    alias(libs.plugins.shadow)
    alias(libs.plugins.pluginyml)
    alias(libs.plugins.spotless)
    alias(libs.plugins.minotaur)
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(maxOf(JavaVersion.current().majorVersion.toInt(), 25)))
}

tasks {
    withType<JavaCompile>().configureEach {
        options.release.set(21)
    }

    test {
        useJUnitPlatform()
    }

    withType<AbstractArchiveTask>().configureEach {
        isPreserveFileTimestamps = false
        isReproducibleFileOrder = true
    }
}

configurations.compileClasspath {
    attributes.attribute(TargetJvmVersion.TARGET_JVM_VERSION_ATTRIBUTE, 25)
}

version = "7.0.1-SNAPSHOT"

repositories {
    mavenCentral()
    maven { url = uri("https://repo.papermc.io/repository/maven-public/") }
    maven { url = uri("https://maven.enginehub.org/repo/") }
}

dependencies {
    compileOnly(libs.paper)
    compileOnly(libs.plotsquaredCore)
    compileOnly(libs.plotsquaredBukkit) { isTransitive = false }
    compileOnly(libs.protocollib)
    compileOnly(libs.worldedit)
    implementation(libs.bstatsBukkit)
    implementation(libs.bstatsBase)
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.launcher)
}

spotless {
    java {
        licenseHeaderFile(rootProject.file("HEADER.txt"))
        target("**/*.java")
        endWithNewline()
        trimTrailingWhitespace()
        removeUnusedImports()
    }
}

bukkit {
    name = "PlotHider"
    main = "com.plotsquared.plothider.PlotHiderPlugin"
    authors = listOf("Empire92", "dordsor21")
    apiVersion = "1.21.11"
    description = "Hide plots from other players"
    version = rootProject.version.toString()
    depend = listOf("ProtocolLib", "PlotSquared")
    website = "https://modrinth.com/plugin/plothider"

    permissions {
        register("plots.plothider.bypass") {
            default = BukkitPluginDescription.Permission.Default.OP
        }
    }
}

tasks.named<ShadowJar>("shadowJar") {
    archiveClassifier.set(null as String?)
    relocate("org.bstats", "com.plotsquared.plothider.metrics")
    // PlotSquared ships a relocated copy of adventure, its API has to be called with those types.
    relocate("net.kyori.adventure", "com.plotsquared.core.configuration.adventure")
    dependencies {
        include(dependency("org.bstats:bstats-base"))
        include(dependency("org.bstats:bstats-bukkit"))
    }
    minimize()
}

tasks.named("build").configure {
    dependsOn("shadowJar")
}

val supportedVersions = listOf("1.21.11", "26.1.2", "26.2", "26.3", "26.4", "26.4.1")

modrinth {
    token.set(System.getenv("MODRINTH_TOKEN"))
    projectId.set("plothider")
    versionName.set("${project.version}")
    versionNumber.set("${project.version}")
    versionType.set("release")
    uploadFile.set(file("build/libs/${rootProject.name}-${project.version}.jar"))
    gameVersions.addAll(supportedVersions)
    loaders.addAll(listOf("paper", "spigot"))
    syncBodyFrom.set(rootProject.file("README.md").readText())
    changelog.set(System.getenv("RELEASE_CHANGELOG")
            ?: "The changelog is available on GitHub: https://github.com/IntellectualSites/plothider/releases/tag/${project.version}")
}

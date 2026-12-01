import org.jetbrains.intellij.platform.gradle.TestFrameworkType

plugins {
    java
    id("org.jetbrains.intellij.platform") version "2.18.1"
}

group = "io.github.qaz4042"
version = "1.0.1"

val localIdePath = providers.environmentVariable("LOCAL_IDE_PATH").orNull

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

sourceSets {
    main {
        java.setSrcDirs(listOf("src"))
        resources.srcDir(".")
        resources.include("META-INF/**")
    }
    test {
        java.setSrcDirs(listOf("tests"))
        // Compiled separately against the original 3.0.12 binary by build-local.py.
        java.exclude("**/LegacyBinaryTest.java")
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    intellijPlatform {
        if (localIdePath != null) {
            local(localIdePath)
        } else {
            intellijIdea("2026.2.2.1")
        }
        testFramework(TestFrameworkType.Platform)
    }
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(17)
}

intellijPlatform {
    buildSearchableOptions = false
    instrumentCode = true

    publishing {
        token = providers.environmentVariable("JETBRAINS_MARKETPLACE_TOKEN")
    }

    pluginConfiguration {
        ideaVersion {
            sinceBuild = "262"
            untilBuild = provider { null }
        }
    }
}

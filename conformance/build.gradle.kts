plugins {
    id("org.jetbrains.kotlin.jvm")   // applied without version — Kotlin plugin is already on the classpath
    application
    id("com.vanniktech.maven.publish") version "0.37.0"   // publish as a separate free artifact
}

// PUBLIC, open-source companion to the ruleset: the clause map + conformance generator. Reads the
// engine's Findings JSON and produces EN 301 549 / EAA compliance artifacts — all local, all free.
// A dormant FeatureGate (see FeatureGate.kt) lets specific features flip to a paid tier later
// without restructuring; today monetization is OFF, so everything is unlocked.
// Published as io.github.pardip235:composea11ylint-conformance.

group = "io.github.pardip235"
version = "0.1.0"

dependencies {
    implementation("com.google.code.gson:gson:2.11.0")     // JSON read/write; no Gradle plugin needed
    implementation("org.apache.poi:poi-ooxml:5.3.0")       // .xlsx workbook generation
}

testing {
    suites {
        named<JvmTestSuite>("test") {
            useJUnitJupiter()
        }
    }
}

application {
    mainClass.set("com.setertek.composea11ylint.conformance.MainKt")
}

// Published to Maven Central as a separate free artifact (same secrets/flow as :rules — see RELEASING.md).
mavenPublishing {
    publishToMavenCentral()
    signAllPublications()
    coordinates("io.github.pardip235", "composea11ylint-conformance", version.toString())
    pom {
        name.set("ComposeA11yLint Conformance")
        description.set(
            "EN 301 549 / EAA conformance reports, Accessibility Statement drafts and .xlsx trackers " +
                "generated locally from ComposeA11yLint findings.",
        )
        inceptionYear.set("2026")
        url.set("https://github.com/Pardip235/ComposeA11yLint")
        licenses {
            license {
                name.set("The Apache License, Version 2.0")
                url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                distribution.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
            }
        }
        developers {
            developer {
                id.set("Pardip235")
                name.set("Pardip")
                url.set("https://github.com/Pardip235")
            }
        }
        scm {
            url.set("https://github.com/Pardip235/ComposeA11yLint")
            connection.set("scm:git:git://github.com/Pardip235/ComposeA11yLint.git")
            developerConnection.set("scm:git:ssh://git@github.com/Pardip235/ComposeA11yLint.git")
        }
    }
}

// Gradle task wrapper around the CLI, so the generator runs via Gradle too.
//   ./gradlew :conformance:generateConformance -Pfindings=<path to composea11y.json> \
//       [-Pmeta=<path to project-meta.json>] [-PoutDir=<output dir>]
tasks.register<JavaExec>("generateConformance") {
    group = "verification"
    description = "Generate EN 301 549 / EAA conformance docs from a ComposeA11yLint findings JSON."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("com.setertek.composea11ylint.conformance.MainKt")

    // Read -P properties at configuration time (config-cache friendly).
    val findings = providers.gradleProperty("findings")
    val meta = providers.gradleProperty("meta")
    val outDir = providers.gradleProperty("outDir")

    argumentProviders.add {
        val f = findings.orNull
            ?: throw GradleException(
                "Provide -Pfindings=<path to composea11y.json>. " +
                    "Optional: -Pmeta=<project-meta.json>, -PoutDir=<dir> (default: build/conformance).",
            )
        listOf(f, meta.orNull ?: "-", outDir.orNull ?: "build/conformance")
    }
}

// Snapshot the current findings into a dated history/ evidence bundle and refresh the trend report.
//   ./gradlew :conformance:snapshotConformance -Pfindings=<path> [-Pmeta=<path>] [-PhistoryDir=<dir>]
tasks.register<JavaExec>("snapshotConformance") {
    group = "verification"
    description = "Snapshot findings into <historyDir>/<date>/ (findings + docs) and update trend.md."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("com.setertek.composea11ylint.conformance.MainKt")

    val findings = providers.gradleProperty("findings")
    val meta = providers.gradleProperty("meta")
    val historyDir = providers.gradleProperty("historyDir")

    argumentProviders.add {
        val f = findings.orNull
            ?: throw GradleException("Provide -Pfindings=<path to composea11y.json>. Optional: -Pmeta, -PhistoryDir.")
        listOf("snapshot", f, meta.orNull ?: "-", historyDir.orNull ?: "history")
    }
}

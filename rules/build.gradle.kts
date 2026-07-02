plugins {
    // Apply WITHOUT a version: the Kotlin Gradle plugin is already on the build classpath
    // (brought in by AGP / the Compose plugin in the root build). Requesting an explicit
    // version here fails with "already on the classpath with an unknown version".
    id("org.jetbrains.kotlin.jvm")
    // Handles Maven Central (Central Portal) publishing: sources + javadoc jars, signing, upload.
    id("com.vanniktech.maven.publish") version "0.37.0"
}

group = "io.github.pardip235"
version = "0.2.0"

// Pure Kotlin/JVM module — NO Android dependencies. This mirrors detekt's own
// detekt-sample-extensions build. In particular there is intentionally NO `jvmToolchain(...)`:
// pinning a toolchain stamps `org.gradle.jvm.version` on this module's configurations, and detekt
// 2.0-alpha's published variants don't satisfy that constraint — which surfaces as
// "No matching variant of dev.detekt:detekt-api ... was found". Let the build JDK drive it instead.
dependencies {
    // detekt provides detekt-api at runtime when the ruleset jar is loaded.
    compileOnly(libs.detekt.api)
    // detekt-test brings detekt-api transitively for the test compile/runtime classpath.
    testImplementation(libs.detekt.test)
}

testing {
    suites {
        named<JvmTestSuite>("test") {
            useJUnitJupiter()
        }
    }
}

// ---- Maven Central publishing (Central Portal) --------------------------------------------------
// Credentials/signing are read from Gradle properties, supplied in CI as environment variables:
//   ORG_GRADLE_PROJECT_mavenCentralUsername / ...Password       (Central Portal user token)
//   ORG_GRADLE_PROJECT_signingInMemoryKey / ...KeyPassword      (GPG private key + passphrase)
// So local `./gradlew :rules:test` needs none of them.
mavenPublishing {
    publishToMavenCentral()      // uploads to a Central Portal deployment (you click "Publish" in the UI)
    signAllPublications()
    coordinates("io.github.pardip235", "composea11ylint", version.toString())
    pom {
        name.set("ComposeA11yLint")
        description.set("Build-time Jetpack Compose accessibility detekt ruleset.")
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

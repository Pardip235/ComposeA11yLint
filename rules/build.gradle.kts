plugins {
    // Apply WITHOUT a version: the Kotlin Gradle plugin is already on the build classpath
    // (brought in by AGP / the Compose plugin in the root build). Requesting an explicit
    // version here fails with "already on the classpath with an unknown version".
    id("org.jetbrains.kotlin.jvm")
    // Built-in plugins only — no external plugin resolution, so the test build stays green.
    `maven-publish`
    signing
}

group = "io.github.pardip235"
version = "0.1.0"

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

// ---- Publishing (Maven Central + local). Publish tasks never run during `test`. ----

java {
    withSourcesJar()
}

// Empty javadoc jar (Central requires one). Registered without running the `javadoc` task so a
// Kotlin-only module can't fail with "no source files". Swap for Dokka output when desired.
val javadocJar by tasks.registering(Jar::class) {
    archiveClassifier.set("javadoc")
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
            artifact(javadocJar)
            artifactId = "composea11ylint"
            pom {
                name.set("ComposeA11yLint")
                description.set("Build-time Jetpack Compose accessibility detekt ruleset.")
                url.set("https://github.com/Pardip235/ComposeA11yLint")
                licenses {
                    license {
                        name.set("The Apache License, Version 2.0")
                        url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                    }
                }
                developers {
                    developer {
                        id.set("Pardip235")
                        name.set("Pardip")
                    }
                }
                scm {
                    url.set("https://github.com/Pardip235/ComposeA11yLint")
                    connection.set("scm:git:git://github.com/Pardip235/ComposeA11yLint.git")
                    developerConnection.set("scm:git:ssh://git@github.com/Pardip235/ComposeA11yLint.git")
                }
            }
        }
    }
    repositories {
        // Remote target is driven entirely by env vars so no secrets live in the repo.
        // See RELEASING.md; for the modern Central Portal you may prefer the vanniktech plugin.
        maven {
            name = "centralPortal"
            url = uri(System.getenv("MAVEN_CENTRAL_URL") ?: "https://central.sonatype.com/api/v1/publisher/upload")
            credentials {
                username = System.getenv("MAVEN_CENTRAL_USERNAME")
                password = System.getenv("MAVEN_CENTRAL_PASSWORD")
            }
        }
    }
}

signing {
    val signingKey: String? = System.getenv("SIGNING_KEY")
    val signingPassword: String? = System.getenv("SIGNING_PASSWORD")
    // Only sign when a key is provided (CI release), so local builds/tests need no key.
    if (!signingKey.isNullOrBlank()) {
        useInMemoryPgpKeys(signingKey, signingPassword)
        sign(publishing.publications["maven"])
    }
}

rootProject.name = "yggraLib-velocity"

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

include(
    "api",
    "bootstrap",
)
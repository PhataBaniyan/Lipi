// A spatial index with no dependencies and nothing Folio-specific, so it can be reused or published on its own.
plugins {
    alias(libs.plugins.kotlinJvm)
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    testImplementation(libs.kotlin.test)
}

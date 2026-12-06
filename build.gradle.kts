import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.hot.reload)
    alias(libs.plugins.ktfmt.gradle)
}

group = "io.github.t45k"

version = "1.0-SNAPSHOT"

sourceSets.main {
    kotlin.srcDirs("src/main/kotlin", "src/main/sample")
}

kotlin {
    jvmToolchain {
        languageVersion = JavaLanguageVersion.of(21)
        @Suppress("UnstableApiUsage")
        vendor = JvmVendorSpec.JETBRAINS
    }
}

repositories {
    mavenCentral()
    google()
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(libs.navigation3.ui)

    implementation(libs.highlights)
    implementation(libs.pdfbox)
    testImplementation(libs.kotlin.test)
}

ktfmt {
    kotlinLangStyle()
}

compose.desktop {
    application {
        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "slidekt"
            packageVersion = "1.0.0"
        }
        mainClass = "MainKt"
    }
}

import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
	application
	kotlin("jvm") version "2.4.21"
	kotlin("plugin.serialization") version "2.4.21"
}

group = "wiresegal.wob"
version = "2.0-SNAPSHOT"

repositories {
	mavenCentral()
}

dependencies {
	implementation(platform("io.ktor:ktor-bom:3.4.4"))
	implementation("dev.kord:kord-core:0.18.1")
	implementation("org.slf4j:slf4j-simple:2.0.20")
	implementation("org.jsoup:jsoup:1.24.1")
	implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")
	implementation("io.github.mltheuser:khtmltomarkdown:1.0.1")
}

application {
	mainClass = "wiresegal.wob.MainKt"
}

tasks.withType<JavaCompile>().configureEach {
	options.release = 21
}

kotlin {
	compilerOptions {
		jvmTarget = JvmTarget.JVM_21
		freeCompilerArgs.addAll(
			"-Xcollection-literals",
			"-Xcontext-sensitive-resolution",
			"-Xname-based-destructuring=name-mismatch",
		)
	}
}

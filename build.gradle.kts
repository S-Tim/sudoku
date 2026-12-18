plugins {
    application
    kotlin("jvm") version "2.4.21"
}

group = "io.github.s-tim"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

application {
    mainClass.set("sudoku.cli.SudokuCliKt")
    applicationDistribution.from("LICENSE", "COPYING", "COPYING.LESSER")
}

dependencies {
    implementation("com.googlecode.lanterna:lanterna:3.1.3")
    testImplementation(kotlin("test"))
}

java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

kotlin {
    jvmToolchain(25)
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_1_8)
        freeCompilerArgs.add("-Xjdk-release=8")
    }
}

tasks.test {
    useJUnitPlatform()
}
tasks.register<JavaExec>("benchmark") {
    group = "verification"
    description = "Measure solving and minimal puzzle generation"
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass.set("sudoku.BenchmarkKt")
}

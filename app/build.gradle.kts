plugins {
    id("battleships.kotlin-conventions")
    application
}

dependencies {
    implementation(project(":engine"))
    implementation(project(":bot"))
}

application {
    mainClass = "io.github.piotrpanawas.battleships.app.MainKt"
}

// The game log is written into the working directory, which should be the repository root.
tasks.named<JavaExec>("run") {
    workingDir = rootDir
}

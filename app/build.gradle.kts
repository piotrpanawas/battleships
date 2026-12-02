plugins {
    id("battleships.kotlin-conventions")
    application
}

dependencies {
    implementation(project(":engine"))
    implementation(project(":bot"))
}

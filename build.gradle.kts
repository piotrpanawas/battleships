plugins {
    id("battleships.coverage-aggregation")
}

dependencies {
    kover(project(":bot"))
    kover(project(":engine"))
    kover(project(":app"))
}

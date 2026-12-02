// The bot is copied into the tournament engine as source code, so it may depend only on the
// tournament API and the Kotlin standard library. `verifyBotIsStandalone` enforces that in `check`.
plugins {
    id("battleships.kotlin-conventions")
}

dependencies {
    implementation(project(":tournament-api"))
}

val verifyBotIsStandalone =
    tasks.register("verifyBotIsStandalone") {
        group = LifecycleBasePlugin.VERIFICATION_GROUP
        description = "Fails if the bot depends on anything other than the tournament API and the Kotlin stdlib."
        val runtimeArtifacts = configurations.runtimeClasspath.flatMap { it.incoming.artifacts.resolvedArtifacts }
        inputs.files(configurations.runtimeClasspath)
        doLast {
            val forbidden =
                runtimeArtifacts
                    .get()
                    .map { it.id.componentIdentifier }
                    .filterIsInstance<ModuleComponentIdentifier>()
                    .filterNot { it.group == "org.jetbrains.kotlin" || it.group == "org.jetbrains" }
            check(forbidden.isEmpty()) {
                "The bot must stay dependency-free, but it depends on: ${forbidden.joinToString { it.displayName }}"
            }
        }
    }

tasks.named("check") {
    dependsOn(verifyBotIsStandalone)
}

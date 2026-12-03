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
        // compileClasspath catches compileOnly, runtimeClasspath catches runtimeOnly.
        val classpaths = listOf(configurations.compileClasspath, configurations.runtimeClasspath)
        val artifacts = classpaths.map { classpath -> classpath.flatMap { it.incoming.artifacts.resolvedArtifacts } }
        classpaths.forEach { inputs.files(it) }

        doLast {
            val forbidden =
                artifacts
                    .flatMap { it.get() }
                    .map { it.id.componentIdentifier }
                    .filterNot { id ->
                        when (id) {
                            is ProjectComponentIdentifier -> {
                                id.projectPath == ":tournament-api"
                            }

                            is ModuleComponentIdentifier -> {
                                "${id.group}:${id.module}" in
                                    setOf("org.jetbrains.kotlin:kotlin-stdlib", "org.jetbrains:annotations")
                            }

                            // Anything else, e.g. files("libs/some.jar").
                            else -> {
                                false
                            }
                        }
                    }.distinct()
            check(forbidden.isEmpty()) {
                "The bot must stay dependency-free, but it depends on: ${forbidden.joinToString { it.displayName }}"
            }
        }
    }

tasks.named("check") {
    dependsOn(verifyBotIsStandalone)
}

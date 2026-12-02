// Tournament contract supplied by the organisers. Bot.kt must stay byte-for-byte identical
// to the original, because the tournament engine ships its own copy of this package.
plugins {
    id("battleships.kotlin-conventions")
}

spotless {
    kotlin {
        targetExclude("src/main/kotlin/jd/mg/ships/tournament/api/Bot.kt")
    }
}

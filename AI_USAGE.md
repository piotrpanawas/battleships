# AI usage

Agent: **Claude Code**. I design and review, the agent implements. The prompts below are English summaries of my Polish prompts.

## 1. Decisions before the spec ([PR #5](https://github.com/piotrpanawas/battleships/pull/5))

- **Prompt:** Question me about an MVP: one full bot-vs-bot game with the game log. Cut the scope to fit the time budget of the task.
- **Agent:** Asked 13 questions, each with a recommendation. Found that ship-by-ship random placement can get stuck. Wrote [ADRs](docs/adr/) and extended the [glossary](GLOSSARY.md).
- **Verification:** I reviewed each round and the changed documents. I challenged why some tickets could not run in parallel, and the agent changed the split.
- **Outcome:** I accepted the recommendations and the new split. I changed ADR names from sequence numbers to timestamps, to avoid collisions between developers.

## 2. Dependency gate for the bot ([PR #3](https://github.com/piotrpanawas/battleships/pull/3))

- **Prompt:** Add a check that limits the bot to the stdlib, as you proposed.
- **Agent:** Replaced a check that let some dependencies pass with an allowlist ([bot/build.gradle.kts](bot/build.gradle.kts)). Added forbidden dependencies on purpose, and each one failed the build.
- **Verification:** I reviewed the PR by hand.
- **Outcome:** Accepted without changes.

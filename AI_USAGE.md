# AI usage

Agent: **Claude Code**. I design and review, the agent implements. The prompts below are English summaries of my Polish prompts.

## 1. Do we need Gradle modules? ([PR #3](https://github.com/piotrpanawas/battleships/pull/3))

- **Prompt:** Are the modules our way to block unwanted dependencies? What are the alternatives and the industry standards? Does each of the four modules earn its place?
- **Agent:** Justified each module. Corrected me: `app` is an entry point, not a framework. Found that modules alone do not stop a new dependency, and that our check for the bot had a gap.
- **Verification:** The agent added forbidden dependencies on purpose, and each one failed the build. I reviewed the PR by hand.
- **Outcome:** I kept four modules and had the [check](bot/build.gradle.kts) narrowed to an allowlist.

## 2. Keeping the CLI out of the domain ([PR #5](https://github.com/piotrpanawas/battleships/pull/5))

- **Prompt:** Question me about the MVP design before the spec.
- **Agent:** Proposed that the engine only emits events to a `GameListener`, and that `app` owns the CLI and the log format. The engine gets its clock and randomness from outside, so tests control them.
- **Verification:** I reviewed each round of questions. I challenged why some tickets could not run in parallel.
- **Outcome:** I accepted the design. The agent moved the event types to the first ticket, so the game loop and the log writer could be built in parallel.

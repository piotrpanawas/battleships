# AI usage

Agent: **Claude Code**.

I design and review. The agent implements. The prompts below are the original Polish text, each with an English translation.

## Example 1: decisions before the spec ([PR #5](https://github.com/piotrpanawas/battleships/pull/5))

**Prompt** (`[…]` marks omitted text):

> /mattpocock-skills:grill-with-docs Celem jest MVP jako vertical slice: jedna pełna partia bot vs bot uruchamiana z `app`, z logiem gry w formacie 1:1 z wzorcowym logiem i z najprostszym poprawnym botem (losowe, ale zawsze poprawne rozmieszczenie i strzały). Budżet: ok. 2 h na MVP, potem dopracowanie. […] Pamiętaj, że jest to zadanie rekrutacyjne i jest przewidziane na 2 do 4 godzin, przy czym no już trochę poświęciłem na sam pomysł, więc tnijmy scope w taki sposób po prostu, żeby zmieścić się w założonym czasie.

*Translation: The goal is an MVP as a vertical slice: one full bot-vs-bot game run from `app`, with a game log that matches the sample log 1:1 and the simplest correct bot (random but always valid placement and shots). Budget: about 2 h for the MVP, then refinement. […] Remember that this is a recruitment task planned for 2 to 4 hours, and I have already spent some of that on the idea, so let's cut scope to fit the time.*

**What the agent did**

- Read the task, the contract and the sample log. Asked 13 questions in rounds, each with a recommendation.
- Found a risk: `placeShip` returns one ship at a time with no undo, so random ship-by-ship placement can get stuck. Proposed that the bot plans the whole fleet and restarts on a dead end.
- Proposed a trade-off for the 500 ms limit (measure after the call returns, do not interrupt the thread). Recorded it as an [ADR](docs/adr/20261204_120100_move-time-limit-measured-after-return.md), with the condition to change it.
- Extended [GLOSSARY.md](GLOSSARY.md) and added two [ADRs](docs/adr/).

**How I verified it**

- I reviewed each round of questions and recommendations.
- I challenged the split into tickets: "testowanie manualne mozliwe jest dopiero po kroku 4, zgadza sie? Czemu nie moze isc rownolegle z reszta?" (*Manual testing is possible only after step 4, right? Why can't it run in parallel with the rest?*) The agent moved the public event types to the first ticket, so the game loop and the log could be built in parallel.
- I noticed a merge conflict in the PR.
- I read the changes to the glossary and the ADRs.

**What I accepted or changed**

- Accepted the recommendations for questions 1–12 and the corrected ticket split (question 13).
- Changed ADR names from sequence numbers to timestamps, so that two developers do not pick the same number: "aby zaczynały się od daty z godziną" (*they should start with the date and time*).

## Example 2: dependency gate for the bot ([PR #3](https://github.com/piotrpanawas/battleships/pull/3))

The bot is copied into the tournament engine as source code. The build has a check, `verifyBotIsStandalone`, in [bot/build.gradle.kts](bot/build.gradle.kts).

While we discussed the modules, the agent found that the check let project dependencies and `compileOnly` dependencies pass.

**Prompt** (my reply)

> No, brzmi spoko. I tak, jeżeli treść zadania wspomina o samej std.lib, to też dodajmy taki check, nie? Czyli tak jak mówisz, zawęźmy to.

*Translation: Sounds good. And yes, if the task mentions only the stdlib, let's add such a check too, right? So, as you say, let's narrow it.*

**What the agent did**

- Replaced the rule with an allowlist: `:tournament-api`, `kotlin-stdlib`, `org.jetbrains:annotations`.
- Corrected my premise: the task does not name the stdlib. It says that no additional libraries may be needed.
- Added forbidden dependencies on purpose (`:engine`, Guava, `kotlin-reflect`, a local JAR). Each one failed the check.

**How I verified it**

- I reviewed the PR by hand. I had no remarks.

**What I accepted or changed**

- Accepted the allowlist, limited to the stdlib.

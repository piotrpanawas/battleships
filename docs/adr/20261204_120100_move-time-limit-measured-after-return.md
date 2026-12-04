# The move time limit is measured after the bot returns

The engine times each `placeShip`/`chooseShot` call with an injected clock and declares a forfeit when the call exceeded the move time limit, instead of running bots on a separate thread and cancelling them at the deadline. Games are local and play our own bots, so a bot that never returns is not a realistic risk, while the measured approach stays single-threaded and fully deterministic in tests.

## Consequences

A bot that hangs forever would hang the program. If the engine ever runs untrusted bots, switch to an executor with `Future.get(timeout)`.

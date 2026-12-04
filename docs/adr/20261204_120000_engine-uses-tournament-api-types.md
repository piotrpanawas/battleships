# The engine uses the tournament API types as its domain model

The engine works directly with `Position`, `ShipPlacement`, `Direction`, `Shot` and `ShotResult` from `jd.mg.ships.tournament.api` instead of defining its own types and mapping between them. The contract is fixed by the organisers and already describes the game precisely, so one vocabulary across bot, engine and app beats an anti-corruption layer that would only copy fields. Engine-only concepts the contract lacks (board state, fleet, game events) get their own types.

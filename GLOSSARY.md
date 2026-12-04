# Battleships

A local Battleships game between two bots, and the bot we submit to the organisers' tournament.

## Players and game

**Game**:
One match between two bots, from the first ship placement to game over. One program run plays exactly one Game.
_Avoid_: Match, round

**Player 1 / Player 2**:
The two seats in a Game. The Game Log is always written from Player 1's perspective; Player 2 is "the enemy".
_Avoid_: Home/away, us/them

**Bot**:
An implementation of the tournament `Bot` contract that decides placements and shots for one Player. A fresh instance plays each Game.
_Avoid_: AI, agent, strategy (when meaning the whole bot)

**Competition Bot**:
The single Bot class we hand over to the tournament; it is copied into the organisers' engine as source.

**Seed**:
The number from which all randomness of one Game is derived (who shoots first and both Bots' choices), so that a Game can be replayed.

## Fleet and placement

**Fleet**:
The ten ships of one Player: one of size 5, two of size 4, three of size 3, four of size 2.

**Ship Placement**:
A ship's size, first cell (Position) and Direction. HORIZONTAL extends right (x+), VERTICAL extends down (y+).
_Avoid_: Ship position (Position is only the first cell)

**Placement Phase**:
The part of a Game in which each Player in turn places its whole Fleet one ship at a time, Player 1 first.

**Adjacent**:
Sharing an edge. Ships may not be Adjacent or overlap; touching only at corners is allowed.

## Shooting

**Shot**:
One Player's attempt at one not-yet-shot cell of the enemy board, resolved as MISS, HIT or SUNK.
_Avoid_: Move (Move also covers placements), attack, guess

**Turn**:
One valid Shot by one Player; Turns always alternate, a hit gives no extra Turn.

**First Shooter**:
The Player who takes the first Turn, chosen at random after the Placement Phase.

**Sunk Ship**:
A ship all of whose cells have been hit; its exact Ship Placement is revealed to the shooter.

## Rule enforcement

**Move**:
A single Bot answer: a Ship Placement or a Shot.

**Invalid Move**:
A Move the rules reject (illegal placement, already-shot or off-board cell, or the Bot throwing). The same Player retries.

**Forfeit**:
Losing a Game by breaking the rules: three consecutive Invalid Moves or a Move that took longer than 500 ms.

## Output

**Game Log**:
The `ships-game-yyyyMMdd-HHmmss.log` file of one Game, written from Player 1's perspective in the format of the organisers' sample log.
_Avoid_: Log (alone; ambiguous with diagnostics)

**Diagnostics**:
Messages for the developer on stderr (Seed, rejected Moves with reasons, Forfeit cause); never part of the Game Log.

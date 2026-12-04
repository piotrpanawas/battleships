# Battleships

A two-player Battleships game played by bots against the tournament contract (`Bot.kt`). Names in `code` refer to types and members of that contract.

## Language

### Participants

**Player**:
One of the two sides of a game, each with its own board and fleet.
_Avoid_: opponent (except relative to a given player), user

**Player 1 / Player 2**:
The two players of a game, told apart by seat. The game log is written from player 1's perspective; player 2 is "the enemy" there.
_Avoid_: home/away, us/them

**Bot** (`Bot`):
A program that makes every move for a player. A new bot instance plays each game.
_Avoid_: AI, agent, engine

**Competition bot**:
The one bot we hand over to the tournament; it is copied into the organisers' engine as source code.
_Avoid_: main bot, our bot

### Board and fleet

**Board**:
A player's 10 × 10 grid of positions.
_Avoid_: grid, map, field

**Position** (`Position`):
A cell on the board, given as `(x, y)` = (column, row), with `(0, 0)` at the top-left and `(9, 9)` at the bottom-right.
_Avoid_: cell, coordinate, square

**Ship**:
A straight line of consecutive positions. Its size is the number of positions it occupies.
_Avoid_: vessel, boat

**Fleet**:
All ships of one player: one of size 5, two of size 4, three of size 3 and four of size 2.
_Avoid_: ships set, navy

**Direction** (`Direction`):
The way a ship extends from its position: `HORIZONTAL` towards increasing x, `VERTICAL` towards increasing y.
_Avoid_: orientation, axis

**Ship placement** (`ShipPlacement`):
A ship's size, position and direction, where the position is the ship's first cell.
_Avoid_: deployment, layout

### Validity

**Valid placement**:
A ship placement of a still unplaced size that lies fully on the board and neither overlaps nor shares an edge with an already accepted ship. Touching at corners is allowed.
_Avoid_: legal placement

**Valid fleet**:
A fleet that contains exactly the required ships, each in a valid placement.
_Avoid_: complete fleet

### Play

**Game**:
A single contest between two players, from placing fleets to a win or loss.
_Avoid_: match, round, battle

**Move**:
One answer requested from a bot: a ship placement (`placeShip`) or a shot (`chooseShot`).
_Avoid_: action, step

**Turn**:
A player's opportunity to make one valid shot. Turns always alternate, whatever the shot result.
_Avoid_: round

**Placement phase**:
The part of a game before the first shot, in which each player places its whole fleet one ship at a time, player 1 first.
_Avoid_: setup

**Draw**:
The random choice of the player who shoots first, made after the placement phase.
_Avoid_: coin toss, first shooter

**Seed**:
The number from which all randomness of one game is derived (the draw and both bots' choices), so the game can be replayed.
_Avoid_: random state

**Shot** (`Shot`):
Firing at a position on the opponent's board that the player has not fired at before.
_Avoid_: attack, guess, move

**Shot result** (`ShotResult`):
`MISS` (no ship there), `HIT` (a ship was hit and is still afloat) or `SUNK` (the hit sank the ship and reveals its exact placement).
_Avoid_: outcome

**Sunk ship**:
A ship whose every position has been hit.
_Avoid_: destroyed ship, dead ship

### Limits

**Invalid move**:
A ship placement or shot that breaks the rules, or a bot failing to answer at all. The same player tries again, and too many consecutive invalid moves lose the game.
_Avoid_: illegal move, error

**Forfeit**:
Losing a game by breaking the limits rather than by having the whole fleet sunk.
_Avoid_: disqualification, walkover

**Move time limit**:
The maximum time a bot has to make a single move. Exceeding it loses the game.
_Avoid_: timeout

### Output

**Game log** (`ships-game-yyyyMMdd-HHmmss.log`):
The record of one game from player 1's perspective, in the format of the organisers' sample log.
_Avoid_: log (alone), transcript

**Diagnostics**:
Messages for the developer on stderr, such as the seed, rejected moves and the reason for a forfeit. Never part of the game log.
_Avoid_: debug log

# Glossary

Domain terms used in this project. Names in `code` refer to types and members of the tournament contract (`Bot.kt`).

- **Board**: a 10 × 10 grid. Each player has their own board.
- **Position** (`Position`): a cell on the board, given as `(x, y)` = (column, row). `(0, 0)` is the top-left cell and `(9, 9)` the bottom-right one.
- **Ship**: a straight line of consecutive cells. Its size is the number of cells it occupies.
- **Fleet**: the ships of one player: one of size 5, two of size 4, three of size 3 and four of size 2.
- **Direction** (`Direction`): the way a ship extends from its position: `HORIZONTAL` goes right (increasing x), `VERTICAL` goes down (increasing y).
- **Ship placement** (`ShipPlacement`): the size, position and direction of a ship. The position is the ship's first cell.
- **Placement validation**: checking a single ship placement against the ships already accepted. The size must still be unplaced, the whole ship must fit on the board, and it must not overlap or share an edge with another ship. Touching at corners is allowed.
- **Fleet validation**: checking that a complete fleet has exactly the required ships and that every placement is valid.
- **Game**: a single match between two players. Each player places a fleet, then they take turns shooting. It ends when all ships of one player are sunk, or when a player loses by breaking the move limits.
- **Move**: one answer requested from a bot: a ship placement (`placeShip`) or a shot (`chooseShot`).
- **Turn**: one player's opportunity to make a valid shot. A draw decides who shoots first. After each valid shot, including a hit or a sinking one, the turn passes to the opponent.
- **Shot** (`Shot`): firing at a position on the opponent's board that the player has not fired at before.
- **Shot result** (`ShotResult`): `MISS` (no ship at the position), `HIT` (a ship was hit and is still afloat) or `SUNK` (the hit sank the ship). A `SUNK` shot reveals the exact placement of the sunk ship.
- **Sunk ship**: a ship whose every cell has been hit.
- **Invalid move**: a ship placement or shot that breaks the rules. The same player tries again. Three consecutive invalid moves lose the game.
- **Move time limit**: 500 ms for each move. Exceeding it loses the game.

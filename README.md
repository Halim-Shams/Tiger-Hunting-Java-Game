# 捕虎棋 — Tiger Hunting Game (Bǔ Hǔ Qí)

A complete **Java Swing** desktop implementation of the traditional Chinese **Tiger Hunting** board game, built for university-level quality: strict rules, MVC architecture, animations, undo, timer, sounds, and save/load.

## Requirements

- **JDK 17+**
- **Maven 3.8+** (optional; plain `javac` also works — see below)

## Quick Start

### Maven

```bash
cd tiger-hunting-game
mvn test package
java -jar target/tiger-hunting-game-1.0.0.jar
```

Or:

```bash
mvn exec:java
```

### Without Maven

```bash
# Generate sounds (once)
powershell -ExecutionPolicy Bypass -File scripts/generate-sounds.ps1

# Compile
javac -d target/classes -encoding UTF-8 (Get-ChildItem -Recurse src/main/java/*.java).FullName
Copy-Item -Recurse -Force src/main/resources/* target/classes/
jar cfe target/tiger-hunting-game.jar com.tigerhunting.TigerHuntingGame -C target/classes .

java -jar target/tiger-hunting-game.jar
```

## How to Play

1. Choose **Dogs** or **Tiger** (hot-seat labels; **dogs always move first**).
2. Click your piece, then click a **green** highlighted intersection.
3. **Tiger** can capture two dogs by landing between them on a line (Dog–empty–Dog).
4. **Dogs** win by surrounding the tiger (no legal moves) or trapping it in the **TRAP**.
5. **Tiger** wins when **≤2 dogs** remain.

## Features Implemented

| Feature | Status |
|--------|--------|
| 25-point board graph with adjacency | ✅ |
| Exact initial layout (center tiger, 16 outer dogs) | ✅ |
| Legal move highlighting | ✅ |
| Sandwich capture + Figure 6 block | ✅ |
| Auto tiger win at 2 dogs | ✅ |
| Game timer (mm:ss, starts on first move) | ✅ |
| Undo button + **Ctrl+Z** (full turn when possible) | ✅ |
| WAV sounds (move / eat / win) | ✅ |
| Move animation (~250 ms) + capture fade | ✅ |
| Dark Chinese theme (red/gold/black) | ✅ |
| Move history panel | ✅ |
| Rules dialog | ✅ |
| Player side selection | ✅ |
| Save / load (serialized snapshot) | ✅ |
| Confetti on victory | ✅ |
| Unit tests for core rules | ✅ |

## Project Structure

```
src/main/java/com/tigerhunting/
  TigerHuntingGame.java      # Main JFrame
  GameConstants.java
  model/                     # BoardGraph, PieceType, Player, ...
  logic/                     # GameLogic, Move, GameSnapshot
  view/                      # BoardPanel, Theme, animations
  controller/                # GameController
  util/                      # SoundManager, SaveGameUtil
src/test/java/               # GameLogicTest
src/main/resources/
  sounds/                    # move.wav, eat.wav, win.wav
  images/                    # Optional PNG icons (see resources/README.md)
```

## Board Graph (Point IDs)

Row-major IDs on the 5×5 grid (`id = row * 5 + col`), plus **trap apex id 25** above the top row:

```
              25  陷阱 (trap apex)
             / | \
 0 ---  1 ---  2 ---  3 ---  4
 5 ---  6 ---  7 ---  8 ---  9
10 --- 11 --- 12 --- 13 --- 14   ← 12 = center / tiger start
15 --- 16 --- 17 --- 18 --- 19
20 --- 21 --- 22 --- 23 --- 24
```

- **Trap (陷阱)**: point **25** (apex of the mountain extension)
- **Tiger start**: point **12** (grid center)
- Trap apex neighbors: **0, 2, 4**; grid uses 8-way connectivity

Initial dogs: `0,1,2,3,4,5,9,10,14,15,19,20,21,22,23,24`

## Keyboard Shortcuts

- **Ctrl+Z** — Undo
- **Ctrl+R** — New game

## License

Educational / project submission use.

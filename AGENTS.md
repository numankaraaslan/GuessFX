# AGENTS.md

Instructions for AI coding agents working on this repository.

**Start every session by reading [README.md](README.md)**: what the game is, its rules, controls and settings, and
how it is built and released.

GuessFX is a color code-breaking puzzle for one player (find the hidden row of colored pegs from the clues), written
in Java 25 with JavaFX 27: one screen, overlays on top of it, no other dependencies.

## Build and run

- `mvn javafx:run` starts the game.
- `mvn -DskipTests package` builds the runnable jar `target/GuessFX.jar`.
- There are no automated tests.
- A game started with `mvn javafx:run` loads its classes from `target/classes`, so rebuilding into `target/` (above
  all `mvn clean`) while it's open crashes it. For compile checks, build into another folder:
  `mvn -q -DskipTests -Dguess.buildDir=<another folder> compile`.
- `Main` must stay a plain class that calls `Application.launch(GuessApp.class)`. If the jar's main class extends
  `Application`, `java -jar` and the packaged apps fail with "JavaFX runtime components are missing".

## Code map

All code is under `src/main/java/com/numankaraaslan/guess/`.

| Where | What |
| --- | --- |
| `game/GameSettings` | The options of a game, with their ranges and defaults. |
| `game/Rules` | Scoring, what a guess and a code may hold, random codes. |
| `game/Game` | One game: the code, the guesses, the status, what the cheats gave away (crossed-out colors, revealed pegs) and how many were used. |
| `game/Draft` | The row being filled: its pegs, the pinned spots and the selected spot. |
| `game/Peg`, `Feedback`, `Guess`, `GameStatus` | Small value types. |
| `ui/GuessApp` | The JavaFX application: the window, the stylesheets, F11. |
| `ui/GameScreen` | The one screen and its controller: layout, game flow, keyboard, overlays. |
| `ui/BoardView`, `RowView`, `PegView`, `ClueView`, `ClueMarker` | The board and its pieces. |
| `ui/PalettePanel`, `StatusCard`, `PegColors` | The palette (the blank, then the colors) and what the cheat crossed out, the status card, the names and order of the peg colors. |
| `ui/MenuPanel`, `HowToPanel`, `Dialogs`, `Stepper` | The overlays and their controls. |
| `ui/OverlayLayer`, `Overlay` | The stack of overlays on top of the screen. |
| `ui/FitPane`, `Scrolling`, `Animations`, `Confetti`, `Ui`, `Texts`, `Icons` | Scaling, scroll panes, animations, the confetti of a win, small helpers, the drawn icons (padlock, light bulb). |
| `src/main/resources/.../css/app.css` | The colors of both themes; buttons, check boxes, scroll bars, overlays. |
| `src/main/resources/.../css/game.css` | The board, pegs, clues, palette, cards, menu, how to play. |
| `src/main/resources/.../images/guessfx-icon.png`, `packaging/guessfx-icon.ico` | The app icon: the PNG is the window icon and the macOS and Linux app icon, the ICO the Windows exe icon. |

## Java conventions

- No `var`: always write the type.
- No method references (`::`) and no lambdas: use anonymous or named inner classes. A single-line stream operation is
  the only exception.
- No fully qualified class names: use imports.
- One statement per line: don't break a statement across lines.
- No inline styles (`setStyle`): colors, fonts and effects go in the CSS files. Sizes the layout computes with (peg
  radius, row height, column widths) are constants in the Java classes.
- Braces on their own lines, 4 spaces. Match the formatting of the file you edit.

## Rules not to break

- The `game` package never uses JavaFX.
- The screen changes the game only through `Game` and `Draft`. The secret code can only be read once the game is over
  (`Game.code()` throws before), so the screen can't leak it. The cheats are the only way to learn something about it
  before that, and only what the player asked for: `Game.crossOut` names one color that isn't in the code, and
  `Game.revealPeg` turns over one peg, which `Game.codePeg` then reads (it throws for a hidden one). Revealing the last
  hidden peg gives up the game, like Solve. In hard mode (`GameSettings.hard`) `Game` refuses both cheats, and the
  screen keeps their buttons disabled; Solve and pins still work.
- An empty spot (`Peg.EMPTY`) is the blank. Any row can be played as a guess, even an empty one: spots may stay empty
  and colors may repeat, whatever the settings. The settings only shape the code (`Rules.isCode`): empty spots only
  with blanks on, and without duplicates no value twice (so at most one empty spot).
- A crossed-out color can't be played: `Game.guess` refuses it, it leaves the active row, pinned spots too
  (`Draft.crossOut`), and its palette item, its key and its pegs in earlier rows do nothing.
- The palette's Blank (key Space, or an empty spot of an earlier row) puts `Peg.EMPTY` and moves the selection on,
  like a color; it's grayed out with blanks off. With blanks on, the cross-out cheat may also pick the blank, when the
  code has no empty spot: then Blank, Space and the empty spots of earlier rows do nothing and pinned empty spots are
  unpinned, but empty spots stay playable (`Game.guess` never refuses them). The blank has its own flag
  (`Peg.EMPTY` is -1, so it never indexes the per-color arrays).
- Played guesses are final: only the row being filled can change.
- A pin is only the player's claim: nothing checks it against the code or hints whether it's right. A pinned spot
  keeps its peg until it's unpinned (or its color is crossed out), the selection skips it, and pins carry over into
  the next row (`Draft.next()`).
- The keyboard belongs to the game: buttons and check boxes are made with `Ui` and never take the focus, and
  `GameScreen` handles the keys in a scene event filter. Since any row can be played, Enter and Esc act once per press
  (holding them doesn't repeat), and Guess ignores a second press within half a second, so a held key or a
  double-click can't waste guesses on empty rows.
- The screen doesn't instruct the player: the status card only reports where the game stands, and the rules live in
  How to play.
- Every color is a looked-up color, defined on `.root` (light) and again on `.root.theme-dark` (dark mode) in
  `app.css`; new colors go in both. The peg colors are the exception: they're in `game.css`, the same in both themes,
  and their names and order are in `PegColors`. For more colors, add them to both, then raise
  `GameSettings.MAX_COLORS`. The tooltips and the spot menu (the right-click menu of a spot) are windows of their own,
  outside `.root` and the canvas: they have plain colors in `app.css`, and `GameScreen` gives the menu `menu-dark` in
  dark mode.
- The screen is laid out on a fixed 1920×1080 canvas that `FitPane` scales to the window, so all sizes are canvas
  pixels.
- Big text is a requirement: body text 24px on the canvas, nothing under 18px, and high contrast in both themes.

## Docs

- When the rules, controls or settings change, update README.md and the How to play text in `HowToPanel`.

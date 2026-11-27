# GuessFX

A color code-breaking puzzle for one player, written in Java with JavaFX. The computer hides a secret row of colored
pegs. Guess it: after every guess, clues tell you how many pegs are the right color in the right spot, and how many are
a right color in the wrong spot. Crack the code before the rows run out.

## Screenshots

![The menu at start-up](screenshots/menu.png)

*The menu at start-up, with the settings of the next game.*

![A game in progress](screenshots/game.png)

*A game in progress. Every guess gets its clues on the right, and the code waits at the top.*

![A win, with confetti](screenshots/won-confetti.png)

*You cracked it! Every win rains confetti in the colors of the game.*

![The menu after a win](screenshots/won.png)

*The menu after a win: the code you found, and the settings of the next game.*

![Dark mode](screenshots/dark-mode.png)

*Dark mode.*

## How to play

- The secret code is a row of pegs: 4 pegs out of 7 colors by default.
- Fill the active row and press **Guess**. Your guesses fill the board from the bottom up, towards the hidden code at
  the top. Any row can be played: spots may stay empty and colors may repeat.
- With blanks on, **Blank**, first in the palette, works like a color: it leaves the selected spot empty, and the
  selection moves on. Without blanks, it's grayed out.
- Every guess gets one clue per peg, on the right of its row:
  - a **green check** for each peg of the right color in the right spot;
  - a **yellow check** for each peg of a color the code has, but in another spot;
  - an **empty circle** for each peg that earns nothing.

  The clues are counts: greens come first, then yellows, so their order doesn't tell which peg earned which.
- Pin the spots you're sure of: right-click a spot of the active row and choose **Pin**. A pinned spot shows a small
  padlock and keeps its peg, even an empty one. Colors and keys leave it alone, the selection skips it, and it carries
  over into every next row until you choose **Unpin**. The game never tells you whether a pin is right.
- Stuck? There are two cheats, above **Guess**. Both ask first, and every use is counted: the status card shows how
  many you used, and so does the result when you crack the code ("Found in 6 guesses, with 2 cheats"). In hard mode,
  both are off.
  - **Reveal a peg**: the game turns over one of the hidden pegs of the code, picked at random (it may be one you know
    already), and puts a padlock on it. A padlock on an empty hole means that spot of the code is empty. Your active
    row stays as it is. Revealing the last hidden peg ends the game, like **Solve**.
  - **Cross out a color**: the game picks one of the colors the code doesn't have and strikes it through. It can't be
    played any more: it leaves the active row (pinned spots too), and its key and its pegs in earlier rows do nothing.
    With blanks on, it may cross out the blank instead, when the code has no empty spot: then **Blank**, Space and the
    empty spots of earlier rows do nothing, and pinned empty spots get unpinned, but you can still leave spots empty.
    When everything left is in the code, a note under the palette says so, and the button turns off.
- A green check for every peg wins. When the rows run out, the code is revealed.

The **How to play** button in the game explains it all again, with an example.

### Controls

| Action | Mouse | Keyboard |
| --- | --- | --- |
| Put a color in the selected spot | click it in the palette, or click a peg of an earlier row | 1–9, 0 (palette order) |
| Put the blank in the selected spot (with blanks on) | click **Blank** in the palette, or an empty spot of an earlier row | Space |
| Select a spot of the active row | click it | ← → |
| Empty a spot | right-click it, then **Remove** | Backspace, Delete |
| Pin a spot, or unpin it | right-click it, then **Pin** or **Unpin** | |
| Play the active row | **Guess** | Enter |
| Give up and show the code | **Solve** | |
| Cheat: turn over a hidden peg of the code | **Reveal a peg** | |
| Cheat: cross out a color (or the blank) the code doesn't have | **Cross out a color** | |
| Settings and a new game | **Menu** | Esc |
| Full screen | | F11 |

Played guesses are final: only the row you're filling can be changed.

## Settings

The menu opens when the game starts, after every win or loss, and with the **Menu** button or Esc. Its settings are
used by the next **New game**; **Continue** goes back to the current game unchanged. In the menu, Enter means
**Continue** while a game is on, and **New game** otherwise.

| Setting | Range | Default |
| --- | --- | --- |
| Colors | 3–10 | 7 |
| Pegs per row | 3–7 | 4 |
| Guesses | 3–50 | 10 |
| Allow blanks | on / off | off |
| Allow duplicates | on / off | off |
| Hard mode (no cheats) | on / off | off |

The − and + buttons step by one; Guesses also has −5 and +5 for its wide range. The board scrolls when its rows don't
fit.

Blanks and duplicates only shape the code: in every game, your guesses may leave spots empty and repeat colors.

- **Blanks**: the code may have empty spots. An empty spot in your guess (left empty, or filled with **Blank**) is the
  blank: it earns clues just like a color. Even a completely empty row can be played: it earns a green check for every
  empty spot of the code. Without blanks, the code has no empty spots, so an empty spot in a guess earns nothing.
- **Duplicates**: a color, or the empty spot, may appear more than once in the code. Without duplicates, all pegs of
  the code are different, with at most one empty spot. It also takes at least as many colors (an empty spot counting
  as one) as pegs.
- **Hard mode (no cheats)**: Reveal a peg and Cross out a color stay grayed out for the whole game. **Solve** and pins
  still work, and a win says it was in hard mode ("Found in 5 guesses, in hard mode").
- **Dark mode** switches the colors of the whole window. It isn't remembered between launches.

The whole screen scales with the window, so a bigger window means bigger text. F11 makes it full screen.

## Download

Ready-to-play builds for Windows, macOS (Apple Silicon) and Linux are on the
[Releases](https://github.com/numankaraaslan/GuessFX/releases) page. Java is bundled, so there is nothing to install.

- **Windows:** unzip `GuessFX-<version>-windows-x64.zip` and run `GuessFX\GuessFX.exe`. SmartScreen may warn that the
  app is unrecognized because it isn't signed: click *More info*, then *Run anyway*.
- **macOS:** unzip `GuessFX-<version>-macos-arm64.zip` and open `GuessFX.app`. The app isn't signed, so the first time,
  right-click it and choose *Open*, or run `xattr -cr GuessFX.app` in a terminal. Intel Macs can run the game from
  source.
- **Linux:** run `tar -xzf GuessFX-<version>-linux-x64.tar.gz`, then `./GuessFX/bin/GuessFX`. It needs a desktop with
  GTK 3.

## Requirements

To build and run from source:

- JDK 25
- Maven 3.9+

## Run

```bash
mvn javafx:run
```

Or build a single runnable jar:

```bash
mvn -DskipTests package
java -jar target/GuessFX.jar
```

## Technical overview

- Java 25 and JavaFX 27, built with Maven. No other libraries.
- `com.numankaraaslan.guess.game` holds the rules and the state of a game, with no JavaFX in it: the settings, the
  scoring, the secret code, the guesses, and the row being filled.
- `com.numankaraaslan.guess.ui` is the JavaFX side: one screen (`GameScreen`) with the board, the palette and the
  overlays (menu, how to play). It is laid out on a fixed 1920×1080 canvas that `FitPane` scales to the window.
- All looks are in the CSS files under `src/main/resources/com/numankaraaslan/guess/css/`. The light and dark themes
  are two sets of colors in `app.css`. Pegs and clues are drawn with JavaFX shapes.
- `Main` is a plain class that launches `GuessApp`: a jar whose main class is a JavaFX `Application` doesn't start with
  `java -jar` ("JavaFX runtime components are missing").

## Releasing

The downloads are built by GitHub Actions ([release.yml](.github/workflows/release.yml)). To publish a version, push a
tag that starts with `v`:

```bash
git tag v1.0.0
git push origin v1.0.0
```

This builds the game on Windows, macOS and Linux with `jpackage` and attaches the three archives to a new GitHub
Release, with notes generated from the commits.

- The version in the file names comes from the tag. A tag with a suffix, such as `v1.2.0-beta1`, is marked as a
  pre-release. Use version 1.0.0 or higher, because macOS packaging rejects a major version of 0.
- Keep the version in `pom.xml` and `GuessApp.VERSION` (shown in the menu) equal to the tag.
- Only the newest version is kept: publishing a release deletes all older releases and their downloads (their tags
  stay). Publishing a pre-release deletes nothing.
- Running the workflow by hand from the Actions tab builds the same archives and keeps them as workflow artifacts,
  without publishing a release.
- The app icon is `guessfx-icon.png` in `src/main/resources/com/numankaraaslan/guess/images/` (also the window icon)
  and `packaging/guessfx-icon.ico` (Windows: the icon of `GuessFX.exe`).

## License

The source code is released under the [MIT License](LICENSE).

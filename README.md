# Ftyper

A typing-speed test that runs in your terminal. Type the generated words, watch each character turn green or red, and get your speed and accuracy when the timer runs out.

Built in Java 17 with [TamboUI](https://github.com/tamboui/tamboui) for the terminal UI and [Datafaker](https://www.datafaker.net/) for word generation.

## Features

- 60-second typing test with randomly generated English words
- Live per-character feedback (correct / incorrect / untouched)
- Results screen with WPM, accuracy, and correct/incorrect counts
- Restart with a fresh text without leaving the app
- Centered, bordered layout that adapts to the terminal

## Requirements

- JDK 17 or newer
- Maven 3.9 or newer
- A terminal with ANSI color support

## Build and run

The project depends on snapshot artifacts, so the first build needs network access.

```bash
mvn -q compile
mvn -q exec:java -Dexec.mainClass=com.ftyper.App
```

Or build a self-contained jar:

```bash
mvn -q package
java -jar target/ftyper-1.0-SNAPSHOT.jar
```

## Controls

| Screen | Key | Action |
|---|---|---|
| Start | `Enter` | Start the test |
| Start | `Ctrl+C` | Quit |
| Test | Any printable key | Type the highlighted character |
| Test | `Backspace` | Delete the previous character |
| Test | `Ctrl+R` | Restart with a new text |
| Test | `Ctrl+C` | Quit |
| Results | `Left` / `Right` | Select a button |
| Results | `Enter` | Confirm the selection |
| Results | `Ctrl+C` | Quit |

## How it works

The app is a small phase machine:

```text
START --Enter--> BOX --60s--> RESULT --Enter--> BOX / quit
```

1. `TextProvider` generates a list of random words.
2. `TextFormatter` greedily wraps them into display lines that fit the box.
3. `TypingTracker` compares each keystroke against the expected character and records a status per cell.
4. `App` renders the box, colors each character by status, and places the terminal cursor at the current position.
5. When the timer ends, `ResultRender` computes the stats and shows the results screen.

## Project layout

```text
src/main/java/com/ftyper/
├── App.java                 # Entry point, phase machine, event loop
├── Cursor.java              # Shared cursor position
├── display/
│   ├── IPrinter.java
│   └── TextFormatter.java   # Word wrapping
├── log/
│   └── Logger.java          # Debug logging
├── render/
│   ├── IRender.java         # Screen contract
│   ├── StartRender.java
│   ├── ResultRender.java
│   └── TypingRender.java
├── test/
│   └── TypingTracker.java   # Typing model
└── textGenerator/
    ├── IProvider.java
    └── TextProvider.java
```

## Development

Run the test suite with:

```bash
mvn -q test
```

The test suite is currently a placeholder and does not cover the typing model, wrapping, or stats. See `AGENTS.md` for the rules and known issues to keep in mind when contributing.

## Known limitations

This is an early beta. Current gaps:

- WPM does not divide by elapsed time, so the score is not yet a real words-per-minute value.
- The test ends only when the 60-second timer expires; finishing the text does not end the run.
- The results calculation can throw on a short final line.
- Mouse hints are shown, but mouse capture is disabled by default.
- The layout and word wrapping are fixed at startup and do not react to terminal resizes.
- `render/TypingRender.java` is an empty stub, so a clean build currently fails.
- No persistence, configuration, or alternate test modes yet.

## Roadmap

- Correct, time-based WPM and accuracy
- End the test on completion and start the clock on the first keystroke
- Live HUD: time left, WPM, accuracy, progress
- Responsive layout and re-wrapping on resize
- Keyboard-first controls with confirmations for destructive actions
- Test modes: durations, word counts, quotes, punctuation and numbers
- Local history, personal bests, and a config file
- Unit tests for the typing model, wrapping, and stats
=======
# ftyper

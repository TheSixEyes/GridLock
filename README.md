# GridLock

An Android Tic Tac Toe game built with Kotlin and Jetpack Compose, featuring a computer opponent with two difficulty levels and a custom Canvas-drawn game board.

## Features

- **Two difficulty levels** -- Beginner (random moves) and Advanced (strategic AI)
- **Player choice** -- play as X or O from the setup screen
- **Score tracking** -- wins, draws, and losses persist across rounds
- **Custom Canvas board** -- hand-drawn grid lines, X marks, and O circles rendered with Compose Canvas
- **Animated gameplay** -- smooth drawing animations for moves
- **Setup screen** -- choose your marker and difficulty before each game
- **Game over detection** -- highlights the winning line and displays results

## Tech Stack

- Kotlin
- Jetpack Compose (Material Design 3)
- Compose Canvas API (custom drawing)
- Kotlin Coroutines
- Android SDK (API 27+)

## How to Run

1. Open the project in Android Studio
2. Sync Gradle dependencies
3. Run on an emulator or physical device (API 27+)
4. Select your marker (X or O) and difficulty, then play

## Project Structure

```
app/src/main/java/com/example/tictactoe/
├── MainActivity.kt       # Game logic, UI, and AI
└── ui/theme/             # Compose theme files
```

## Author

**Taylor Bethke** — [GitHub (@TheSixEyes)](https://github.com/TheSixEyes)

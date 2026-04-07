package com.example.tictactoe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tictactoe.ui.theme.TicTacToeTheme
import kotlinx.coroutines.delay
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TicTacToeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TicTacToeGame()
                }
            }
        }
    }
}

enum class Player { X, O, NONE }
enum class GameState { SETUP, PLAYING, GAME_OVER }
enum class Difficulty { BEGINNER, ADVANCED }

@Composable
fun TicTacToeGame() {
    var board by remember { mutableStateOf(Array(3) { Array(3) { Player.NONE } }) }
    var gameState by remember { mutableStateOf(GameState.SETUP) }
    var winner by remember { mutableStateOf<Player?>(null) }
    var userWins by remember { mutableIntStateOf(0) }
    var userDraws by remember { mutableIntStateOf(0) }
    var userLosses by remember { mutableIntStateOf(0) }
    var difficulty by remember { mutableStateOf(Difficulty.BEGINNER) }
    var userPlayer by remember { mutableStateOf(Player.X) }
    var isComputerTurn by remember { mutableStateOf(false) }

    val computerPlayer = if (userPlayer == Player.X) Player.O else Player.X

    fun restartGame() {
        board = Array(3) { Array(3) { Player.NONE } }
        winner = null
        gameState = GameState.PLAYING
        isComputerTurn = userPlayer == Player.O
    }

    LaunchedEffect(isComputerTurn, gameState) {
        if (isComputerTurn && gameState == GameState.PLAYING) {
            delay(500)
            val move = when (difficulty) {
                Difficulty.BEGINNER -> getRandomMove(board)
                Difficulty.ADVANCED -> getAdvancedMove(board, computerPlayer, userPlayer)
            }
            if (move != null) {
                board = board.mapIndexed { i, row ->
                    row.mapIndexed { j, cell ->
                        if (i == move.first && j == move.second) computerPlayer else cell
                    }.toTypedArray()
                }.toTypedArray()

                val gameResult = checkWinner(board)
                if (gameResult != null) {
                    winner = gameResult
                    gameState = GameState.GAME_OVER
                    if (gameResult == computerPlayer) {
                        userLosses++
                    } else if (gameResult == userPlayer) {
                        userWins++
                    }
                } else if (isBoardFull(board)) {
                    userDraws++
                    gameState = GameState.GAME_OVER
                }
                isComputerTurn = false
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1E3A8A),
                        Color(0xFF3B82F6)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Text(
                text = "Tic-Tac-Toe",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Wins", fontSize = 16.sp, color = Color.Gray)
                        Text(
                            "$userWins",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF10B981)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Draws", fontSize = 16.sp, color = Color.Gray)
                        Text(
                            "$userDraws",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF3B82F6)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Losses", fontSize = 16.sp, color = Color.Gray)
                        Text(
                            "$userLosses",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFEF4444)
                        )
                    }
                }
            }

            if (gameState == GameState.SETUP) {
                SetupScreen(
                    onStartGame = { selectedDifficulty, playerGoesFirst ->
                        difficulty = selectedDifficulty
                        userPlayer = if (playerGoesFirst) Player.X else Player.O
                        board = Array(3) { Array(3) { Player.NONE } }
                        gameState = GameState.PLAYING
                        isComputerTurn = !playerGoesFirst
                    }
                )
            } else {
                Surface(
                    modifier = Modifier.shadow(4.dp, RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.9f)
                ) {
                    Text(
                        text = "Difficulty: ${if (difficulty == Difficulty.BEGINNER) "Beginner" else "Advanced"}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF1E3A8A),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(12.dp, RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    GameBoard(
                        board = board,
                        onCellClick = { row, col ->
                            if (gameState == GameState.PLAYING && !isComputerTurn &&
                                board[row][col] == Player.NONE
                            ) {
                                board = board.mapIndexed { i, boardRow ->
                                    boardRow.mapIndexed { j, cell ->
                                        if (i == row && j == col) userPlayer else cell
                                    }.toTypedArray()
                                }.toTypedArray()

                                val gameResult = checkWinner(board)
                                if (gameResult != null) {
                                    winner = gameResult
                                    gameState = GameState.GAME_OVER
                                    if (gameResult == userPlayer) {
                                        userWins++
                                    } else if (gameResult == computerPlayer) {
                                        userLosses++
                                    }
                                } else if (isBoardFull(board)) {
                                    userDraws++
                                    gameState = GameState.GAME_OVER
                                } else {
                                    isComputerTurn = true
                                }
                            }
                        }
                    )
                }

                if (gameState == GameState.GAME_OVER) {
                    Card(
                        modifier = Modifier.shadow(4.dp, RoundedCornerShape(12.dp)),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = when (winner) {
                                userPlayer -> Color(0xFF10B981)
                                computerPlayer -> Color(0xFFEF4444)
                                else -> Color(0xFF6B7280)
                            }
                        )
                    ) {
                        Text(
                            text = when (winner) {
                                userPlayer -> "🎉 You Win! 🎉"
                                computerPlayer -> "💻 Computer Wins!"
                                else -> "🤝 It's a Draw!"
                            },
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    Text(
                        text = if (isComputerTurn) "Computer's turn..." else "Your turn",
                        fontSize = 20.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (gameState == GameState.GAME_OVER) {
                        Button(
                            onClick = { restartGame() },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF10B981)
                            ),
                            modifier = Modifier.shadow(4.dp, RoundedCornerShape(12.dp))
                        ) {
                            Text("Play Again", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Button(
                        onClick = {
                            board = Array(3) { Array(3) { Player.NONE } }
                            winner = null
                            gameState = GameState.SETUP
                            isComputerTurn = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color(0xFF1E3A8A)
                        ),
                        modifier = Modifier.shadow(4.dp, RoundedCornerShape(12.dp))
                    ) {
                        Text("Menu", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            userWins = 0
                            userDraws = 0
                            userLosses = 0
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFEF4444)
                        ),
                        modifier = Modifier.shadow(4.dp, RoundedCornerShape(12.dp))
                    ) {
                        Text("Reset Score", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun SetupScreen(onStartGame: (Difficulty, Boolean) -> Unit) {
    var selectedDifficulty by remember { mutableStateOf(Difficulty.BEGINNER) }
    var playerGoesFirst by remember { mutableStateOf(true) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Select Difficulty:",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E3A8A)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedDifficulty == Difficulty.BEGINNER,
                    onClick = { selectedDifficulty = Difficulty.BEGINNER },
                    label = { Text("Beginner") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF3B82F6),
                        selectedLabelColor = Color.White
                    )
                )
                FilterChip(
                    selected = selectedDifficulty == Difficulty.ADVANCED,
                    onClick = { selectedDifficulty = Difficulty.ADVANCED },
                    label = { Text("Advanced") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF3B82F6),
                        selectedLabelColor = Color.White
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "Who goes first?",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E3A8A)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = playerGoesFirst,
                    onClick = { playerGoesFirst = true },
                    label = { Text("I go first (X)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF3B82F6),
                        selectedLabelColor = Color.White
                    )
                )
                FilterChip(
                    selected = !playerGoesFirst,
                    onClick = { playerGoesFirst = false },
                    label = { Text("Computer first (X)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF3B82F6),
                        selectedLabelColor = Color.White
                    )
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { onStartGame(selectedDifficulty, playerGoesFirst) },
                modifier = Modifier
                    .size(200.dp, 50.dp)
                    .shadow(4.dp, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF10B981)
                )
            ) {
                Text("Start Game", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun GameBoard(board: Array<Array<Player>>, onCellClick: (Int, Int) -> Unit) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .padding(16.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val cellSizePx = size.width / 3
                    val row = (offset.y / cellSizePx).toInt()
                    val col = (offset.x / cellSizePx).toInt()
                    if (row in 0..2 && col in 0..2) {
                        onCellClick(row, col)
                    }
                }
            }
    ) {
            val canvasSize = size.minDimension
            val cellSizePx = canvasSize / 3

            // Draw grid lines
            for (i in 1..2) {
                drawLine(
                    color = Color.Black,
                    start = Offset(i * cellSizePx, 0f),
                    end = Offset(i * cellSizePx, canvasSize),
                    strokeWidth = 8f
                )
                drawLine(
                    color = Color.Black,
                    start = Offset(0f, i * cellSizePx),
                    end = Offset(canvasSize, i * cellSizePx),
                    strokeWidth = 8f
                )
            }

            // Draw X's and O's
            board.forEachIndexed { row, rowArray ->
                rowArray.forEachIndexed { col, player ->
                    val centerX = col * cellSizePx + cellSizePx / 2
                    val centerY = row * cellSizePx + cellSizePx / 2
                    val padding = cellSizePx * 0.2f

                    when (player) {
                        Player.X -> {
                            drawLine(
                                color = Color.Blue,
                                start = Offset(centerX - cellSizePx / 2 + padding, centerY - cellSizePx / 2 + padding),
                                end = Offset(centerX + cellSizePx / 2 - padding, centerY + cellSizePx / 2 - padding),
                                strokeWidth = 12f,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = Color.Blue,
                                start = Offset(centerX + cellSizePx / 2 - padding, centerY - cellSizePx / 2 + padding),
                                end = Offset(centerX - cellSizePx / 2 + padding, centerY + cellSizePx / 2 - padding),
                                strokeWidth = 12f,
                                cap = StrokeCap.Round
                            )
                        }
                        Player.O -> {
                            drawCircle(
                                color = Color.Red,
                                center = Offset(centerX, centerY),
                                radius = cellSizePx / 2 - padding,
                                style = Stroke(width = 12f)
                            )
                        }
                        Player.NONE -> {}
                    }
                }
            }
        }
    }


fun checkWinner(board: Array<Array<Player>>): Player? {
    // Check rows
    for (row in board) {
        if (row[0] != Player.NONE && row[0] == row[1] && row[1] == row[2]) {
            return row[0]
        }
    }

    // Check columns
    for (col in 0..2) {
        if (board[0][col] != Player.NONE && board[0][col] == board[1][col] && board[1][col] == board[2][col]) {
            return board[0][col]
        }
    }

    // Check diagonals
    if (board[0][0] != Player.NONE && board[0][0] == board[1][1] && board[1][1] == board[2][2]) {
        return board[0][0]
    }
    if (board[0][2] != Player.NONE && board[0][2] == board[1][1] && board[1][1] == board[2][0]) {
        return board[0][2]
    }

    return null
}

fun isBoardFull(board: Array<Array<Player>>): Boolean {
    return board.all { row -> row.all { it != Player.NONE } }
}

fun getRandomMove(board: Array<Array<Player>>): Pair<Int, Int>? {
    val availableMoves = mutableListOf<Pair<Int, Int>>()
    board.forEachIndexed { row, rowArray ->
        rowArray.forEachIndexed { col, player ->
            if (player == Player.NONE) {
                availableMoves.add(Pair(row, col))
            }
        }
    }
    return if (availableMoves.isNotEmpty()) {
        availableMoves[Random.nextInt(availableMoves.size)]
    } else {
        null
    }
}

fun getAdvancedMove(board: Array<Array<Player>>, computerPlayer: Player, userPlayer: Player): Pair<Int, Int>? {
    // 1. Check if computer can win in next move
    val winningMove = findWinningMove(board, computerPlayer)
    if (winningMove != null) return winningMove

    // 2. Block user from winning
    val blockingMove = findWinningMove(board, userPlayer)
    if (blockingMove != null) return blockingMove

    // 3. Take center if available
    if (board[1][1] == Player.NONE) return Pair(1, 1)

    // 4. Take a corner if available
    val corners = listOf(Pair(0, 0), Pair(0, 2), Pair(2, 0), Pair(2, 2))
    val availableCorners = corners.filter { board[it.first][it.second] == Player.NONE }
    if (availableCorners.isNotEmpty()) {
        return availableCorners[Random.nextInt(availableCorners.size)]
    }

    // 5. Take any available spot
    return getRandomMove(board)
}

fun findWinningMove(board: Array<Array<Player>>, player: Player): Pair<Int, Int>? {
    for (row in 0..2) {
        for (col in 0..2) {
            if (board[row][col] == Player.NONE) {
                val testBoard = board.map { it.clone() }.toTypedArray()
                testBoard[row][col] = player
                if (checkWinner(testBoard) == player) {
                    return Pair(row, col)
                }
            }
        }
    }
    return null
}

package com.rajthota.twoxel

import android.content.Context
import android.graphics.Color.TRANSPARENT
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(TRANSPARENT),
        )
        setContent {
            TwoxelTheme {
                Surface(
                    modifier = Modifier.fillMaxSize().safeDrawingPadding(),
                    color = Background,
                ) {
                    GameScreen()
                }
            }
        }
    }
}

/** Keeps the board across rotation and process death. */
private val BoardSaver = listSaver<Board, Int>(
    save = { it.tiles + it.score },
    restore = { Board(it.dropLast(1), it.last()) },
)

/** Same, for the undo slot, which is empty until the first move. */
private val NullableBoardSaver = listSaver<Board?, Int>(
    save = { board -> board?.let { it.tiles + it.score } ?: emptyList() },
    restore = { if (it.isEmpty()) null else Board(it.dropLast(1), it.last()) },
)

/** Best score is the only stored value: a single local int that never leaves the device. */
private class BestScoreStore(context: Context) {
    private val prefs = context.getSharedPreferences("twoxel", Context.MODE_PRIVATE)

    var value: Int
        get() = prefs.getInt("best_score", 0)
        set(newValue) = prefs.edit().putInt("best_score", newValue).apply()
}

@Composable
fun GameScreen() {
    val context = LocalContext.current
    val store = remember { BestScoreStore(context) }

    var board by rememberSaveable(stateSaver = BoardSaver) { mutableStateOf(Board.newGame()) }
    var previous by rememberSaveable(stateSaver = NullableBoardSaver) { mutableStateOf(null) }
    var best by rememberSaveable { mutableStateOf(store.value) }
    var winDismissed by rememberSaveable { mutableStateOf(false) }

    fun startNewGame() {
        board = Board.newGame()
        previous = null
        winDismissed = false
    }

    /** One level of undo, so a single misfire does not end an otherwise good run. */
    fun undo() {
        previous?.let {
            board = it
            previous = null
        }
    }

    fun move(direction: Direction) {
        if (!board.hasMoves) return
        val moved = board.slide(direction)
        if (moved.tiles == board.tiles) return
        previous = board
        board = moved.withRandomTile()
        if (board.score > best) {
            best = board.score
            store.value = best
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Header(
            score = board.score,
            best = best,
            canUndo = previous != null,
            onUndo = { undo() },
            onNewGame = { startNewGame() },
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.how_to_play),
            color = MutedText,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.weight(1f))

        Box(contentAlignment = Alignment.Center) {
            BoardView(board = board, onSwipe = { move(it) })

            val showWin = board.hasWon && !winDismissed
            val showGameOver = !board.hasMoves
            if (showWin || showGameOver) {
                Overlay(
                    message = stringResource(if (showWin) R.string.you_win else R.string.game_over),
                    actionLabel = stringResource(
                        if (showWin) R.string.keep_going else R.string.try_again,
                    ),
                    onAction = { if (showWin) winDismissed = true else startNewGame() },
                )
            }
        }

        Spacer(Modifier.weight(1.2f))
    }
}

@Composable
private fun Header(
    score: Int,
    best: Int,
    canUndo: Boolean,
    onUndo: () -> Unit,
    onNewGame: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.app_name),
            color = PrimaryText,
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
        )
        ScoreBox(label = stringResource(R.string.score), value = score)
        Spacer(Modifier.width(8.dp))
        ScoreBox(label = stringResource(R.string.best), value = best)
    }

    Spacer(Modifier.height(12.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(
            onClick = onUndo,
            enabled = canUndo,
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier.weight(1f),
        ) {
            Text(stringResource(R.string.undo), fontWeight = FontWeight.Bold)
        }
        Button(
            onClick = onNewGame,
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier.weight(1f),
        ) {
            Text(stringResource(R.string.new_game), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ScoreBox(label: String, value: Int) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(BoardFrame)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            color = PrimaryText.copy(alpha = 0.75f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
        )
        Text("$value", color = PrimaryText, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun BoardView(board: Board, onSwipe: (Direction) -> Unit) {
    val swipeThreshold = 40f
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
            .background(BoardFrame)
            .padding(6.dp)
            .semantics { contentDescription = "Game board" }
            .pointerInput(Unit) {
                var travel = Offset.Zero
                detectDragGestures(
                    onDragStart = { travel = Offset.Zero },
                    onDragEnd = {
                        if (travel.getDistance() >= swipeThreshold) {
                            onSwipe(
                                if (abs(travel.x) > abs(travel.y)) {
                                    if (travel.x > 0) Direction.RIGHT else Direction.LEFT
                                } else {
                                    if (travel.y > 0) Direction.DOWN else Direction.UP
                                },
                            )
                        }
                    },
                ) { _, dragAmount -> travel += dragAmount }
            },
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        for (row in 0 until SIZE) {
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                for (col in 0 until SIZE) {
                    TileView(value = board[row, col], modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun TileView(value: Int, modifier: Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(4.dp))
            .background(if (value == 0) EmptyCell else tileColor(value)),
        contentAlignment = Alignment.Center,
    ) {
        if (value != 0) {
            Text(
                text = "$value",
                color = tileTextColor(value),
                fontSize = when {
                    value < 100 -> 30.sp
                    value < 1000 -> 25.sp
                    else -> 20.sp
                },
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun Overlay(message: String, actionLabel: String, onAction: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(8.dp))
            .background(Background.copy(alpha = 0.85f)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(message, color = PrimaryText, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        TextButton(onClick = onAction) {
            Text(actionLabel, color = Accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GameScreenPreview() {
    TwoxelTheme { GameScreen() }
}

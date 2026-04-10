package com.example.pr22_rmp_gudochkina

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MemoryGameScreen()
                }
            }
        }
    }
}

enum class CellStatus {
    OPEN, CLOSE, DELETE
}

@Composable
fun MemoryGameScreen() {
    val rows = 6
    val cols = 6
    val totalCards = rows * cols

    val picturePrefix = "picture"
    val pictureNames = remember {
        val names = mutableListOf<String>()
        for (i in 1..(totalCards / 2)) {
            names.add("$picturePrefix$i")
            names.add("$picturePrefix$i")
        }
        names.shuffle()
        names.toList()
    }

    // Состояние каждой ячейки
    var cellStatuses by remember {
        mutableStateOf(List(totalCards) { CellStatus.CLOSE })
    }

    // Проверка двух открытых ячеек
    fun checkOpenCells() {
        val openIndices = cellStatuses.indices.filter { cellStatuses[it] == CellStatus.OPEN }
        if (openIndices.size == 2) {
            val first = openIndices[0]
            val second = openIndices[1]
            if (pictureNames[first] == pictureNames[second]) {
                // Одинаковые - удаляем
                cellStatuses = cellStatuses.toMutableList().apply {
                    set(first, CellStatus.DELETE)
                    set(second, CellStatus.DELETE)
                }
            } else {
                // Разные - закрываем обратно
                cellStatuses = cellStatuses.toMutableList().apply {
                    set(first, CellStatus.CLOSE)
                    set(second, CellStatus.CLOSE)
                }
            }
        }
    }

    fun openCell(position: Int) {
        if (cellStatuses[position] != CellStatus.DELETE) {
            cellStatuses = cellStatuses.toMutableList().apply {
                set(position, CellStatus.OPEN)
            }
        }
    }

    fun checkGameOver(): Boolean {
        return cellStatuses.none { it == CellStatus.CLOSE }
    }

    val context = LocalContext.current

    var movesCount by remember { mutableStateOf(0) }

    fun onCellClick(position: Int) {
        if (cellStatuses[position] != CellStatus.CLOSE) return

        checkOpenCells()
        openCell(position)
        movesCount++

        if (checkGameOver()) {
            Toast.makeText(context, "Поздравляем! Игра закончена! Ходов: $movesCount", Toast.LENGTH_LONG).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Игра для тренировки памяти",
            fontSize = 22.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Text(
            text = "Поле 6×6 | Ходов: $movesCount",
            fontSize = 16.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(cols),
            horizontalArrangement = Arrangement.Center,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            itemsIndexed(pictureNames) { index, pictureName ->
                if (index < cellStatuses.size) {
                    MemoryCard(
                        status = cellStatuses[index],
                        pictureName = pictureName,
                        onClick = { onCellClick(index) },
                        modifier = Modifier
                            .size(90.dp)
                            .padding(4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MemoryCard(
    status: CellStatus,
    pictureName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resources = context.resources
    val packageName = context.packageName

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
    ) {
        when (status) {
            CellStatus.OPEN -> {
                val drawableId = resources.getIdentifier(pictureName, "drawable", packageName)
                if (drawableId != 0) {
                    Image(
                        painter = painterResource(id = drawableId),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Gray)
                    )
                }
            }
            CellStatus.CLOSE -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF9C27B0))
                )
            }
            CellStatus.DELETE -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFE0E0E0))
                )
            }
        }
    }
}

package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.ChessColor
import com.example.domain.model.ChessPiece
import com.example.ui.theme.ChessBoardDark
import com.example.ui.theme.ChessBoardLight
import com.example.ui.theme.ChessHighlightSquare
import com.example.ui.theme.ChessSelectedSquare
import com.example.ui.theme.CookieExpressiveShape
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun InteractiveChessBoard(
    pieces: Map<String, ChessPiece>,
    selectedSquare: String?,
    movedFrom: String?,
    movedTo: String?,
    onSquareClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val files = listOf('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h')
    val ranks = listOf(8, 7, 6, 5, 4, 3, 2, 1)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.5.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(28.dp)),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 4.dp,
        shadowElevation = 4.dp
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            val boardWidth = maxWidth
            val pieceFontSize = (boardWidth.value / 11.5f).sp

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .border(2.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
            ) {
                ranks.forEachIndexed { rankIdx, rank ->
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        files.forEachIndexed { fileIdx, file ->
                            val square = "$file$rank"
                            val isLight = (rankIdx + fileIdx) % 2 == 0
                            val piece = pieces[square]
                            val isSelected = selectedSquare == square
                            val isMovedSquare = movedFrom == square || movedTo == square

                            val targetColor = when {
                                isSelected -> ChessSelectedSquare
                                isMovedSquare -> ChessHighlightSquare
                                isLight -> ChessBoardLight
                                else -> ChessBoardDark
                            }
                            val bgColor by animateColorAsState(targetValue = targetColor, label = "sq_color")

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .expressivePress(pressedScale = 0.94f)
                                    .background(bgColor)
                                    .clickable { onSquareClick(square) }
                                    .testTag("chess_square_$square")
                                    .semantics {
                                        contentDescription = if (piece != null) {
                                            "$square ${piece.type.nameTr}"
                                        } else {
                                            "Kare $square"
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize(0.76f)
                                            .clip(CookieExpressiveShape(lobes = 8, lobeDepth = 0.08f))
                                            .background(Color.White.copy(alpha = 0.25f))
                                    )
                                }
                                if (fileIdx == 0) {
                                    Text(
                                        text = rank.toString(),
                                        fontSize = 9.sp,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isLight) ChessBoardDark else ChessBoardLight,
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(2.dp)
                                    )
                                }
                                if (rankIdx == 7) {
                                    Text(
                                        text = file.toString(),
                                        fontSize = 9.sp,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isLight) ChessBoardDark else ChessBoardLight,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(2.dp)
                                    )
                                }
                                if (piece != null) {
                                    Text(
                                        text = piece.type.symbol(piece.color),
                                        fontSize = pieceFontSize,
                                        color = if (piece.color == ChessColor.WHITE) Color(0xFFFFFFFF) else Color(0xFF151926),
                                        modifier = Modifier.padding(bottom = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

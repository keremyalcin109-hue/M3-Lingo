package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CookieExpressiveShape

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MascotCustomizerSheet(
    currentShapeId: String,
    currentColorId: String,
    onSave: (shapeId: String, colorId: String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedShape by remember(currentShapeId) { mutableStateOf(MascotShape.fromId(currentShapeId)) }
    var selectedColor by remember(currentColorId) { mutableStateOf(MascotColorTheme.fromId(currentColorId)) }
    var previewMood by remember { mutableStateOf(MascotMood.HAPPY) }

    val moodOptions = listOf(
        MascotMood.HAPPY to "Mutlu",
        MascotMood.CELEBRATING to "Kutlama",
        MascotMood.CURIOUS to "Meraklı",
        MascotMood.MATH_WIZARD to "Matematik",
        MascotMood.CHESS_MASTER to "Satranç"
    )

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .size(width = 44.dp, height = 5.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    ExpressiveShapeIconBadge(
                        icon = Icons.Default.Palette,
                        contentDescription = null,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        iconTint = MaterialTheme.colorScheme.primary,
                        size = 42.dp,
                        iconSize = 22.dp,
                        shape = CookieExpressiveShape(lobes = 8)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "M3-Lingo'nu Kişiselleştir",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${MascotShape.entries.size} şekil • ${MascotColorTheme.entries.size} renk paleti",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                ExpressiveFilledTonalButton(
                    onClick = {
                        val otherShapes = MascotShape.entries.filter { it != selectedShape }
                        val otherColors = MascotColorTheme.entries.filter { it != selectedColor }
                        selectedShape = (otherShapes.ifEmpty { MascotShape.entries }).random()
                        selectedColor = (otherColors.ifEmpty { MascotColorTheme.entries }).random()
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("shuffle_mascot_style_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Rastgele Stil",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Karıştır",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Live Interactive Stage
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    selectedColor.topColor.copy(alpha = 0.24f),
                                    selectedColor.bellyColor.copy(alpha = 0.36f),
                                    Color.Transparent
                                )
                            )
                        )
                        .padding(vertical = 18.dp, horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                            border = BorderStroke(
                                1.dp,
                                selectedColor.bottomColor.copy(alpha = 0.35f)
                            )
                        ) {
                            Text(
                                text = "${selectedShape.label} • ${selectedColor.label}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }

                        ExpressiveHaloBox(
                            haloColor = selectedColor.topColor.copy(alpha = 0.22f),
                            size = 152.dp
                        ) {
                            M3LingoMascot(
                                size = 132.dp,
                                mood = previewMood,
                                shape = selectedShape,
                                colorTheme = selectedColor,
                                onTap = {
                                    val nextIdx = (moodOptions.indexOfFirst { it.first == previewMood } + 1) % moodOptions.size
                                    previewMood = moodOptions[nextIdx].first
                                },
                                modifier = Modifier
                                    .expressivePress(pressedScale = 0.92f)
                                    .testTag("customizer_mascot_preview")
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            moodOptions.forEach { (mood, label) ->
                                FilterChip(
                                    selected = previewMood == mood,
                                    onClick = { previewMood = mood },
                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            }

            // Shape Selection (12 shapes in 4-column grid)
            Text(
                text = "Şekil Seç (${MascotShape.entries.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MascotShape.entries.chunked(4).forEach { rowShapes ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowShapes.forEach { shape ->
                            val isSelected = selectedShape == shape
                            val interactionSource = remember { MutableInteractionSource() }
                            val isPressed = rememberExpressivePressState(interactionSource)
                            val cardShape = rememberExpressiveCornerRadius(
                                selected = isSelected,
                                pressed = isPressed,
                                unselectedRadius = 18.dp,
                                selectedRadius = 26.dp,
                                pressedRadius = 9.dp
                            )
                            val scale by animateFloatAsState(
                                targetValue = if (isPressed) 0.95f else 1f,
                                animationSpec = ExpressiveMotion.spatialFast,
                                label = "mascot_shape_scale"
                            )
                            Surface(
                                onClick = { selectedShape = shape },
                                shape = cardShape,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                border = if (isSelected) {
                                    BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                                } else {
                                    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                },
                                interactionSource = interactionSource,
                                modifier = Modifier
                                    .weight(1f)
                                    .graphicsLayer {
                                        scaleX = scale
                                        scaleY = scale
                                    }
                                    .testTag("mascot_shape_${shape.id}")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 6.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Canvas(modifier = Modifier.size(34.dp)) {
                                        val box = size.minDimension
                                        val path = buildMascotBodyPath(shape = shape, boxSize = box, r = box * 0.44f)
                                        drawPath(
                                            path = path,
                                            brush = Brush.linearGradient(
                                                listOf(selectedColor.topColor, selectedColor.bottomColor)
                                            )
                                        )
                                    }
                                    Text(
                                        text = shape.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                        repeat(4 - rowShapes.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Color Theme Selection (16 themes in 4-column grid)
            Text(
                text = "Renk Seç (${MascotColorTheme.entries.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                MascotColorTheme.entries.chunked(4).forEach { rowColors ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowColors.forEach { colorTheme ->
                            val isSelected = selectedColor == colorTheme
                            val interactionSource = remember { MutableInteractionSource() }
                            val isPressed = rememberExpressivePressState(interactionSource)
                            val swatchShape = rememberExpressiveCornerRadius(
                                selected = isSelected,
                                pressed = isPressed,
                                unselectedRadius = 26.dp,
                                selectedRadius = 18.dp,
                                pressedRadius = 9.dp
                            )
                            val scale by animateFloatAsState(
                                targetValue = if (isPressed) 0.92f else 1f,
                                animationSpec = ExpressiveMotion.spatialFast,
                                label = "mascot_color_scale"
                            )
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    onClick = { selectedColor = colorTheme },
                                    shape = swatchShape,
                                    color = Color.Transparent,
                                    border = if (isSelected) {
                                        BorderStroke(2.5.dp, MaterialTheme.colorScheme.onSurface)
                                    } else {
                                        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                                    },
                                    interactionSource = interactionSource,
                                    modifier = Modifier
                                        .size(54.dp)
                                        .graphicsLayer {
                                            scaleX = scale
                                            scaleY = scale
                                        }
                                        .testTag("mascot_color_${colorTheme.id}")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(colorTheme.topColor, colorTheme.bottomColor)
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = colorTheme.label,
                                                tint = Color.White,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .clip(RoundedCornerShape(99.dp))
                                                    .background(colorTheme.bellyColor.copy(alpha = 0.72f))
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = colorTheme.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        repeat(4 - rowColors.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            ExpressiveButton(
                onClick = {
                    onSave(selectedShape.id, selectedColor.id)
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("save_mascot_style_button")
            ) {
                Text(
                    text = "Görünümü Kaydet",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

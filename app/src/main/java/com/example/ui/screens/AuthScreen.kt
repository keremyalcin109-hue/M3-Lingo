package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.onGoogleSignInClicked
import com.example.ui.components.ExpressiveButton
import com.example.ui.components.ExpressiveHaloBox
import com.example.ui.components.ExpressiveMotion
import com.example.ui.components.ExpressiveOutlinedButton
import com.example.ui.components.ExpressiveShapeIconBadge
import com.example.ui.components.M3LingoMascot
import com.example.ui.components.MascotMood
import com.example.ui.components.rememberExpressiveCornerRadius
import com.example.ui.components.rememberExpressivePressState
import com.example.ui.theme.CloverExpressiveShape
import com.example.ui.theme.CookieExpressiveShape
import com.example.ui.theme.StarburstExpressiveShape

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthScreen(
    onAuthSuccess: (selectedRole: String?) -> Unit,
    onContinueAsGuest: (selectedRole: String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var selectedRole by remember { mutableStateOf("Öğrenci") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { onAuthSuccess(null) },
            onUnauthenticated = { },
            scope = scope
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.30f)
                    )
                )
            )
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        // Decorative M3 Expressive background geometry
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 46.dp, y = (-18).dp)
                .size(160.dp)
                .clip(CloverExpressiveShape())
                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f))
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-42).dp, y = 26.dp)
                .size(144.dp)
                .clip(StarburstExpressiveShape(points = 10))
                .background(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.36f))
        )

        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ExpressiveHaloBox(
                haloColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                size = 152.dp,
                shape = CookieExpressiveShape(lobes = 10, lobeDepth = 0.09f)
            ) {
                M3LingoMascot(
                    size = 124.dp,
                    mood = MascotMood.HAPPY
                )
            }

            Text(
                text = "M3-Lingo",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Tüm dünya dilleri, Matematik ve Satranç tek uygulamada! Öğrenci veya Öğretmen hesabınla giriş yap.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            val chipContainers = listOf(
                MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer,
                MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer,
                MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer,
                MaterialTheme.colorScheme.surfaceContainerHigh to MaterialTheme.colorScheme.onSurface,
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f) to MaterialTheme.colorScheme.onPrimaryContainer
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("🌍 Tüm Diller", "🧮 Matematik", "♟️ Satranç", "🏫 Sınıf Takibi", "✨ Akıllı Pratik").forEachIndexed { idx, tag ->
                    val (bg, fg) = chipContainers[idx % chipContainers.size]
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = bg,
                        tonalElevation = 2.dp
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelLarge,
                            color = fg,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_role_selector"),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AuthRoleCard(
                    title = "Öğrenci Girişi",
                    subtitle = "Ders çöz & sınıfa katıl",
                    icon = Icons.Default.School,
                    selected = selectedRole == "Öğrenci",
                    onClick = { selectedRole = "Öğrenci" },
                    testTag = "auth_role_student",
                    modifier = Modifier.weight(1f)
                )
                AuthRoleCard(
                    title = "Öğretmen Girişi",
                    subtitle = "Sınıf kur & takip et",
                    icon = Icons.Default.Groups,
                    selected = selectedRole == "Öğretmen",
                    onClick = { selectedRole = "Öğretmen" },
                    testTag = "auth_role_teacher",
                    modifier = Modifier.weight(1f)
                )
            }

            if (errorMessage != null) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            val isTeacher = selectedRole == "Öğretmen"

            ExpressiveButton(
                onClick = {
                    errorMessage = null
                    isLoading = true
                    val roleChoice = selectedRole
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isLoading = false
                            onAuthSuccess(roleChoice)
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMessage = msg
                        },
                        scope = scope,
                        onAuthCancelled = { isLoading = false }
                    )
                },
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isTeacher) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .testTag("google_sign_in_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Icon(Icons.Default.Login, contentDescription = null)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isTeacher) {
                            "Öğretmen olarak Google ile Giriş"
                        } else {
                            "Öğrenci olarak Google ile Giriş"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            ExpressiveOutlinedButton(
                onClick = { onContinueAsGuest(selectedRole) },
                enabled = !isLoading,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("guest_sign_in_button")
            ) {
                Icon(Icons.Default.PersonOutline, contentDescription = null)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (isTeacher) {
                        "Misafir Öğretmen Olarak Dene"
                    } else {
                        "Misafir Öğrenci Olarak Devam Et"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isTeacher) {
                        "Google girişiyle canlı sınıf kodu oluşturup öğrencilerinin ilerlemesini anlık izleyebilirsin."
                    } else {
                        "Google girişiyle sınıf koduna katılabilir, bulut senkronizasyonu ve seri paylaşımını açabilirsin."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun AuthRoleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed = rememberExpressivePressState(interactionSource)
    val shape = rememberExpressiveCornerRadius(
        selected = selected,
        pressed = isPressed,
        unselectedRadius = 20.dp,
        selectedRadius = 26.dp,
        pressedRadius = 10.dp
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = ExpressiveMotion.spatialFast,
        label = "auth_role_scale"
    )
    Surface(
        onClick = onClick,
        shape = shape,
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        tonalElevation = if (selected) 3.dp else 0.dp,
        interactionSource = interactionSource,
        modifier = modifier
            .defaultMinSize(minHeight = 84.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                },
                shape = shape
            )
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.Start
        ) {
            ExpressiveShapeIconBadge(
                icon = icon,
                contentDescription = title,
                containerColor = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                iconTint = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                size = 34.dp,
                iconSize = 18.dp,
                shape = CloverExpressiveShape()
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SharedStreakPostDoc
import com.example.data.model.UserProfileDoc
import com.example.domain.model.LearningTrack
import com.example.ui.components.ExpressiveButton
import com.example.ui.components.ExpressiveHaloBox
import com.example.ui.components.ExpressiveMotion
import com.example.ui.components.ExpressiveOutlinedButton
import com.example.ui.components.M3LingoMascot
import com.example.ui.components.MascotMood
import com.example.ui.components.rememberExpressiveCornerRadius
import com.example.ui.components.rememberExpressivePressState
import com.example.ui.theme.CloverExpressiveShape
import com.example.ui.theme.CookieExpressiveShape
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.MascotNavy
import com.example.ui.theme.StarburstExpressiveShape
import com.example.ui.theme.StreakFlame
import com.example.ui.theme.StreakGold
import kotlinx.coroutines.launch

@Composable
fun StreakShareScreen(
    profile: UserProfileDoc,
    activeTrack: LearningTrack,
    feed: List<SharedStreakPostDoc>,
    likedPostIds: Set<String>,
    currentUserId: String,
    snackbarHostState: SnackbarHostState,
    onShareInApp: (String, onShared: () -> Unit) -> Unit,
    onToggleKudos: (SharedStreakPostDoc) -> Unit,
    modifier: Modifier = Modifier,
    isGuest: Boolean = false,
    onRequestGoogleSignIn: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var messageText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Serini Paylaş 🔥",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Başarılarını M3-Lingo topluluğuyla uygulama içinde canlı paylaş ve diğer öğrencileri kutla!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(32.dp),
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    MascotNavy,
                                    Color(0xFF283566),
                                    Color(0xFF0E6E58)
                                )
                            )
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 30.dp, y = (-26).dp)
                            .size(130.dp)
                            .clip(StarburstExpressiveShape(points = 12))
                            .background(StreakGold.copy(alpha = 0.12f))
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .offset(x = (-24).dp, y = 26.dp)
                            .size(96.dp)
                            .clip(CloverExpressiveShape())
                            .background(Color.White.copy(alpha = 0.06f))
                    )
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ExpressiveHaloBox(
                                haloColor = StreakGold.copy(alpha = 0.18f),
                                size = 98.dp,
                                shape = CookieExpressiveShape(lobes = 10)
                            ) {
                                M3LingoMascot(
                                    size = 82.dp,
                                    mood = MascotMood.CELEBRATING
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = StreakFlame.copy(alpha = 0.24f)
                                ) {
                                    Text(
                                        text = "${activeTrack.emoji} ${activeTrack.title}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${profile.streakDays} Günlük Seri!",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = StreakGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${profile.name} • Toplam ${profile.totalXp} XP",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.90f)
                                )
                            }
                        }

                        OutlinedTextField(
                            value = messageText,
                            onValueChange = { messageText = it },
                            placeholder = {
                                Text(
                                    "Seri notun (örn: Bugün satranç ve İngilizce çalıştım!)",
                                    color = Color.White.copy(alpha = 0.65f)
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = StreakGold,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.35f),
                                cursorColor = StreakGold
                            ),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("streak_share_message_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ExpressiveButton(
                                onClick = {
                                    if (isGuest) {
                                        onRequestGoogleSignIn()
                                    } else {
                                        val msg = messageText.trim().ifBlank {
                                            "${profile.streakDays} günlük M3-Lingo serimi (${activeTrack.title}) sürdürüyorum! 🔥"
                                        }
                                        onShareInApp(msg) {
                                            messageText = ""
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Serin M3-Lingo topluluğunda paylaşıldı! 🎉")
                                            }
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StreakGold,
                                    contentColor = MascotNavy
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("share_in_app_button")
                            ) {
                                Icon(
                                    imageVector = if (isGuest) Icons.Default.Login else Icons.Default.Send,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isGuest) "Google ile Paylaş" else "Uygulamada Paylaş",
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            ExpressiveOutlinedButton(
                                onClick = {
                                    val shareBody = "M3-Lingo ile ${profile.streakDays} günlük seri ve ${profile.totalXp} XP yaptım! " +
                                        "Aktif kursum: ${activeTrack.emoji} ${activeTrack.title} 🔥"
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareBody)
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Serini Paylaş"))
                                },
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("share_external_button")
                            ) {
                                Icon(Icons.Default.Share, contentDescription = "Dışa Paylaş", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        if (isGuest) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ExpressiveHaloBox(
                            haloColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                            size = 90.dp
                        ) {
                            M3LingoMascot(size = 72.dp, mood = MascotMood.CURIOUS)
                        }
                        Text(
                            text = "Topluluk Seri Akışı için Google Girişi",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Misafir modunda dışa paylaşım yapabilirsin. Uygulama içi canlı seri akışını görmek ve diğer öğrencileri tebrik etmek için Google hesabınla giriş yap.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        ExpressiveButton(
                            onClick = onRequestGoogleSignIn,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("guest_streak_sign_in_button")
                        ) {
                            Icon(Icons.Default.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Google ile Giriş Yap", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            item {
                Text(
                    text = "Uygulama İçi Seri Akışı (${feed.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (feed.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ExpressiveHaloBox(
                                haloColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                size = 86.dp
                            ) {
                                M3LingoMascot(size = 70.dp, mood = MascotMood.CURIOUS)
                            }
                            Text(
                                text = "İlk seriyi sen paylaş!",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Yukarıdaki karttan serini paylaştığında tüm M3-Lingo öğrencileri başarılarını görebilir.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(feed, key = { it.id }) { post ->
                    StreakFeedPostCard(
                        post = post,
                        isMine = post.authorUid == currentUserId,
                        likedByMe = post.id in likedPostIds,
                        onToggleKudos = { onToggleKudos(post) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StreakFeedPostCard(
    post: SharedStreakPostDoc,
    isMine: Boolean,
    likedByMe: Boolean,
    onToggleKudos: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = if (isMine) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        tonalElevation = 2.dp,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("streak_post_${post.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CookieExpressiveShape(lobes = 8))
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(post.authorAvatarEmoji, fontSize = 22.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = post.authorName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (isMine) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Text(
                                    text = "Sen",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "${post.trackTitle} • ${post.trackBadge}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = StreakFlame.copy(alpha = 0.16f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = StreakFlame,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${post.streakDays}g",
                            style = MaterialTheme.typography.labelLarge,
                            color = StreakFlame,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Text(
                text = post.message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Bolt, contentDescription = null, tint = StreakGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${post.totalXp} XP",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                val kudosInteraction = remember { MutableInteractionSource() }
                val kudosPressed = rememberExpressivePressState(kudosInteraction)
                val kudosShape = rememberExpressiveCornerRadius(
                    selected = likedByMe,
                    pressed = kudosPressed,
                    unselectedRadius = 22.dp,
                    selectedRadius = 16.dp,
                    pressedRadius = 8.dp
                )
                val kudosScale by animateFloatAsState(
                    targetValue = if (kudosPressed) 0.94f else 1f,
                    animationSpec = ExpressiveMotion.spatialFast,
                    label = "kudos_scale"
                )
                Surface(
                    onClick = onToggleKudos,
                    shape = kudosShape,
                    color = if (likedByMe) HeartCrimson.copy(alpha = 0.18f)
                    else MaterialTheme.colorScheme.surfaceContainerLow,
                    interactionSource = kudosInteraction,
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = kudosScale
                            scaleY = kudosScale
                        }
                        .defaultMinSize(minHeight = 40.dp)
                        .border(
                            width = 1.dp,
                            color = if (likedByMe) HeartCrimson.copy(alpha = 0.45f)
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                            shape = kudosShape
                        )
                        .testTag("kudos_button_${post.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (likedByMe) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Tebrik Et",
                            tint = if (likedByMe) HeartCrimson else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${post.kudosCount} Tebrik",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (likedByMe) FontWeight.Bold else FontWeight.Medium,
                            color = if (likedByMe) HeartCrimson else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

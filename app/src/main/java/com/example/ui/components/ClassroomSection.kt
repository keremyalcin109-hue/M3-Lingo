package com.example.ui.components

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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ClassroomDoc
import com.example.data.model.ClassroomStudentDoc
import com.example.data.model.UserProfileDoc
import com.example.ui.theme.CloverExpressiveShape
import com.example.ui.theme.CookieExpressiveShape
import com.example.ui.theme.StreakFlame
import com.example.ui.theme.StreakGold

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TeacherClassroomCard(
    profile: UserProfileDoc,
    classroom: ClassroomDoc?,
    students: List<ClassroomStudentDoc>,
    isGuest: Boolean,
    onCreateOrUpdateClassroom: (className: String, announcement: String, dailyTargetXp: Int) -> Unit,
    onRequestGoogleSignIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditorSheet by remember { mutableStateOf(false) }
    var copiedCode by remember { mutableStateOf(false) }
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.52f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.28f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("teacher_classroom_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    ExpressiveShapeIconBadge(
                        icon = Icons.Default.Groups,
                        contentDescription = null,
                        containerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f),
                        iconTint = MaterialTheme.colorScheme.tertiary,
                        size = 42.dp,
                        iconSize = 22.dp,
                        shape = CookieExpressiveShape(lobes = 8)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "👩‍🏫 Öğretmen Sınıf Paneli",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (classroom != null) {
                                "${classroom.className} • ${classroom.gradeLevel}"
                            } else {
                                "Sınıf kodu oluştur ve öğrencilerini takip et"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (classroom != null) {
                    ExpressiveFilledTonalButton(
                        onClick = { showEditorSheet = true },
                        defaultRadius = 22.dp,
                        pressedRadius = 9.dp,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("teacher_edit_classroom_button")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Sınıfı Düzenle", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Düzenle", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (classroom == null) {
                ExpressiveButton(
                    onClick = { showEditorSheet = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("teacher_create_classroom_button")
                ) {
                    Text("Sınıf Oluştur ve Kod Al", fontWeight = FontWeight.Bold)
                }
            } else {
                val copyInteraction = remember { MutableInteractionSource() }
                val copyPressed = rememberExpressivePressState(copyInteraction)
                val copyShape = rememberExpressiveMorphShape(copyInteraction, defaultRadius = 20.dp, pressedRadius = 9.dp)
                val copyScale by animateFloatAsState(
                    targetValue = if (copyPressed) 0.97f else 1f,
                    animationSpec = ExpressiveMotion.spatialFast,
                    label = "copy_code_scale"
                )
                Surface(
                    onClick = {
                        clipboard.setText(AnnotatedString(classroom.classCode))
                        copiedCode = true
                    },
                    shape = copyShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    interactionSource = copyInteraction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .graphicsLayer {
                            scaleX = copyScale
                            scaleY = copyScale
                        }
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f),
                            copyShape
                        )
                        .testTag("teacher_copy_code_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Sınıf Katılım Kodu",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = classroom.classCode,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Sınıf Kodunu Kopyala",
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (copiedCode) "Kopyalandı!" else "Kopyala",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }

                if (classroom.announcement.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.85f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Campaign,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Duyuru (Hedef ${classroom.dailyTargetXp} XP): ${classroom.announcement}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (isGuest) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Öğrencilerin kodla katılabilmesi için Google ile bağlanın.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            ExpressiveFilledTonalButton(
                                onClick = onRequestGoogleSignIn,
                                defaultRadius = 18.dp,
                                pressedRadius = 8.dp,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text("Bağlan", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                } else {
                    Text(
                        text = "Sınıftaki Öğrenciler (${students.size})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    if (students.isEmpty()) {
                        Text(
                            text = "Henüz öğrenci katılmadı. '${classroom.classCode}' kodunu öğrencilerinle paylaş!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            students.take(8).forEach { student ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = student.studentName,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${student.completedLessonsCount} ders • Bugün ${student.todayXp} XP",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                text = "🔥 ${student.streakDays}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = StreakFlame,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "⚡ ${student.totalXp}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = StreakGold,
                                                fontWeight = FontWeight.Bold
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
    }

    if (showEditorSheet) {
        var classNameInput by remember(classroom) {
            mutableStateOf(classroom?.className ?: "${profile.gradeLevel.ifBlank { "5. Sınıf" }} Dil Sınıfı")
        }
        var announcementInput by remember(classroom) {
            mutableStateOf(classroom?.announcement ?: "Bugün en az 1 ders tamamlayalım!")
        }
        var targetXp by remember(classroom) {
            mutableIntStateOf((classroom?.dailyTargetXp ?: profile.dailyGoalXp).toInt().coerceIn(20, 150))
        }
        ModalBottomSheet(
            onDismissRequest = { showEditorSheet = false },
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
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (classroom == null) "👩‍🏫 Yeni Sınıf Oluştur" else "👩‍🏫 Sınıf Bilgilerini Güncelle",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = classNameInput,
                    onValueChange = { classNameInput = it },
                    label = { Text("Sınıf Adı") },
                    placeholder = { Text("Örn: 5-A ÇYD İngilizce & Almanca") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("teacher_class_name_input")
                )
                OutlinedTextField(
                    value = announcementInput,
                    onValueChange = { announcementInput = it },
                    label = { Text("Sınıf Duyurusu / Ödev Notu") },
                    placeholder = { Text("Örn: Haftalık 2 ünite bitirelim!") },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("teacher_announcement_input")
                )
                Text(
                    text = "Öğrenciler İçin Günlük XP Hedefi",
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(20, 50, 100, 150).forEach { xp ->
                        FilterChip(
                            selected = targetXp == xp,
                            onClick = { targetXp = xp },
                            label = { Text("$xp XP") }
                        )
                    }
                }
                ExpressiveButton(
                    onClick = {
                        onCreateOrUpdateClassroom(classNameInput, announcementInput, targetXp)
                        showEditorSheet = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("teacher_save_classroom_button")
                ) {
                    Text("Kaydet", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentClassroomCard(
    classroom: ClassroomDoc?,
    isGuest: Boolean,
    onJoinClassroom: (String) -> Unit,
    onLeaveClassroom: () -> Unit,
    onRequestGoogleSignIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showJoinSheet by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("student_classroom_card")
    ) {
        if (classroom != null) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        ExpressiveShapeIconBadge(
                            icon = Icons.Default.School,
                            contentDescription = null,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            iconTint = MaterialTheme.colorScheme.primary,
                            size = 38.dp,
                            iconSize = 20.dp,
                            shape = CloverExpressiveShape()
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = classroom.className,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "👩‍🏫 ${classroom.teacherName} • Kod: ${classroom.classCode}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    ExpressiveFilledTonalButton(
                        onClick = onLeaveClassroom,
                        defaultRadius = 18.dp,
                        pressedRadius = 8.dp,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("student_leave_classroom_button")
                    ) {
                        Text("Ayrıl", style = MaterialTheme.typography.labelMedium)
                    }
                }
                if (classroom.announcement.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "📢 Ödev (${classroom.dailyTargetXp} XP): ${classroom.announcement}",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    ExpressiveShapeIconBadge(
                        icon = Icons.Default.School,
                        contentDescription = null,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        iconTint = MaterialTheme.colorScheme.primary,
                        size = 38.dp,
                        iconSize = 20.dp,
                        shape = CloverExpressiveShape()
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "🏫 Öğretmen Sınıfı",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isGuest) {
                                "Sınıfa katılmak için Google'a bağlan"
                            } else {
                                "Öğretmeninin sınıf kodunu girerek katıl"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                ExpressiveFilledTonalButton(
                    onClick = {
                        if (isGuest) onRequestGoogleSignIn() else showJoinSheet = true
                    },
                    defaultRadius = 20.dp,
                    pressedRadius = 9.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("student_join_classroom_button")
                ) {
                    Text(if (isGuest) "Google'a Bağla" else "Kodu Gir", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showJoinSheet) {
        var codeInput by remember { mutableStateOf("") }
        ModalBottomSheet(
            onDismissRequest = { showJoinSheet = false },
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
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "🏫 Sınıf Kodunu Gir",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Öğretmeninin paylaştığı 6 haneli sınıf kodunu (Örn: M3A7K2) yazarak sınıfına bağlan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = codeInput,
                    onValueChange = { codeInput = it.uppercase() },
                    label = { Text("Sınıf Kodu") },
                    placeholder = { Text("Örn: M3A7K2") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("classroom_code_input")
                )
                ExpressiveButton(
                    onClick = {
                        onJoinClassroom(codeInput)
                        showJoinSheet = false
                    },
                    enabled = codeInput.trim().length >= 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("confirm_join_classroom_button")
                ) {
                    Text("Sınıfa Katıl", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

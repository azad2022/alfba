package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CurriculumCatalog
import com.example.ui.components.CartoonIllustration
import com.example.ui.components.CartoonSparkleBurst
import com.example.ui.components.CartoonStaggeredPop
import com.example.ui.components.ClayCard
import com.example.ui.components.TopGardenBar
import com.example.ui.components.resolveCartoonSubject
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.CreamSky
import com.example.ui.theme.DeepInk
import com.example.ui.theme.LockedStone
import com.example.ui.theme.MutedInk
import com.example.ui.theme.SunnyContainer
import com.example.ui.theme.SunnyMarigold
import com.example.ui.viewmodel.AlefbaUiState

@Composable
fun BadgesScreen(
    state: AlefbaUiState,
    onSpeakBadge: (String) -> Unit,
    onBack: () -> Unit
) {
    var tappedBadgeId by remember { mutableStateOf<String?>(null) }
    var sparkleTrigger by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamSky)
    ) {
        TopGardenBar(
            title = "کلکسیون نشان‌ها",
            stars = state.totalStars,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                CartoonStaggeredPop(index = 0) {
                    ClayCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = SunnyContainer,
                        borderColor = SunnyMarigold
                    ) {
                        Text(
                            text = "${state.unlockedBadgeIds.size.toPersianDigits()} از ${CurriculumCatalog.badges.size.toPersianDigits()} نشان افتخار باز شده!",
                            style = MaterialTheme.typography.titleLarge,
                            color = DeepInk
                        )
                        Text(
                            text = "با تمرین حروف، حباب‌بازی، ساخت کلمه‌ها و خط‌کشی، نشان‌های بیشتر جمع کن!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedInk
                        )
                    }
                }
            }

            itemsIndexed(CurriculumCatalog.badges, key = { _, b -> b.id }) { idx, badge ->
                val unlocked = state.unlockedBadgeIds.contains(badge.id)
                CartoonStaggeredPop(index = idx + 1) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        ClayCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(if (unlocked) 1f else 0.6f),
                            containerColor = if (unlocked) Color.White else Color(0xFFF2F4F7),
                            borderColor = if (unlocked) badge.accentColor else LockedStone,
                            onClick = {
                                if (unlocked) {
                                    tappedBadgeId = badge.id
                                    sparkleTrigger++
                                    onSpeakBadge("آفرین! نشان ${badge.title} را گرفتی. ${badge.description}")
                                } else {
                                    onSpeakBadge("برای گرفتن نشان ${badge.title}: ${badge.description}")
                                }
                            }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                if (unlocked) {
                                    CartoonIllustration(
                                        subject = resolveCartoonSubject(badge.title),
                                        accentColor = badge.accentColor,
                                        size = 62.dp
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(62.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFE3E7ED)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.Lock,
                                            contentDescription = "قفل",
                                            tint = MutedInk
                                        )
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = badge.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = DeepInk
                                    )
                                    Text(
                                        text = badge.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedInk
                                    )
                                }
                            }
                        }

                        if (tappedBadgeId == badge.id) {
                            CartoonSparkleBurst(
                                trigger = sparkleTrigger,
                                accentColor = badge.accentColor,
                                modifier = Modifier.matchParentSize()
                            )
                        }
                    }
                }
            }
        }
    }
}

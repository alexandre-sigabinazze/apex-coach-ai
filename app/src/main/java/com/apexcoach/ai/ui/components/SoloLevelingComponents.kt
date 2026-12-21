package com.apexcoach.ai.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apexcoach.ai.R
import com.apexcoach.ai.data.model.HunterAvatar
import com.apexcoach.ai.data.model.HunterRank
import com.apexcoach.ai.ui.theme.EnergeticOrange
import com.apexcoach.ai.ui.theme.ManaPurpleGlow
import com.apexcoach.ai.ui.theme.PureWhite
import com.apexcoach.ai.ui.theme.RankGoldOrange
import com.apexcoach.ai.ui.theme.RoyalPurple
import com.apexcoach.ai.ui.theme.SystemObsidian
import com.apexcoach.ai.ui.theme.SystemPanelGray

@DrawableRes
fun avatarDrawableRes(avatarId: String): Int {
    return when (HunterAvatar.fromId(avatarId)) {
        HunterAvatar.SHADOW -> R.drawable.avatar_hunter_shadow
        HunterAvatar.VALKYRIE -> R.drawable.avatar_hunter_valkyrie
        HunterAvatar.TITAN -> R.drawable.avatar_hunter_titan
    }
}

/**
 * Painel icônico no estilo [ SYSTEM ] de Solo Leveling:
 * Fundo cinza-obsidiana + borda luminosa degradê Roxo -> Laranja + cabeçalho [ SISTEMA ].
 */
@Composable
fun SystemWindowCard(
    systemHeader: String,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val borderBrush = Brush.linearGradient(
        colors = listOf(ManaPurpleGlow, RoyalPurple, EnergeticOrange)
    )

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SystemPanelGray),
        border = BorderStroke(1.5.dp, borderBrush),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "[ $systemHeader ]",
                    color = ManaPurpleGlow,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    letterSpacing = 1.5.sp
                )
                if (badgeText != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                Brush.horizontalGradient(listOf(RoyalPurple, EnergeticOrange))
                            )
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = badgeText,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            letterSpacing = 0.8.sp
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(ManaPurpleGlow.copy(alpha = 0.7f), EnergeticOrange.copy(alpha = 0.5f), SystemObsidian)
                        )
                    )
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

/**
 * Avatar circular estilo Hunter (Solo Leveling) com aura degradê Roxo/Laranja e selo de Rank.
 */
@Composable
fun HunterAvatarPortrait(
    avatarId: String,
    rank: HunterRank? = null,
    size: Dp = 74.dp,
    isSelected: Boolean = true
) {
    val ringBrush = if (isSelected) {
        Brush.sweepGradient(listOf(ManaPurpleGlow, EnergeticOrange, RoyalPurple, ManaPurpleGlow))
    } else {
        Brush.linearGradient(listOf(SystemPanelGray, SystemPanelGray))
    }

    Box(contentAlignment = Alignment.BottomCenter) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(SystemObsidian)
                .border(width = if (isSelected) 3.dp else 1.5.dp, brush = ringBrush, shape = CircleShape)
                .padding(3.dp)
        ) {
            Image(
                painter = painterResource(id = avatarDrawableRes(avatarId)),
                contentDescription = "Avatar Caçador",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }
        if (rank != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(EnergeticOrange)
                    .border(1.dp, PureWhite, RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 1.dp)
            ) {
                Text(
                    text = rank.badge,
                    color = PureWhite,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.6.sp
                )
            }
        }
    }
}

@Composable
fun SystemStatPill(label: String, value: Int, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(SystemObsidian)
            .border(1.dp, ManaPurpleGlow.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .padding(vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = RankGoldOrange, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
        Spacer(modifier = Modifier.height(2.dp))
        Text("$value", color = PureWhite, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
    }
}

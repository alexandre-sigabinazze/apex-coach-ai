package com.apexcoach.ai.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apexcoach.ai.R
import com.apexcoach.ai.data.model.HunterAvatar
import com.apexcoach.ai.data.model.HunterRank
import com.apexcoach.ai.ui.theme.EnergeticOrange
import com.apexcoach.ai.ui.theme.ManaPurpleGlow
import com.apexcoach.ai.ui.theme.MutedTextGray
import com.apexcoach.ai.ui.theme.PureWhite
import com.apexcoach.ai.ui.theme.RankGoldOrange
import com.apexcoach.ai.ui.theme.RoyalPurple
import com.apexcoach.ai.ui.theme.SystemObsidian
import com.apexcoach.ai.ui.theme.SystemPanelBorder
import com.apexcoach.ai.ui.theme.SystemPanelElevated
import com.apexcoach.ai.ui.theme.SystemPanelGray
import com.apexcoach.ai.ui.theme.SystemTextGray

@DrawableRes
fun avatarDrawableRes(avatarId: String): Int {
    return when (HunterAvatar.fromId(avatarId)) {
        HunterAvatar.SHADOW -> R.drawable.avatar_hunter_shadow
        HunterAvatar.VALKYRIE -> R.drawable.avatar_hunter_valkyrie
        HunterAvatar.TITAN -> R.drawable.avatar_hunter_titan
    }
}

/**
 * Painel icônico no estilo [ SYSTEM ] de Solo Leveling.
 */
@Composable
fun SystemWindowCard(
    systemHeader: String,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    accentOrange: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val borderBrush = if (accentOrange) {
        Brush.linearGradient(listOf(EnergeticOrange, RankGoldOrange, ManaPurpleGlow))
    } else {
        Brush.linearGradient(listOf(ManaPurpleGlow, RoyalPurple, EnergeticOrange.copy(alpha = 0.7f)))
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SystemPanelGray),
        border = BorderStroke(1.25.dp, borderBrush),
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
                    color = if (accentOrange) RankGoldOrange else ManaPurpleGlow,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    letterSpacing = 1.4.sp
                )
                if (badgeText != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Brush.horizontalGradient(listOf(RoyalPurple, EnergeticOrange)))
                            .padding(horizontal = 9.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = badgeText,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            letterSpacing = 0.7.sp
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
                            listOf(ManaPurpleGlow.copy(alpha = 0.6f), EnergeticOrange.copy(alpha = 0.4f), Color.Transparent)
                        )
                    )
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

/**
 * Tile compacto estilo Bento Grid para métricas vivas na Home e Evolução.
 */
@Composable
fun BentoMetricCard(
    icon: ImageVector,
    label: String,
    value: String,
    sublabel: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SystemPanelGray),
        border = BorderStroke(1.dp, SystemPanelBorder),
        modifier = modifier.then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label.uppercase(),
                    color = MutedTextGray,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                color = PureWhite,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = sublabel,
                color = SystemTextGray,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Controle segmentado moderno em barra escura (substitui chips soltos e genéricos).
 */
@Composable
fun SegmentedToggleBar(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SystemPanelGray)
            .border(1.dp, SystemPanelBorder, RoundedCornerShape(14.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { idx, label ->
            val selected = idx == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (selected) Brush.horizontalGradient(listOf(RoyalPurple, EnergeticOrange))
                        else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                    )
                    .clickable { onSelect(idx) }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = if (selected) PureWhite else SystemTextGray,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Anel circular de progresso com gradiente Roxo -> Laranja para Calorias / Meta.
 */
@Composable
fun CalorieRingGauge(
    consumed: Int,
    target: Int,
    size: Dp = 132.dp
) {
    val progress = (consumed.toFloat() / target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val remaining = (target - consumed).coerceAtLeast(0)

    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            val stroke = Stroke(width = 22f, cap = StrokeCap.Round)
            drawArc(
                color = SystemPanelElevated,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = stroke
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(ManaPurpleGlow, EnergeticOrange, RankGoldOrange, ManaPurpleGlow)),
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                style = stroke
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$consumed",
                color = PureWhite,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "de $target kcal",
                color = SystemTextGray,
                fontSize = 11.sp
            )
            Text(
                text = if (remaining > 0) "faltam $remaining" else "meta batida!",
                color = if (remaining > 0) RankGoldOrange else ManaPurpleGlow,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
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
        Brush.linearGradient(listOf(SystemPanelBorder, SystemPanelBorder))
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

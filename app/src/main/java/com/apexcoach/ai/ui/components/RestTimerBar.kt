package com.apexcoach.ai.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.apexcoach.ai.ui.theme.CharcoalGray
import com.apexcoach.ai.ui.theme.EnergeticOrange
import com.apexcoach.ai.ui.theme.PureWhite
import com.apexcoach.ai.ui.theme.RoyalPurple
import com.apexcoach.ai.ui.theme.SoftOrange
import com.apexcoach.ai.ui.theme.SurfaceGray
import kotlinx.coroutines.delay

@Composable
fun RestTimerBar(
    totalSeconds: Int,
    remainingSeconds: Int,
    isRunning: Boolean,
    onTick: () -> Unit,
    onToggleRunning: () -> Unit,
    onAdjustSeconds: (Int) -> Unit,
    onReset: () -> Unit
) {
    LaunchedEffect(isRunning, remainingSeconds) {
        if (isRunning && remainingSeconds > 0) {
            delay(1000L)
            onTick()
        }
    }

    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val formatted = "%02d:%02d".format(mins, secs)
    val progress = if (totalSeconds > 0) {
        (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = com.apexcoach.ai.ui.theme.SystemPanelElevated),
        border = BorderStroke(1.5.dp, EnergeticOrange),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Timer, contentDescription = null, tint = EnergeticOrange)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Cronômetro de Descanso", style = MaterialTheme.typography.labelSmall, color = CharcoalGray)
                        Text(
                            text = if (remainingSeconds == 0) "Pronto! Próxima série" else formatted,
                            style = MaterialTheme.typography.headlineMedium,
                            color = if (remainingSeconds == 0) RoyalPurple else EnergeticOrange,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleRunning) {
                        Icon(
                            imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isRunning) "Pausar" else "Iniciar",
                            tint = RoyalPurple
                        )
                    }
                    IconButton(onClick = onReset) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reiniciar", tint = CharcoalGray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = RoyalPurple,
                trackColor = PureWhite
            )

            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onAdjustSeconds(-15) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, EnergeticOrange.copy(alpha = 0.5f))
                ) {
                    Text("-15s", color = CharcoalGray)
                }
                OutlinedButton(
                    onClick = { onAdjustSeconds(15) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, EnergeticOrange.copy(alpha = 0.5f))
                ) {
                    Text("+15s", color = CharcoalGray)
                }
                OutlinedButton(
                    onClick = { onAdjustSeconds(30) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, RoyalPurple.copy(alpha = 0.5f))
                ) {
                    Text("+30s", color = RoyalPurple)
                }
            }
        }
    }
}

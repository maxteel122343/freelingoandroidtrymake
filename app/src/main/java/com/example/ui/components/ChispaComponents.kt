package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.ChispaAmber
import com.example.ui.theme.ChispaOrange
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class MascotMood {
    IDLE,
    LISTENING,
    THINKING,
    ROASTING,
    SPEAKING
}

@Composable
fun ChispaMascotStage(
    mood: MascotMood,
    audioLevel: Float,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "chispa_aura")
    val breathe by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe"
    )
    val orbit by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit"
    )

    val targetScale = when (mood) {
        MascotMood.LISTENING -> 1.06f + (audioLevel * 0.12f)
        MascotMood.THINKING -> 0.96f + (breathe * 0.04f)
        MascotMood.SPEAKING -> 1.03f + (breathe * 0.05f)
        MascotMood.ROASTING -> 1.04f
        MascotMood.IDLE -> 0.98f + (breathe * 0.03f)
    }
    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 280f),
        label = "mascot_scale"
    )

    val mascotDescription = stringResource(R.string.cd_chispa_mascot)

    Box(
        modifier = modifier
            .size(232.dp)
            .semantics { contentDescription = mascotDescription },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseRadius = size.minDimension * 0.34f

            // Soft radial ember glow
            val glowAlpha = when (mood) {
                MascotMood.LISTENING -> 0.24f + audioLevel * 0.14f
                MascotMood.SPEAKING -> 0.20f + breathe * 0.10f
                MascotMood.ROASTING -> 0.22f
                MascotMood.THINKING -> 0.18f
                MascotMood.IDLE -> 0.10f + breathe * 0.06f
            }
            val glowRadius = baseRadius * (1.28f + breathe * 0.14f + audioLevel * 0.22f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ChispaAmber.copy(alpha = glowAlpha),
                        ChispaOrange.copy(alpha = glowAlpha * 0.45f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = glowRadius
                ),
                radius = glowRadius,
                center = center
            )

            // Reactive rings while listening or speaking
            if (mood == MascotMood.LISTENING || mood == MascotMood.SPEAKING) {
                val ring1 = baseRadius * (1.06f + breathe * 0.24f + audioLevel * 0.16f)
                val ring2 = baseRadius * (1.22f + ((breathe + 0.5f) % 1f) * 0.22f)
                drawCircle(
                    color = ChispaOrange.copy(alpha = 0.28f * (1f - breathe * 0.4f)),
                    radius = ring1,
                    center = center,
                    style = Stroke(width = 3.dp.toPx())
                )
                drawCircle(
                    color = ChispaAmber.copy(alpha = 0.22f),
                    radius = ring2,
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )
            }

            // Orbiting little spark dots while thinking
            if (mood == MascotMood.THINKING) {
                val orbitRadius = baseRadius * 1.18f
                for (i in 0 until 3) {
                    val angle = orbit + i * ((2f * PI).toFloat() / 3f)
                    val dotCenter = Offset(
                        x = center.x + cos(angle) * orbitRadius,
                        y = center.y + sin(angle) * orbitRadius
                    )
                    drawCircle(
                        color = if (i % 2 == 0) ChispaOrange else ChispaAmber,
                        radius = (5f - i * 0.6f).dp.toPx(),
                        center = dotCenter
                    )
                }
            }
        }

        val showRoastPose = mood == MascotMood.ROASTING || mood == MascotMood.SPEAKING
        Crossfade(
            targetState = showRoastPose,
            animationSpec = tween(260),
            label = "mascot_pose"
        ) { roasting ->
            Image(
                painter = painterResource(
                    id = if (roasting) R.drawable.img_chispa_roast else R.drawable.img_chispa_mascot
                ),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(164.dp)
                    .scale(animatedScale)
            )
        }
    }
}

@Composable
fun SampleModePill(
    text: String = stringResource(R.string.ai_offline_notice),
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(13.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChispaSecondaryTopBar(
    title: String,
    onBack: () -> Unit,
    actions: @Composable () -> Unit = {}
) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_navigate_back),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        },
        actions = { actions() },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

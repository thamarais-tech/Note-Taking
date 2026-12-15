package com.example.notetaking.ui

import android.content.Intent
import android.os.Bundle
import android.view.animation.OvershootInterpolator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavController
import com.example.notetaking.R
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

class SplashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            SplashScreen(
                activity = this,
                onNavigateMain = {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                }
            )
        }
    }
}

private data class BouncingBalls(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val color: Color
)
@Composable
fun SplashScreen(activity: ComponentActivity,
                 onNavigateMain: () -> Unit){
    var screenSize by remember { mutableStateOf(IntSize.Zero) }
    var isConverging by remember { mutableStateOf(false) }
    var showLogo by remember { mutableStateOf(false) }

    // Trigger re-draws on every frame during the bouncing phase
    var frameTrigger by remember { mutableLongStateOf(0L) }

    val ballRadius = 35f
    var hasInitializedPositions by remember { mutableStateOf(false) }

    val balls = remember {
        listOf(
            BouncingBalls(0f, 0f, 18f, 22f, Color.White),
            BouncingBalls(0f, 0f, -20f, 19f, Color.White),
            BouncingBalls(0f, 0f, 21f, -18f, Color.White),
            BouncingBalls(0f, 0f, -17f, -21f, Color.White)
        )
    }
    // Animation progress for moving balls to the center (0f = bouncing, 1f = center)
    val convergeProgress by animateFloatAsState(
        targetValue = if (isConverging) 1f else 0f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "converge"
    )

    // Animation for revealing the App Logo
    val logoScale by animateFloatAsState(
        targetValue = if (showLogo) 1f else 0.3f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "logoScale"
    )
    val logoAlpha by animateFloatAsState(
        targetValue = if (showLogo) 1f else 0f,
        animationSpec = tween(durationMillis = 500),
        label = "logoAlpha"
    )
    var isShrinking by remember { mutableStateOf(false) }

    // Gradually shrinks balls from 1f (full size) to 0f (gone) once centered
    val shrinkFactor by animateFloatAsState(
        targetValue = if (isShrinking) 0f else 1f,
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "shrink"
    )
    val scale = remember {
        androidx.compose.animation.core.Animatable(0f)
    }
    LaunchedEffect(key1 = true) {
        // Wait until screen dimensions are measured
        while (screenSize.width == 0 || screenSize.height == 0) {
            delay(16L)
        }

        if (!hasInitializedPositions) {
            val w = screenSize.width.toFloat()
            val h = screenSize.height.toFloat()
            val offset = ballRadius * 2.5f

            // Top-left (outside left edge, moving right & down)
            balls[0].x = -offset
            balls[0].y = h * 0.25f
            balls[0].vx = 18f
            balls[0].vy = 22f

            // Top-right (outside right edge, moving left & down)
            balls[1].x = w + offset
            balls[1].y = h * 0.3f
            balls[1].vx = -20f
            balls[1].vy = 19f

            // Bottom-left (outside bottom edge, moving right & up)
            balls[2].x = w * 0.25f
            balls[2].y = h + offset
            balls[2].vx = 21f
            balls[2].vy = -18f

            // Bottom-right (outside right edge, moving left & up)
            balls[3].x = w + offset
            balls[3].y = h * 0.75f
            balls[3].vx = -17f
            balls[3].vy = -21f

            hasInitializedPositions = true
        }
        val bounceDurationMs = 2500L
        val startTime = System.currentTimeMillis()
        scale.animateTo(
            targetValue = 0.7f,
            // tween Animation
            animationSpec = tween(
                durationMillis = 800,
                easing = {
                    OvershootInterpolator(4f).getInterpolation(it)
                }))
        // Phase 1: Bounce around the screen edges
        while (System.currentTimeMillis() - startTime < bounceDurationMs) {
            withFrameNanos { frameTime ->
                if (screenSize.width > 0 && screenSize.height > 0) {
                    balls.forEach { ball ->
                        ball.x += ball.vx
                        ball.y += ball.vy

                        // Left & Right edge collision
                        if (ball.x - ballRadius <= 0f) {
                            ball.x = ballRadius
                            ball.vx = -ball.vx
                        } else if (ball.x + ballRadius >= screenSize.width) {
                            ball.x = screenSize.width - ballRadius
                            ball.vx = -ball.vx
                        }

                        // Top & Bottom edge collision
                        if (ball.y - ballRadius <= 0f) {
                            ball.y = ballRadius
                            ball.vy = -ball.vy
                        } else if (ball.y + ballRadius >= screenSize.height) {
                            ball.y = screenSize.height - ballRadius
                            ball.vy = -ball.vy
                        }
                    }
                    frameTrigger = frameTime
                }
            }
        }

        // Phase 2: Pull balls into the center
        isConverging = true
        delay(650L.milliseconds)

        // Phase 2b: Gradually reduce ball size at the center
        isShrinking = true
        delay(450L.milliseconds)

        // Phase 3: Pop in the App Logo
        showLogo = true
        delay(2000L.milliseconds) // Hold logo visible before navigating
        onNavigateMain()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White) // Change to your brand background color
            .onSizeChanged { screenSize = it },
        contentAlignment = Alignment.Center
    ) {
        // Draw the 4 balls

        Image(
            painter = painterResource(id = R.drawable.ic_background),
            contentDescription = null, // Decorative background
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x590F42FA), Color(0xFF000000)
                        )
                    )
                )
        )
        if (!showLogo || logoAlpha < 1f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Read frameTrigger to ensure Compose redraws every frame
                @Suppress("UNUSED_EXPRESSION")
                frameTrigger

                val centerX = size.width / 2f
                val centerY = size.height / 2f

                balls.forEach { ball ->
                    // Interpolate between current bounced position and screen center
                    val currentX = ball.x + (centerX - ball.x) * convergeProgress
                    val currentY = ball.y + (centerY - ball.y) * convergeProgress
                    // Shrink slightly as they merge
                    val currentRadius = ballRadius * (1f - (convergeProgress * 0.4f)) * shrinkFactor

                    drawCircle(
                        color = ball.color,
                        radius = currentRadius,
                        center = Offset(currentX, currentY)
                    )
                }
            }
        }
        if (showLogo) {
            Image(
                painter = painterResource(id = R.drawable.ic_app_logo), // Replace with your logo
                contentDescription = "App Logo",
                modifier = Modifier
                    .size(160.dp)
                    .scale(logoScale)
                    .alpha(logoAlpha)
            )
        }
    }

}
package tw.local.cutepets

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

val Cream = Color(0xFFFFF8E1)
val Ink = Color(0xFF5D4037)
val Pink = Color(0xFFF48FB1)
val Sky = Color(0xFF81D4FA)
val Sun = Color(0xFFFFCA28)

val PastelBg = Brush.verticalGradient(listOf(Color(0xFFFFF3E0), Color(0xFFFCE4EC), Color(0xFFE1F5FE)))

/** 目前的素材庫，給 Glyph 找美術圖示用 */
val LocalRepo = staticCompositionLocalOf<Repo?> { null }

/** emoji ↔ 美術圖示檔名（assets/ui/<名稱>.webp）。有美術圖就用圖，沒有就顯示 emoji */
object UiIcons {
    private val base = mapOf(
        "🏠" to "home", "🛋️" to "living", "🍽️" to "kitchen", "🛁" to "bath", "🛏️" to "bed", "👗" to "closet",
        "🎮" to "games", "📖" to "album", "⭐" to "star", "🔒" to "lock", "🌙" to "moon", "☀️" to "sun",
        "🚿" to "shower", "🧼" to "soap", "⬅️" to "back", "🎁" to "gift",
        "🍗" to "m_hunger", "😊" to "m_happy", "⚡" to "m_energy",
        "🧺" to "game_catch", "🫧" to "game_bubble", "🃏" to "game_memory", "🌳" to "bush",
    )
    fun name(emoji: String): String? = base[emoji] ?: Foods.all.firstOrNull { Foods.emoji(it) == emoji }?.let { "food_$it" }
}

@Composable
fun Glyph(emoji: String, size: Dp, modifier: Modifier = Modifier) {
    val img = UiIcons.name(emoji)?.let { LocalRepo.current?.ui(it) }
    if (img != null) {
        androidx.compose.foundation.Image(img, null, modifier.size(size))
    } else {
        Text(emoji, fontSize = (size.value * 0.78f).sp, modifier = modifier)
    }
}

private fun Color.lighter(k: Float) = Color(red + (1f - red) * k, green + (1f - green) * k, blue + (1f - blue) * k, alpha)

/** 大圓形按鈕：糖果質感（漸層＋上方反光），按下會 Q 彈縮一下 */
@Composable
fun RoundButton(
    emoji: String,
    label: String?,
    color: Color,
    size: Dp = 88.dp,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val sc by androidx.compose.animation.core.animateFloatAsState(
        if (pressed) 0.86f else 1f,
        androidx.compose.animation.core.spring(dampingRatio = 0.4f, stiffness = 600f), label = "press",
    )
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .scale(sc)
                .size(size)
                .shadow(8.dp, CircleShape, spotColor = color)
                .background(Brush.verticalGradient(listOf(color.lighter(0.45f), color)), CircleShape)
                .border(3.dp, Color.White, CircleShape)
                .clickable(interactionSource = src, indication = null, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawOval(
                    Color.White.copy(alpha = 0.45f),
                    topLeft = androidx.compose.ui.geometry.Offset(this.size.width * 0.2f, this.size.height * 0.08f),
                    size = androidx.compose.ui.geometry.Size(this.size.width * 0.6f, this.size.height * 0.3f),
                )
            }
            Glyph(emoji, size * 0.58f)
        }
        if (label != null) {
            Text(
                label, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

/** 要按住 holdMs 毫秒才會觸發的按鈕（給家長用，小朋友亂按不會觸發）。 */
@Composable
fun HoldButton(
    emoji: String,
    size: Dp = 64.dp,
    holdMs: Int = 2000,
    onTap: () -> Unit = {},
    onDone: () -> Unit,
) {
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    Box(
        Modifier
            .size(size)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown()
                    val job = scope.launch {
                        progress.snapTo(0f)
                        progress.animateTo(1f, tween(holdMs, easing = LinearEasing))
                    }
                    val up = withTimeoutOrNull(holdMs.toLong()) { waitForUpOrCancellation() }
                    job.cancel()
                    scope.launch { progress.snapTo(0f) }
                    if (up == null) {
                        onDone()
                        waitForUpOrCancellation()
                    } else {
                        onTap()
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(Color.White.copy(alpha = 0.85f))
            val w = 6.dp.toPx()
            drawArc(
                color = Pink, startAngle = -90f, sweepAngle = 360f * progress.value, useCenter = false,
                style = Stroke(w, cap = StrokeCap.Round),
                topLeft = androidx.compose.ui.geometry.Offset(w / 2, w / 2),
                size = androidx.compose.ui.geometry.Size(this.size.width - w, this.size.height - w),
            )
        }
        Glyph(emoji, size * 0.55f)
    }
}

/** 小標籤（星星數、名字） */
@Composable
fun Chip(text: String, bg: Color = Color.White.copy(alpha = 0.9f), size: TextUnit = 24.sp) {
    Box(
        Modifier
            .shadow(3.dp, RoundedCornerShape(50))
            .background(bg, RoundedCornerShape(50))
            .padding(horizontal = 18.dp, vertical = 8.dp),
    ) {
        Text(text, fontSize = size, fontWeight = FontWeight.Bold, color = Ink, textAlign = TextAlign.Center)
    }
}

// ───────── 粒子特效（愛心、星星、彩帶） ─────────

class Burst(
    val fx: Float,          // 起點在畫面的相對位置 0..1
    val fy: Float,
    val emojis: List<String>,
    val count: Int = 8,
    val spread: Float = 0.35f,   // 飛多遠（相對畫面寬）
    val rise: Float = 0.25f,     // 往上飄多少（相對畫面高）
    val gravity: Float = 0f,     // >0 會往下掉（彩帶用）
    val durationMs: Int = 1300,
    val sizeSp: Int = 36,
) {
    val id: Long = Random.nextLong()
}

class Particles {
    val list: SnapshotStateList<Burst> = mutableStateListOf()
    fun add(b: Burst) {
        if (list.size > 12) list.removeAt(0)
        list.add(b)
    }
    fun hearts(fx: Float, fy: Float) = add(Burst(fx, fy, listOf("💖", "💗", "💕", "💓", "❤️"), count = 8))
    fun stars(fx: Float, fy: Float) = add(Burst(fx, fy, listOf("⭐", "🌟", "✨"), count = 9))
    fun confetti() = add(
        Burst(0.5f, -0.05f, listOf("🎉", "🎊", "⭐", "🌟", "💖", "🎈", "✨"), count = 36,
            spread = 0.7f, rise = -0.2f, gravity = 1.1f, durationMs = 2600, sizeSp = 34)
    )
}

private class P(val angle: Float, val dist: Float, val emoji: String, val spin: Float, val scale: Float)

@Composable
fun ParticleLayer(particles: Particles) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val w = constraints.maxWidth.toFloat()
        val h = constraints.maxHeight.toFloat()
        for (b in particles.list) {
            key(b.id) { BurstView(b, w, h) { particles.list.remove(b) } }
        }
    }
}

@Composable
private fun BurstView(b: Burst, w: Float, h: Float, done: () -> Unit) {
    val p = remember { Animatable(0f) }
    val parts = remember {
        List(b.count) {
            val a = if (b.gravity > 0f) Random.nextFloat() * Math.PI.toFloat() + Math.PI.toFloat()
            else Random.nextFloat() * 2f * Math.PI.toFloat()
            P(a, (0.4f + Random.nextFloat() * 0.6f), b.emojis.random(), Random.nextFloat() * 360f - 180f,
                0.7f + Random.nextFloat() * 0.6f)
        }
    }
    LaunchedEffect(Unit) {
        p.animateTo(1f, tween(b.durationMs, easing = LinearOutSlowInEasing))
        done()
    }
    val half = with(LocalDensity.current) { (b.sizeSp / 2).sp.toPx() }
    Box(Modifier.fillMaxSize()) {
        for (q in parts) {
            val t = p.value
            val ox = b.fx * w
            val oy = b.fy * h
            val x = ox + cos(q.angle) * q.dist * b.spread * w * t
            val y = if (b.gravity > 0f)
                oy + q.dist * h * b.gravity * t + sin(q.angle * 3) * 0.05f * w
            else oy + sin(q.angle) * q.dist * b.spread * w * t - b.rise * h * t
            Text(
                q.emoji,
                fontSize = (b.sizeSp * q.scale).sp,
                modifier = Modifier
                    .offset { IntOffset((x - half).roundToInt(), (y - half).roundToInt()) }
                    .graphicsLayer {
                        alpha = if (t < 0.7f) 1f else (1f - t) / 0.3f
                        rotationZ = q.spin * t
                    },
            )
        }
    }
}

/** 對話泡泡 */
@Composable
fun Bubble(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier
            .shadow(4.dp, RoundedCornerShape(24.dp))
            .background(Color.White, RoundedCornerShape(24.dp))
            .padding(horizontal = 20.dp, vertical = 10.dp),
    ) {
        Text(text, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Ink)
    }
}

@Composable
fun BigTextButton(text: String, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    Box(
        modifier
            .scale(if (pressed) 0.94f else 1f)
            .shadow(4.dp, RoundedCornerShape(20.dp))
            .background(color, RoundedCornerShape(20.dp))
            .clickable(interactionSource = src, indication = null, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink, textAlign = TextAlign.Center)
    }
}


package tw.local.cutepets

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

private val CALM_ROLES = setOf("stand", "sit", "sleep")
private val NightBlue = Color(0xFF0D1B3E)

@Composable
fun PlayScreen(game: Game, a: Animal, resumed: Boolean, go: (Screen) -> Unit) {
    val repo = game.repo
    val stand = a.poseIndex("stand") ?: 0
    val sit = a.poseIndex("sit")
    val sleepIdx = a.poseIndex("sleep")
    val funPool = remember(a) { (0 until a.poseCount).filter { a.roles[it] !in CALM_ROLES }.ifEmpty { listOf(stand) } }
    val hasJump = a.poseIndex("jump") != null

    var pose by remember(a) { mutableIntStateOf(stand) }
    var sleeping by remember(a) { mutableStateOf(false) }
    var touchSeq by remember { mutableIntStateOf(0) }
    var bubble by remember { mutableStateOf<String?>(null) }
    var bubbleSeq by remember { mutableIntStateOf(0) }
    val taps = remember { ArrayDeque<Long>() }
    val jumpY = remember { Animatable(0f) }
    val wiggle = remember { Animatable(0f) }
    val dark = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    fun say(text: String) {
        bubble = text
        bubbleSeq++
    }

    fun hop(height: Float) {
        scope.launch {
            jumpY.snapTo(0f)
            jumpY.animateTo(height, tween(200))
            jumpY.animateTo(0f, spring(dampingRatio = 0.45f, stiffness = 300f))
        }
    }

    fun shake(amount: Float) {
        scope.launch {
            for (k in 0 until 6) wiggle.animateTo(if (k % 2 == 0) amount else -amount, tween(70))
            wiggle.animateTo(0f, tween(80))
        }
    }

    LaunchedEffect(a) { game.unlock(a, stand) }

    // 一陣子沒碰牠，牠會自己坐下來
    LaunchedEffect(a, touchSeq, sleeping) {
        if (!sleeping && sit != null) {
            delay(7000)
            pose = sit
            game.unlock(a, sit)
            say("我坐一下下～")
        }
    }
    // 泡泡自動消失
    LaunchedEffect(bubbleSeq) {
        if (bubbleSeq > 0) {
            delay(1800)
            bubble = null
        }
    }
    // 睡覺：變暗＋搖籃曲＋偶爾打呼
    LaunchedEffect(sleeping) { dark.animateTo(if (sleeping) 0.72f else 0f, tween(1200)) }
    LaunchedEffect(sleeping, resumed) {
        if (sleeping && resumed) game.sfx.startLullaby() else game.sfx.stopLullaby()
    }
    LaunchedEffect(sleeping) {
        if (sleeping) while (true) {
            delay(9000)
            game.sfx.play("snore", volume = 0.4f)
        }
    }
    DisposableEffect(Unit) { onDispose { game.sfx.stopLullaby() } }

    fun tapAnimal() {
        touchSeq++
        if (sleeping) {
            say("噓～睡覺中 💤")
            shake(3f)
            return
        }
        val now = System.currentTimeMillis()
        taps.addLast(now)
        while (taps.isNotEmpty() && now - taps.first() > 2500) taps.removeFirst()
        if (taps.size >= 6) {
            // 點太多下：害羞了
            taps.clear()
            game.sfx.play("shy")
            say("哎呀～害羞了啦 😳")
            shake(8f)
            game.particles.add(Burst(0.5f, 0.38f, listOf("💗", "😳", "💕"), count = 10))
            return
        }
        val bigJump = !hasJump && Random.nextInt(3) == 0
        val next = if (bigJump) stand else funPool.filter { it != pose }.ifEmpty { funPool }.random()
        pose = next
        game.unlock(a, next)
        game.sfx.play(a.voice, rate = 0.9f + Random.nextFloat() * 0.3f)
        game.sfx.play("sparkle", volume = 0.5f)
        game.particles.hearts(0.5f, 0.42f)
        if (bigJump || a.roles[next] == "jump") {
            game.sfx.play("boing", volume = 0.6f)
            hop(1f)
        } else {
            hop(0.3f)
        }
    }

    fun toggleSleep() {
        touchSeq++
        if (!sleeping) {
            sleeping = true
            sleepIdx?.let { pose = it; game.unlock(a, it) }
            game.sfx.play("pop")
            say("晚安～ 🌙")
        } else {
            sleeping = false
            val wake = a.poseIndex("jump") ?: a.poseIndex("wave") ?: stand
            pose = wake
            game.unlock(a, wake)
            game.sfx.play(a.voice)
            game.sfx.play("sparkle", volume = 0.6f)
            game.particles.stars(0.5f, 0.42f)
            say("早安！☀️")
            hop(1f)
        }
    }

    Box(Modifier.fillMaxSize()) {
        // 背景：角色的場景大圖
        if (repo.hasScene(a)) {
            Image(repo.scene(a), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0x33FFFFFF), Color(0x99FFFFFF), Color(0xCCFFFFFF)))),
        )
        // 夜晚
        if (dark.value > 0.01f) {
            Box(Modifier.fillMaxSize().background(NightBlue.copy(alpha = dark.value)))
        }
        if (sleeping) NightSky()

        // 角色
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(top = 90.dp, bottom = 230.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(Modifier.height(64.dp), contentAlignment = Alignment.Center) {
                val b = bubble
                if (b != null) Bubble(b)
            }
            Box(
                Modifier
                    .fillMaxWidth(0.86f)
                    .aspectRatio(1f),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val w = size.width * (0.55f - jumpY.value * 0.15f)
                    drawOval(
                        Color.Black.copy(alpha = 0.12f),
                        topLeft = Offset((size.width - w) / 2, size.height * 0.9f),
                        size = Size(w, size.height * 0.07f),
                    )
                }
                Image(
                    repo.pose(a, pose), a.name,
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationY = -jumpY.value * size.height * 0.35f
                            rotationZ = wiggle.value
                        }
                        .clickable(remember { MutableInteractionSource() }, null) { tapAnimal() },
                )
                if (sleeping) Zzz(Modifier.align(Alignment.TopEnd))
            }
        }

        // 上方
        Row(
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoundButton("🏠", null, Color.White, size = 64.dp) {
                game.sfx.play("pop"); go(Screen.Home)
            }
            Spacer(Modifier.size(12.dp))
            Chip(a.name, bg = a.color.copy(alpha = 0.9f))
            Spacer(Modifier.weight(1f))
            Chip("⭐ ${game.progress.stars}")
        }

        // 下方
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (!sleeping) {
                // 換朋友
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(bottom = 14.dp)) {
                    for (o in repo.animals) {
                        val oi = o.poseIndex("stand") ?: 0
                        Box(
                            Modifier
                                .size(if (o.id == a.id) 64.dp else 56.dp)
                                .shadow(3.dp, CircleShape)
                                .background(o.color.copy(alpha = 0.7f), CircleShape)
                                .border(if (o.id == a.id) 4.dp else 2.dp, Color.White, CircleShape)
                                .clickable(remember { MutableInteractionSource() }, null) {
                                    if (o.id != a.id) {
                                        game.sfx.play(o.voice); go(Screen.Play(o))
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(repo.thumb(o, oi), o.name, Modifier.fillMaxSize().padding(4.dp))
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(26.dp), verticalAlignment = Alignment.Bottom) {
                if (!sleeping) {
                    RoundButton("🍽️", "餵食", Color(0xFFFFCC80)) { game.sfx.play("pop"); go(Screen.Feed) }
                }
                RoundButton(
                    if (sleeping) "☀️" else "🌙",
                    if (sleeping) "起床" else "睡覺",
                    if (sleeping) Sun else Color(0xFF9FA8DA),
                    size = 100.dp,
                ) { toggleSleep() }
                if (!sleeping) {
                    RoundButton("📖", "收集冊", Color(0xFFB2EBF2)) { game.sfx.play("pop"); go(Screen.Album) }
                }
            }
        }
    }
}

@Composable
private fun NightSky() {
    val stars = remember {
        List(14) { Triple(Random.nextFloat(), Random.nextFloat() * 0.55f, Random.nextFloat()) }
    }
    val inf = rememberInfiniteTransition(label = "twinkle")
    val t by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1600), RepeatMode.Reverse), label = "t")
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight
        Text("🌙", fontSize = 64.sp, modifier = Modifier.offset(x = w * 0.72f, y = h * 0.12f))
        for ((x, y, ph) in stars) {
            val a = 0.3f + 0.7f * (if (ph > 0.5f) t else 1f - t)
            Text(
                if (ph > 0.7f) "⭐" else "✨", fontSize = (14 + ph * 16).sp,
                modifier = Modifier
                    .offset(x = w * x, y = h * y)
                    .graphicsLayer { alpha = a },
            )
        }
    }
}

@Composable
private fun Zzz(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "zzz")
    val t by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(2200)), label = "t")
    Box(modifier.size(120.dp)) {
        for (k in 0 until 3) {
            val p = (t + k / 3f) % 1f
            Text(
                "💤", fontSize = (22 + k * 8).sp,
                modifier = Modifier
                    .offset(x = (10 + k * 22).dp, y = (90 - p * 90).dp)
                    .graphicsLayer { alpha = 1f - p },
            )
        }
    }
}

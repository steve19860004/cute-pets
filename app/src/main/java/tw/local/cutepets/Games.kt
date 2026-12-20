package tw.local.cutepets

import android.graphics.Paint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

// ───────── 遊戲選單 ─────────

@Composable
fun GamesMenu(game: Game, a: Animal, go: (Screen) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            RoundButton("⬅️", null, Color.White, size = 60.dp) { game.sfx.play("pop"); go(Screen.Pet(a)) }
            Spacer(Modifier.weight(1f))
            Text("🎮 小遊戲", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF6A1B9A))
            Spacer(Modifier.weight(1f))
            Chip("⭐ ${game.progress.stars}")
        }
        Spacer(Modifier.height(10.dp))
        Text("誰要一起玩？", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(vertical = 8.dp)) {
            for (o in game.repo.animals) {
                val sel = o.id == a.id
                Box(
                    Modifier
                        .size(if (sel) 70.dp else 58.dp)
                        .shadow(3.dp, CircleShape)
                        .background(o.color.copy(alpha = if (sel) 0.9f else 0.5f), CircleShape)
                        .border(if (sel) 4.dp else 2.dp, Color.White, CircleShape)
                        .clickable(remember { MutableInteractionSource() }, null) {
                            game.sfx.play(o.voice); go(Screen.Games(o))
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Image(game.repo.thumb(o, o.stand), o.name, Modifier.fillMaxSize().padding(4.dp))
                }
            }
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            for (k in GameKind.entries) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .shadow(5.dp, RoundedCornerShape(26.dp))
                        .background(Color.White, RoundedCornerShape(26.dp))
                        .clickable(remember { MutableInteractionSource() }, null) {
                            game.sfx.play("pop"); go(Screen.Play(a, k))
                        }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(72.dp).background(a.color.copy(alpha = 0.35f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) { Glyph(k.emoji, 50.dp) }
                    Column(Modifier.padding(start = 14.dp)) {
                        Text(k.title, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                        Text(k.desc, fontSize = 16.sp, color = Ink.copy(alpha = 0.75f))
                    }
                }
            }
        }
    }
}

@Composable
fun MiniGame(game: Game, a: Animal, kind: GameKind, go: (Screen) -> Unit) {
    val exit = { go(Screen.Games(a)) }
    var round by remember { mutableIntStateOf(0) }
    key(round) {
        when (kind) {
            GameKind.CATCH -> CatchGame(game, a, exit) { round++ }
            GameKind.BUBBLE -> BubbleGame(game, a, exit) { round++ }
            GameKind.MEMORY -> MemoryGame(game, exit) { round++ }
            GameKind.HIDE -> HideGame(game, a, exit) { round++ }
            GameKind.FEED -> FeedMatchGame(game, exit)
        }
    }
}

@Composable
private fun GameHud(title: String, left: String, score: String, onExit: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoundButton("⬅️", null, Color.White, size = 56.dp) { onExit() }
        Spacer(Modifier.width(10.dp))
        Chip(title, size = 20.sp)
        Spacer(Modifier.weight(1f))
        Chip(left, size = 20.sp)
        Spacer(Modifier.width(8.dp))
        Chip(score, size = 20.sp)
    }
}

/** 結算畫面：星星一顆一顆跳出來 */
@Composable
private fun GameOver(game: Game, title: String, stars: Int, onAgain: () -> Unit, onExit: () -> Unit) {
    var shown by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        game.progress.addStars(stars)
        game.sfx.play("cheer")
        game.particles.confetti()
        for (i in 1..stars) {
            delay(350)
            shown = i
            game.sfx.play("coin", rate = 1f + i * 0.05f)
        }
    }
    Box(
        Modifier.fillMaxSize().background(Color(0x99000000)).clickable(remember { MutableInteractionSource() }, null) {},
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .padding(24.dp)
                .shadow(12.dp, RoundedCornerShape(36.dp))
                .background(Cream, RoundedCornerShape(36.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("🎉", fontSize = 64.sp)
            Text(title, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Ink, textAlign = TextAlign.Center)
            Spacer(Modifier.height(10.dp))
            Text("得到 ${"⭐".repeat(shown)}", fontSize = 34.sp)
            Text("＋$stars 顆星星，可以去衣櫥買衣服！", fontSize = 18.sp, color = Ink)
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BigTextButton("🔁 再玩一次", Color(0xFFC8E6C9)) { game.sfx.play("pop"); onAgain() }
                BigTextButton("⬅️ 回選單", Color(0xFFFFE0B2)) { game.sfx.play("pop"); onExit() }
            }
        }
    }
}

private val emojiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }

private fun android.graphics.Canvas.emoji(s: String, x: Float, y: Float, size: Float, alpha: Int = 255) {
    emojiPaint.textSize = size
    emojiPaint.alpha = alpha
    drawText(s, x, y + size * 0.35f, emojiPaint)
    emojiPaint.alpha = 255
}

// ───────── 接食物 ─────────

private class Fall(var x: Float, var y: Float, val vy: Float, val e: String, val bad: Boolean, var spin: Float)

@Composable
private fun CatchGame(game: Game, a: Animal, onExit: () -> Unit, onAgain: () -> Unit) {
    val pet = remember { game.newPet(a).apply { wander = false } }
    val items = remember { ArrayList<Fall>() }
    var score by remember { mutableIntStateOf(0) }
    var left by remember { mutableFloatStateOf(30f) }
    var over by remember { mutableStateOf(false) }
    var frame by remember { mutableLongStateOf(0L) }
    var target by remember { mutableFloatStateOf(-1f) }
    val density = LocalDensity.current.density
    LaunchedEffect(Unit) { game.dressUp(pet); pet.say("左右移動接住食物！", 2.5f) }

    LaunchedEffect(Unit) {
        var last = 0L
        var spawn = 0.5f
        while (!over) {
            withFrameNanos { n ->
                val dt = if (last == 0L) 0f else ((n - last) / 1e9f).coerceAtMost(0.05f)
                last = n
                frame = n
                if (pet.size <= 0f) return@withFrameNanos
                left -= dt
                if (left <= 0f) { left = 0f; over = true }
                // 跟著手指移動
                if (target >= 0f) {
                    val dx = (target - pet.x) * min(1f, dt * 12f)
                    pet.x = (pet.x + dx).coerceIn(pet.size / 2f, pet.areaW - pet.size / 2f)
                    pet.lean.kick(-dx / pet.size * 6f)
                }
                // 產生食物
                spawn -= dt
                if (spawn <= 0f) {
                    val hard = 1f + (30f - left) / 30f
                    spawn = (0.9f / hard).coerceAtLeast(0.45f)
                    val bad = Random.nextInt(9) == 0
                    val e = if (bad) "🌶️" else if (Random.nextInt(5) == 0) Foods.emoji(a.food) else listOf("🍎", "🍓", "🍌", "🧀", "🐟", "🥕", "⭐").random()
                    items += Fall(
                        pet.size * 0.3f + Random.nextFloat() * (pet.areaW - pet.size * 0.6f), -40f * density,
                        (140f + Random.nextFloat() * 80f) * density * hard, e, bad, Random.nextFloat() * 360f,
                    )
                }
                val it = items.iterator()
                while (it.hasNext()) {
                    val f = it.next()
                    f.y += f.vy * dt
                    f.spin += dt * 90f
                    val top = pet.y - pet.size * 0.75f
                    val bottom = pet.y - pet.size * 0.15f
                    if (f.y in top..bottom && abs(f.x - pet.x) < pet.size * 0.33f) {
                        it.remove()
                        if (f.bad) {
                            game.sfx.play("nope")
                            pet.say("好辣！🔥", 1.2f)
                            pet.emote("🥵", 1.5f)
                            pet.shakeHead()
                        } else {
                            score++
                            game.sfx.play("chomp", minGapMs = 100)
                            pet.squash.kick(3.5f)
                            pet.burst(listOf("✨", f.e), 3, sizeMul = 0.7f)
                            if (f.e == Foods.emoji(a.food)) {
                                game.sfx.play("yum")
                                pet.say("最愛吃的！", 1f)
                                pet.emote("😍", 1f)
                            }
                            if (score % 5 == 0) {
                                game.sfx.play("coin")
                                pet.setPose(game.happyPose(pet))
                            }
                        }
                    } else if (f.y > pet.areaH + 60f * density) {
                        it.remove()
                    }
                }
            }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFB3E5FC), Color(0xFFDCEDC8), Color(0xFFAED581)))),
    ) {
        game.repo.bg("sky")?.let { Image(it, null, Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop) }
        Column(Modifier.fillMaxSize()) {
            GameHud("🧺 接食物", "⏱ ${left.toInt()}", "🍎 $score", onExit)
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val d = awaitFirstDown()
                            target = d.position.x
                            while (true) {
                                val ev = awaitPointerEvent()
                                val ch = ev.changes.firstOrNull() ?: break
                                if (!ch.pressed) break
                                target = ch.position.x
                                ch.consume()
                            }
                        }
                    },
            ) {
                Text("☁️", fontSize = 60.sp, modifier = Modifier.offset(x = 20.dp, y = 10.dp).graphicsLayer { alpha = 0.8f })
                Text("☁️", fontSize = 44.sp, modifier = Modifier.align(Alignment.TopEnd).offset(x = (-30).dp, y = 60.dp).graphicsLayer { alpha = 0.8f })
                PetView(pet, 170.dp, Modifier.fillMaxSize(), interactive = false)
                Canvas(Modifier.fillMaxSize()) {
                    frame
                    drawIntoCanvas { c ->
                        for (f in items) {
                            c.nativeCanvas.save()
                            c.nativeCanvas.rotate(sin(f.spin / 30f) * 15f, f.x, f.y)
                            c.nativeCanvas.emoji(f.e, f.x, f.y, 44f * density)
                            c.nativeCanvas.restore()
                        }
                    }
                }
                Text(
                    "手指在畫面上左右滑動",
                    fontSize = 16.sp, color = Ink.copy(alpha = 0.6f),
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp),
                )
            }
        }
        if (over) GameOver(game, "接到 $score 個！", (score / 4).coerceIn(1, 5), onAgain, onExit)
    }
}

// ───────── 戳泡泡 ─────────

private class Bub(var x: Float, var y: Float, val r: Float, val vy: Float, val e: String, val ph: Float)
private class Drop(var x: Float, var y: Float, val vx: Float, val vy: Float, var life: Float)

@Composable
private fun BubbleGame(game: Game, a: Animal, onExit: () -> Unit, onAgain: () -> Unit) {
    val pet = remember { game.newPet(a).apply { wander = false } }
    val bubs = remember { ArrayList<Bub>() }
    val drops = remember { ArrayList<Drop>() }
    var score by remember { mutableIntStateOf(0) }
    var left by remember { mutableFloatStateOf(30f) }
    var over by remember { mutableStateOf(false) }
    var frame by remember { mutableLongStateOf(0L) }
    var area by remember { mutableStateOf(Offset(1f, 1f)) }
    var time by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current.density
    val contents = remember(a) { listOf("⭐", "💖", "🍓", "🎈", "🌸", Foods.emoji(a.food), "🐟", "🍬") }
    LaunchedEffect(Unit) { game.dressUp(pet); pet.say("快戳泡泡！", 2f) }

    LaunchedEffect(Unit) {
        var last = 0L
        var spawn = 0.2f
        while (!over) {
            withFrameNanos { n ->
                val dt = if (last == 0L) 0f else ((n - last) / 1e9f).coerceAtMost(0.05f)
                last = n
                frame = n
                time += dt
                left -= dt
                if (left <= 0f) { left = 0f; over = true }
                spawn -= dt
                if (spawn <= 0f && area.x > 10f) {
                    spawn = 0.42f + Random.nextFloat() * 0.25f
                    val r = (34f + Random.nextFloat() * 22f) * density
                    bubs += Bub(r + Random.nextFloat() * (area.x - 2 * r), area.y + r, r, (70f + Random.nextFloat() * 70f) * density, contents.random(), Random.nextFloat() * 6f)
                }
                val it = bubs.iterator()
                while (it.hasNext()) {
                    val b = it.next()
                    b.y -= b.vy * dt
                    if (b.y < -b.r) it.remove()
                }
                val di = drops.iterator()
                while (di.hasNext()) {
                    val d = di.next()
                    d.x += d.vx * dt; d.y += d.vy * dt; d.life -= dt
                    if (d.life <= 0f) di.remove()
                }
            }
        }
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFE1F5FE), Color(0xFFF3E5F5))))) {
        game.repo.bg("bubbles")?.let { Image(it, null, Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop) }
        Column(Modifier.fillMaxSize()) {
            GameHud("🫧 戳泡泡", "⏱ ${left.toInt()}", "🫧 $score", onExit)
            Box(Modifier.weight(1f).fillMaxWidth().navigationBarsPadding()) {
                PetView(
                    pet, 150.dp,
                    Modifier.align(Alignment.BottomStart).fillMaxWidth(0.5f).height(200.dp),
                    interactive = false,
                )
                Canvas(
                    Modifier
                        .fillMaxSize()
                        .onSizeChanged { area = Offset(it.width.toFloat(), it.height.toFloat()) }
                        .pointerInput(Unit) {
                            detectTapGestures { p ->
                                val hit = bubs.lastOrNull { b ->
                                    val wx = b.x + sin(time * 2f + b.ph) * 12f * density
                                    (p.x - wx) * (p.x - wx) + (p.y - b.y) * (p.y - b.y) < (b.r * 1.15f) * (b.r * 1.15f)
                                }
                                if (hit != null && !over) {
                                    bubs.remove(hit)
                                    score++
                                    game.sfx.play("bubble", rate = 0.8f + Random.nextFloat() * 0.6f)
                                    repeat(8) { k ->
                                        val ang = k * PI.toFloat() / 4f
                                        drops += Drop(hit.x, hit.y, cos(ang) * 160f * density, sin(ang) * 160f * density, 0.4f)
                                    }
                                    if (score % 6 == 0) {
                                        game.sfx.play("coin")
                                        pet.hop(1f)
                                        pet.say(listOf("好厲害！", "哇～", "再來再來！").random(), 1.2f)
                                        pet.setPose(game.happyPose(pet))
                                    }
                                }
                            }
                        },
                ) {
                    frame
                    for (b in bubs) {
                        val wx = b.x + sin(time * 2f + b.ph) * 12f * density
                        drawCircle(
                            Brush.radialGradient(
                                listOf(Color(0x33FFFFFF), Color(0x5581D4FA), Color(0x99B39DDB)),
                                center = Offset(wx, b.y), radius = b.r,
                            ),
                            radius = b.r, center = Offset(wx, b.y),
                        )
                        drawCircle(Color.White.copy(alpha = 0.8f), radius = b.r, center = Offset(wx, b.y), style = Stroke(2.5f * density))
                        drawCircle(Color.White.copy(alpha = 0.85f), radius = b.r * 0.18f, center = Offset(wx - b.r * 0.4f, b.y - b.r * 0.4f))
                        drawIntoCanvas { it.nativeCanvas.emoji(b.e, wx, b.y, b.r * 0.9f) }
                    }
                    for (d in drops) {
                        drawCircle(Color(0xFF81D4FA).copy(alpha = (d.life / 0.4f).coerceIn(0f, 1f)), radius = 5f * density, center = Offset(d.x, d.y))
                    }
                }
            }
        }
        if (over) GameOver(game, "戳破 $score 個泡泡！", (score / 6).coerceIn(1, 5), onAgain, onExit)
    }
}

// ───────── 翻牌配對 ─────────

private data class Card(val pair: Int, val animal: Animal, val pose: Int)

@Composable
private fun MemoryGame(game: Game, onExit: () -> Unit, onAgain: () -> Unit) {
    val cards = remember {
        val all = game.repo.animals.flatMap { an -> (0 until an.poseCount).map { an to it } }.shuffled().take(6)
        all.flatMapIndexed { idx, (an, p) -> listOf(Card(idx, an, p), Card(idx, an, p)) }.shuffled()
    }
    val up = remember { mutableStateListOf(*Array(cards.size) { false }) }
    val done = remember { mutableStateListOf(*Array(cards.size) { false }) }
    var first by remember { mutableIntStateOf(-1) }
    var busy by remember { mutableStateOf(false) }
    var moves by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val finished = done.all { it }

    fun tap(i: Int) {
        if (busy || up[i] || done[i]) return
        game.sfx.play("flip")
        up[i] = true
        if (first < 0) {
            first = i
            return
        }
        val j = first
        first = -1
        moves++
        if (cards[i].pair == cards[j].pair) {
            done[i] = true; done[j] = true
            game.sfx.play("sparkle")
            game.sfx.play(cards[i].animal.voice, minGapMs = 0)
            game.unlock(cards[i].animal, cards[i].pose)
        } else {
            busy = true
            scope.launch {
                delay(900)
                up[i] = false; up[j] = false
                game.sfx.play("flip", rate = 0.8f)
                busy = false
            }
        }
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFFFF8E1), Color(0xFFFFECB3))))) {
        Column(Modifier.fillMaxSize().navigationBarsPadding()) {
            GameHud("🃏 翻牌配對", "👆 $moves 次", "✅ ${done.count { it } / 2}/6", onExit)
            Text(
                "翻兩張一樣的圖片！",
                fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Column(
                Modifier.weight(1f).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
            ) {
                for (r in 0 until 4) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (c in 0 until 3) {
                            val i = r * 3 + c
                            if (i < cards.size) {
                                MemoryCard(game, cards[i], up[i] || done[i], done[i], Modifier.weight(1f)) { tap(i) }
                            }
                        }
                    }
                }
            }
        }
        if (finished) {
            val stars = when {
                moves <= 9 -> 4
                moves <= 13 -> 3
                else -> 2
            }
            GameOver(game, "全部配對成功！\n用了 $moves 次", stars, onAgain, onExit)
        }
    }
}

@Composable
private fun MemoryCard(game: Game, card: Card, faceUp: Boolean, matched: Boolean, modifier: Modifier, onTap: () -> Unit) {
    val rot by animateFloatAsState(if (faceUp) 180f else 0f, tween(350), label = "flip")
    val pop by animateFloatAsState(if (matched) 1.06f else 1f, tween(300), label = "pop")
    Box(
        modifier
            .aspectRatio(0.82f)
            .graphicsLayer {
                rotationY = rot
                cameraDistance = 12f * density
                scaleX = pop; scaleY = pop
            }
            .shadow(5.dp, RoundedCornerShape(18.dp))
            .background(
                if (rot > 90f) Brush.verticalGradient(listOf(Color.White, card.animal.color.copy(alpha = 0.4f)))
                else Brush.linearGradient(listOf(Color(0xFFFFAB91), Color(0xFFF48FB1))),
                RoundedCornerShape(18.dp),
            )
            .border(3.dp, if (matched) Sun else Color.White, RoundedCornerShape(18.dp))
            .clickable(remember { MutableInteractionSource() }, null) { onTap() },
        contentAlignment = Alignment.Center,
    ) {
        if (rot > 90f) {
            Image(
                game.repo.thumb(card.animal, card.pose), null,
                Modifier.fillMaxSize().padding(6.dp).graphicsLayer { rotationY = 180f },
            )
        } else {
            Text("🐾", fontSize = 40.sp)
        }
    }
}

// ───────── 躲貓貓 ─────────

private enum class HidePhase { INTRO, HIDING, SHUFFLE, GUESS, FOUND, DONE }

@Composable
private fun HideGame(game: Game, a: Animal, onExit: () -> Unit, onAgain: () -> Unit) {
    val n = 3
    var round by remember { mutableIntStateOf(1) }
    var phase by remember { mutableStateOf(HidePhase.INTRO) }
    var hideIn by remember { mutableIntStateOf(0) }       // 哪一叢（邏輯編號）
    val slotOf = remember { mutableStateListOf(0, 1, 2) }  // 第 k 叢目前在第幾個位置
    val bushX = remember { List(n) { k -> Animatable(k.toFloat()) } }
    val shake = remember { List(n) { Animatable(0f) } }
    val petP = remember { Animatable(0f) }                // 0 = 在上面，1 = 躲進草叢
    val petPop = remember { Animatable(1f) }
    var wrongs by remember { mutableIntStateOf(0) }
    var msg by remember { mutableStateOf("") }
    var peek by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val stand = a.stand
    val jump = a.poseIndex("jump") ?: a.poseIndex("wave") ?: stand
    var pose by remember { mutableIntStateOf(stand) }

    suspend fun rustle(k: Int) {
        game.sfx.play("scrub")
        for (s in 0 until 6) shake[k].animateTo(if (s % 2 == 0) 8f else -8f, tween(60))
        shake[k].animateTo(0f, tween(60))
    }

    LaunchedEffect(round) {
        if (round > 3) { phase = HidePhase.DONE; return@LaunchedEffect }
        phase = HidePhase.INTRO
        peek = false
        petPop.snapTo(1f)
        petP.snapTo(0f)
        pose = stand
        msg = "我要躲起來囉！"
        game.sfx.play(a.voice)
        delay(1500)
        msg = "閉上眼睛～ 1、2、3！"
        phase = HidePhase.HIDING
        hideIn = Random.nextInt(n)
        pose = jump
        game.sfx.play("boing")
        petP.animateTo(1f, tween(800))
        rustle(hideIn)
        if (round >= 2) {
            phase = HidePhase.SHUFFLE
            msg = "草叢在換位置…看仔細！"
            repeat(round - 1) {
                val p = (0 until n).shuffled().take(2)
                val s0 = slotOf[p[0]]; val s1 = slotOf[p[1]]
                slotOf[p[0]] = s1; slotOf[p[1]] = s0
                game.sfx.play("whoosh", volume = 0.6f)
                val j1 = scope.launch { bushX[p[0]].animateTo(s1.toFloat(), tween(700)) }
                val j2 = scope.launch { bushX[p[1]].animateTo(s0.toFloat(), tween(700)) }
                j1.join(); j2.join()
                delay(200)
            }
        }
        phase = HidePhase.GUESS
        msg = "${a.name}躲在哪裡？點草叢找找看！"
        delay(7000)
        if (phase == HidePhase.GUESS) {
            peek = true
            msg = "偷偷看一下…👀"
            rustle(hideIn)
        }
    }

    fun guess(k: Int) {
        if (phase != HidePhase.GUESS) return
        if (k == hideIn) {
            phase = HidePhase.FOUND
            peek = false
            scope.launch {
                pose = jump
                msg = "找到我了！🎉"
                game.sfx.play("cheer")
                game.sfx.play(a.voice)
                game.unlock(a, jump)
                petPop.snapTo(0f)
                petPop.animateTo(1f, tween(300))
                game.particles.add(Burst(0.5f, 0.55f, listOf("💖", "⭐", "✨"), count = 12))
                delay(1800)
                round++
            }
        } else {
            wrongs++
            msg = "不在這裡～再找找"
            game.sfx.play("nope")
            scope.launch { rustle(k) }
        }
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFB2EBF2), Color(0xFFC5E1A5), Color(0xFF9CCC65))))) {
        game.repo.bg("garden")?.let { Image(it, null, Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop) }
        Column(Modifier.fillMaxSize()) {
            GameHud("🌳 躲貓貓", "第 ${round.coerceAtMost(3)}/3 回", "❌ $wrongs", onExit)
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .shadow(3.dp, RoundedCornerShape(20.dp))
                    .background(Color.White, RoundedCornerShape(20.dp))
                    .padding(10.dp),
                contentAlignment = Alignment.Center,
            ) { Text(msg, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink, textAlign = TextAlign.Center) }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().navigationBarsPadding()) {
                val w = constraints.maxWidth.toFloat()
                val h = constraints.maxHeight.toFloat()
                val dens = LocalDensity.current.density
                val bushPx = min(w / 3.2f, 150f * dens)
                val petPx = min(w * 0.42f, 200f * dens)
                fun slotCenterX(s: Float) = w * (0.2f + 0.3f * s)
                val bushY = h * 0.62f
                // 寵物：從上面跳進草叢
                val k = hideIn
                val bx = slotCenterX(bushX[k].value)
                val startX = w / 2f
                val startY = h * 0.18f
                val p = petP.value
                val showPet = phase == HidePhase.INTRO || phase == HidePhase.HIDING && p < 0.92f || phase == HidePhase.FOUND
                if (showPet) {
                    val px: Float
                    val py: Float
                    val sc: Float
                    if (phase == HidePhase.FOUND) {
                        px = bx; py = bushY - bushPx * 0.9f - petPop.value * petPx * 0.3f; sc = petPop.value
                    } else {
                        px = startX + (bx - startX) * p
                        py = startY + (bushY - startY) * p - sin(p * PI.toFloat()) * h * 0.15f
                        sc = 1f - p * 0.6f
                    }
                    Image(
                        game.repo.pose(a, pose), a.name,
                        Modifier
                            .offset { IntOffset((px - petPx / 2f).roundToInt(), (py - petPx / 2f).roundToInt()) }
                            .size((petPx / dens).dp)
                            .graphicsLayer { scaleX = sc; scaleY = sc },
                    )
                }
                if (peek && phase == HidePhase.GUESS) {
                    Text(
                        "👀", fontSize = 34.sp,
                        modifier = Modifier.offset { IntOffset((bx - 20f * dens).roundToInt(), (bushY - bushPx * 0.75f).roundToInt()) },
                    )
                }
                for (b in 0 until n) {
                    val cx = slotCenterX(bushX[b].value)
                    Box(
                        Modifier
                            .offset { IntOffset((cx - bushPx / 2f).roundToInt(), (bushY - bushPx / 2f).roundToInt()) }
                            .size((bushPx / dens).dp)
                            .graphicsLayer { rotationZ = shake[b].value; transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f) }
                            .clickable(remember { MutableInteractionSource() }, null) { guess(b) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Glyph("🌳", (bushPx / dens).dp)
                    }
                }
            }
        }
        if (phase == HidePhase.DONE) {
            GameOver(game, "三次都找到了！", if (wrongs <= 2) 4 else if (wrongs <= 5) 3 else 2, onAgain, onExit)
        }
    }
}

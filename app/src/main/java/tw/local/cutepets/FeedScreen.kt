package tw.local.cutepets

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

private data class FeedEvent(val correct: Boolean, val seq: Int)

@Composable
fun FeedScreen(game: Game, go: (Screen) -> Unit) {
    val animals = game.repo.animals
    val foods = remember { mutableStateListOf<String>().apply { addAll(animals.map { it.food }.distinct().shuffled()) } }
    val targets = remember { mutableMapOf<String, Rect>() }
    val events = remember { mutableStateMapOf<String, FeedEvent>() }
    val wrong = remember { mutableMapOf<String, Int>() }
    var rootSize by remember { mutableStateOf(IntSize(1, 1)) }
    var seq by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var hintId by remember { mutableStateOf<String?>(null) }
    var eaten by remember { mutableStateOf<String?>(null) }
    var eatSeq by remember { mutableIntStateOf(0) }
    var shout by remember { mutableStateOf<String?>(null) }
    var shoutSeq by remember { mutableIntStateOf(0) }

    LaunchedEffect(eatSeq) {
        if (eatSeq > 0) {
            delay(700)
            eaten = null
            foods.shuffle()
        }
    }
    LaunchedEffect(shoutSeq) {
        if (shoutSeq > 0) {
            delay(2000)
            shout = null
        }
    }

    fun drop(food: String, p: Offset): Boolean {
        val hit = animals.firstOrNull { targets[it.id]?.contains(p) == true } ?: return false
        seq++
        val r = targets[hit.id]!!
        val fx = r.center.x / rootSize.width
        val fy = r.center.y / rootSize.height
        return if (hit.food == food) {
            events[hit.id] = FeedEvent(true, seq)
            game.progress.addStar()
            combo++
            wrong[food] = 0
            hintId = null
            game.sfx.play("yum")
            game.sfx.play(hit.voice, rate = 1.1f)
            game.particles.stars(fx, fy)
            if (combo % 3 == 0) {
                game.sfx.play("combo")
                shout = "連續 $combo 次！超厲害！🔥"
                shoutSeq++
                game.particles.confetti()
            } else if (game.progress.stars % 10 == 0) {
                game.sfx.play("fanfare")
                shout = "得到 ${game.progress.stars} 顆星星了！🏆"
                shoutSeq++
                game.particles.confetti()
            }
            eaten = food
            eatSeq++
            true
        } else {
            events[hit.id] = FeedEvent(false, seq)
            combo = 0
            game.sfx.play("nope")
            val n = (wrong[food] ?: 0) + 1
            wrong[food] = n
            if (n >= 2) hintId = animals.firstOrNull { it.food == food }?.id
            false
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .onGloballyPositioned { rootSize = it.size }
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            RoundButton("🏠", null, Color.White, size = 64.dp) { game.sfx.play("pop"); go(Screen.Home) }
            Spacer(Modifier.weight(1f))
            Text("🍽️ 餵食時間", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFE65100))
            Spacer(Modifier.weight(1f))
            Chip("⭐ ${game.progress.stars}")
        }
        Box(Modifier.height(60.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
            val s = shout
            if (s != null) {
                Text(s, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFE91E63), textAlign = TextAlign.Center)
            } else {
                Text(
                    if (combo > 0) "答對 $combo 次了！繼續加油 💪" else "把食物拖給喜歡吃的好朋友！",
                    fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink, textAlign = TextAlign.Center,
                )
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            animals.chunked(2).forEach { row ->
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { a ->
                        AnimalSlot(
                            game, a, events[a.id], hint = hintId == a.id,
                            modifier = Modifier.weight(1f).fillMaxSize(),
                        ) { targets[a.id] = it }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .shadow(6.dp, RoundedCornerShape(32.dp))
                .background(Color(0xFFFFF3E0), RoundedCornerShape(32.dp))
                .padding(vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            for (f in foods) {
                key(f) {
                    FoodItem(
                        food = f,
                        hidden = eaten == f,
                        onPick = { game.sfx.play("pop", rate = 1.2f) },
                        onTap = {
                            game.sfx.play("pop")
                            shout = "按住${Foods.name(f)}，拖到好朋友身上！"
                            shoutSeq++
                        },
                        onDrop = { p -> drop(f, p) },
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimalSlot(
    game: Game,
    a: Animal,
    event: FeedEvent?,
    hint: Boolean,
    modifier: Modifier,
    onBounds: (Rect) -> Unit,
) {
    val stand = a.poseIndex("stand") ?: 0
    val happyPool = remember(a) {
        listOf("jump", "heart", "carrot", "lantern", "wave").mapNotNull { a.poseIndex(it) }.ifEmpty { listOf(stand) }
    }
    var pose by remember { mutableIntStateOf(stand) }
    var say by remember { mutableStateOf<String?>(null) }
    val jump = remember { Animatable(0f) }
    val shake = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(event?.seq) {
        val e = event ?: return@LaunchedEffect
        if (e.correct) {
            val p = happyPool.random()
            pose = p
            game.unlock(a, p)
            say = listOf("好吃！😋", "好好吃！💖", "謝謝你！🥰", "還要還要！").random()
            scope.launch {
                jump.animateTo(1f, tween(180))
                jump.animateTo(0f, spring(dampingRatio = 0.4f, stiffness = 320f))
            }
            delay(1600)
            pose = stand
            say = null
        } else {
            say = listOf("不要～🙅", "這不是我愛吃的～", "嗯嗯～不要").random()
            for (k in 0 until 6) shake.animateTo(if (k % 2 == 0) 12f else -12f, tween(70))
            shake.animateTo(0f, tween(80))
            delay(900)
            say = null
        }
    }
    LaunchedEffect(hint) {
        while (hint) {
            jump.animateTo(0.35f, tween(160))
            jump.animateTo(0f, spring(dampingRatio = 0.5f))
            delay(700)
        }
    }
    val glow by animateFloatAsState(if (hint) 1f else 0f, label = "glow")

    Box(
        modifier
            .onGloballyPositioned { onBounds(it.boundsInRoot()) }
            .shadow(6.dp, RoundedCornerShape(28.dp))
            .background(
                Brush.verticalGradient(listOf(Color.White, a.color.copy(alpha = 0.5f + glow * 0.3f))),
                RoundedCornerShape(28.dp),
            )
            .border((3 + glow * 4).dp, if (hint) Sun else Color.White, RoundedCornerShape(28.dp)),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Image(
            game.repo.pose(a, pose), a.name,
            Modifier
                .fillMaxSize()
                .padding(start = 8.dp, end = 8.dp, top = 22.dp, bottom = 30.dp)
                .graphicsLayer {
                    translationY = -jump.value * 90f
                    rotationZ = shake.value
                },
        )
        Text(a.name, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Ink, modifier = Modifier.padding(bottom = 4.dp))
        val s = say
        if (s != null) {
            Box(Modifier.align(Alignment.TopCenter).padding(top = 4.dp)) {
                Box(
                    Modifier
                        .shadow(3.dp, RoundedCornerShape(16.dp))
                        .background(Color.White, RoundedCornerShape(16.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(s, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
                }
            }
        }
    }
}

@Composable
private fun FoodItem(
    food: String,
    hidden: Boolean,
    onPick: () -> Unit,
    onTap: () -> Unit,
    onDrop: (Offset) -> Boolean,
) {
    var origin by remember { mutableStateOf(Offset.Zero) }
    var drag by remember { mutableStateOf(Offset.Zero) }
    var dragging by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val appear by animateFloatAsState(if (hidden) 0f else 1f, tween(250), label = "appear")
    val wob = remember { Random.nextFloat() }
    val isHidden by rememberUpdatedState(hidden)
    val dropNow by rememberUpdatedState(onDrop)
    val pickNow by rememberUpdatedState(onPick)

    fun back() {
        val start = drag
        scope.launch {
            val anim = Animatable(start, Offset.VectorConverter)
            anim.animateTo(Offset.Zero, spring(dampingRatio = 0.55f, stiffness = 260f)) { drag = value }
        }
    }

    Box(
        Modifier
            .zIndex(if (dragging) 10f else 0f)
            .onGloballyPositioned { origin = it.boundsInRoot().center }
            .offset { IntOffset(drag.x.roundToInt(), drag.y.roundToInt()) }
            .graphicsLayer {
                val s = (if (dragging) 1.25f else 1f) * appear
                scaleX = s
                scaleY = s
                rotationZ = if (dragging) 0f else (wob - 0.5f) * 10f
            }
            .size(88.dp)
            .shadow(if (dragging) 10.dp else 4.dp, CircleShape)
            .background(Color.White, CircleShape)
            .border(3.dp, Color(0xFFFFCC80), CircleShape)
            .pointerInput(food) {
                detectDragGestures(
                    onDragStart = {
                        if (!isHidden) {
                            dragging = true
                            pickNow()
                        }
                    },
                    onDragEnd = {
                        dragging = false
                        if (dropNow(origin + drag)) drag = Offset.Zero else back()
                    },
                    onDragCancel = {
                        dragging = false
                        back()
                    },
                    onDrag = { change, amount ->
                        change.consume()
                        if (dragging) drag += amount
                    },
                )
            }
            .clickable(remember { MutableInteractionSource() }, null) { onTap() },
        contentAlignment = Alignment.Center,
    ) {
        Text(Foods.emoji(food), fontSize = 50.sp)
    }
}

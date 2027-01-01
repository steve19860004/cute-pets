package tw.local.cutepets

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

@Composable
fun PetScreen(game: Game, a: Animal, room: Room, resumed: Boolean, go: (Screen) -> Unit) {
    val pet = remember(a) { game.petFor(a) }
    val needs = remember(a) { game.progress.needs(a) }
    val living = remember(a) { LivingEvents(game) }

    LaunchedEffect(a, game.progress.equipSeq) { game.dressUp(pet) }
    // 數值隨時間下降＋提醒
    LaunchedEffect(a) {
        needs.decay(System.currentTimeMillis(), false)
        pet.syncDirt(needs.clean)
        var nag = 0
        while (true) {
            delay(5000)
            needs.decay(System.currentTimeMillis(), pet.sleeping)
            game.progress.saveNeeds(needs)
            if (pet.foam.isEmpty()) pet.syncDirt(needs.clean)
            nag++
            if (nag >= 5 && !pet.sleeping) {
                nag = 0
                val low = listOf(needs.hunger to 0, needs.energy to 1, needs.clean to 2, needs.happy to 3).minBy { it.first }
                if (low.first < 40f) {
                    when (low.second) {
                        0 -> { pet.say("肚子好餓～"); pet.emote("🍗", 2.5f); game.sfx.play("growl") }
                        1 -> { pet.say("好想睡覺～"); pet.emote("🥱", 2.5f); game.sfx.play("yawn") }
                        2 -> { pet.say("身體髒髒的…"); pet.emote("🫧", 2.5f) }
                        else -> { pet.say("陪我玩嘛～"); pet.emote("🥺", 2.5f) }
                    }
                }
            }
        }
    }
    DisposableEffect(a) { onDispose { game.progress.saveNeeds(needs) } }
    val studio = remember(a) { androidx.compose.runtime.mutableStateOf(
        room == Room.LIVING && a.id in listOf("kitten","rabbit","mouse","penguin")
    ) }
    if (studio.value) {
        androidx.activity.compose.BackHandler { go(Screen.Home) }
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal=6.dp), horizontalArrangement=Arrangement.SpaceEvenly,
                verticalAlignment=Alignment.CenterVertically) {
                RoundButton("🏠", null, Color.White, size=48.dp) { go(Screen.Home) }
                androidx.compose.material3.TextButton(onClick={ studio.value=false }) { Text("經典版") }
                Chip("⭐ ${game.progress.stars}", size=16.sp)
                RoundButton("📖", null, Color.White, size=48.dp) { go(Screen.Album) }
                RoundButton("🎮", null, Color.White, size=48.dp) { go(Screen.Games(a)) }
            }
            NeedsBar(needs)
            Box(Modifier.weight(1f).fillMaxWidth()) { Studio(a,game,resumed) }
        }
        return
    }
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoundButton("🏠", null, Color.White, size = 56.dp) { game.sfx.play("pop"); go(Screen.Home) }
            Spacer(Modifier.width(10.dp))
            Chip(a.name, bg = a.color.copy(alpha = 0.9f), size = 22.sp)
            Spacer(Modifier.weight(1f))
            RoundButton("📖", null, Color(0xFFB2EBF2), size = 56.dp) { game.sfx.play("pop"); go(Screen.Album) }
            Spacer(Modifier.width(8.dp))
            Chip("⭐ ${game.progress.stars}", size = 22.sp)
        }
        NeedsBar(needs)
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when (room) {
                Room.LIVING -> LivingRoom(game, pet, living)
                Room.KITCHEN -> Kitchen(game, pet, needs, living)
                Room.BATH -> Bath(game, pet, needs)
                Room.BED -> Bedroom(game, pet, needs, resumed, living)
                Room.CLOSET -> Closet(game, pet, living)
            }
            if (room == Room.LIVING && a.id in listOf("kitten","rabbit","mouse","penguin")) {
                androidx.compose.material3.Button(
                    onClick = { studio.value = true },
                    modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)
                ) { Text("3D 樂園") }
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.85f))
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            for (r in Room.entries) {
                val alert = when (r) {
                    Room.KITCHEN -> needs.hunger < 40f
                    Room.BATH -> needs.clean < 40f
                    Room.BED -> needs.energy < 40f
                    else -> false
                }
                TabButton(r.emoji, r.label, selected = r == room, alert = alert) {
                    if (r != room) { game.sfx.play("pop"); go(Screen.Pet(a, r)) }
                }
            }
            TabButton("🎮", "遊戲", selected = false, alert = needs.happy < 40f) {
                game.sfx.play("pop"); go(Screen.Games(a))
            }
        }
    }
}

@Composable
private fun TabButton(emoji: String, label: String, selected: Boolean, alert: Boolean, onClick: () -> Unit) {
    val inf = rememberInfiniteTransition(label = "alert")
    val pulse by inf.animateFloat(1f, 1.15f, infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "p")
    Column(
        Modifier
            .clickable(remember { MutableInteractionSource() }, null, onClick = onClick)
            .graphicsLayer { val s = if (alert) pulse else 1f; scaleX = s; scaleY = s },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(52.dp)
                .background(if (selected) Color(0xFFFFE082) else Color(0xFFF5F5F5), CircleShape)
                .border(if (selected) 3.dp else 0.dp, Color(0xFFFFB300), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Glyph(emoji, 34.dp)
            if (alert) {
                Box(
                    Modifier.align(Alignment.TopEnd).size(16.dp).background(Color(0xFFFF5252), CircleShape),
                    contentAlignment = Alignment.Center,
                ) { Text("!", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold) }
            }
        }
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink)
    }
}

@Composable
private fun NeedsBar(n: Needs) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Meter("🍗", n.hunger, Color(0xFFFF9800), Modifier.weight(1f))
        Meter("😊", n.happy, Color(0xFFE91E63), Modifier.weight(1f))
        Meter("⚡", n.energy, Color(0xFF7C4DFF), Modifier.weight(1f))
        Meter("🛁", n.clean, Color(0xFF03A9F4), Modifier.weight(1f))
    }
}

@Composable
private fun Meter(emoji: String, v: Float, color: Color, modifier: Modifier) {
    val shown by animateFloatAsState(v / 100f, tween(400), label = "m")
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Glyph(emoji, 24.dp)
        Box(
            Modifier
                .padding(start = 2.dp)
                .weight(1f)
                .height(14.dp)
                .background(Color.White, RoundedCornerShape(50))
                .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(50)),
        ) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(shown.coerceIn(0.03f, 1f))
                    .background(if (v < 35f) Color(0xFFFF5252) else color, RoundedCornerShape(50)),
            )
        }
    }
}

// ───────── 客廳：摸摸、搔癢、抓起來丟 ─────────

@Composable
private fun LivingRoom(game: Game, pet: PetState, living: LivingEvents) {
    LaunchedEffect(pet) {
        pet.events = living
        pet.sleeping = false
        pet.wander = true
    }
    var hint by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) { delay(5000); hint = false }
    Box(Modifier.fillMaxSize()) {
        val bg = game.repo.bg("living")
        if (bg != null) {
            Image(bg, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            if (game.repo.hasScene(pet.animal)) {
                Image(game.repo.scene(pet.animal), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            }
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x22FFFFFF), Color(0x88FFFFFF), Color(0xCCFFF8E1)))))
        }
        PetView(pet, 300.dp, Modifier.fillMaxSize().padding(horizontal = 8.dp))
        if (hint) {
            Bubble(
                "摸摸頭、搔肚子，按住可以抓起來丟喔！",
                Modifier.align(Alignment.TopCenter).padding(top = 10.dp),
            )
        }
    }
}

// ───────── 廚房：把食物拖到嘴巴 ─────────

@Composable
private fun Kitchen(game: Game, pet: PetState, needs: Needs, living: LivingEvents) {
    LaunchedEffect(pet) {
        pet.events = living
        pet.sleeping = false
        pet.wander = false
    }
    val scope = rememberCoroutineScope()
    var eating by remember { mutableStateOf(false) }
    val a = pet.animal
    val foods = remember(a) { (listOf(a.food) + Foods.all.filter { it != a.food }.shuffled().take(4)).shuffled() }

    fun eat(food: String): Boolean {
        if (eating) return false
        if (needs.hunger >= 95f) {
            pet.say("吃飽飽了～吃不下了")
            pet.shakeHead()
            game.sfx.play("nope")
            return false
        }
        eating = true
        val fav = food == a.food
        scope.launch {
            pet.firstRole("carrot", "sit", "stand")?.let { pet.setPose(it) }
            repeat(3) {
                game.sfx.play("chomp")
                pet.squash.kick(4f)
                pet.burst(listOf(Foods.emoji(food), "✨"), 3, sizeMul = 0.6f)
                delay(260)
            }
            if (fav) {
                game.sfx.play("yum")
                game.sfx.play(a.voice)
                pet.say("最愛吃${Foods.name(food)}了！💖")
                pet.emote("😍", 2f)
                pet.burst(listOf("💖", "💗", "⭐"), 8)
                pet.setPose(game.happyPose(pet))
                pet.hop(1f)
                needs.add(h = 30f, f = 8f)
                game.progress.addStars(1)
                game.sfx.play("coin")
            } else {
                game.sfx.play("yum", rate = 0.9f)
                pet.say(listOf("好吃～", "嗯嗯～還不錯", "謝謝！").random())
                pet.emote("😋")
                pet.setPose(pet.animal.stand)
                needs.add(h = 18f, f = 2f)
            }
            game.progress.saveNeeds(needs)
            eating = false
        }
        return true
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFFFF3E0), Color(0xFFFFE0B2))))) {
        val bg = game.repo.bg("kitchen")
        if (bg != null) {
            Image(bg, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            Text("🍳  🥄  🍴  🧁", fontSize = 28.sp, modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp).graphicsLayer { alpha = 0.6f })
            Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(130.dp).background(Color(0xFFBCAAA4)))
        }
        PetView(pet, 270.dp, Modifier.fillMaxSize().padding(bottom = 120.dp), grabbable = false)
        Text(
            "把食物拖到${a.name}身上",
            fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 48.dp),
        )
        Row(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            for (f in foods) {
                DragToken(Foods.emoji(f), size = 62.dp, onTap = {
                    game.sfx.play("pop")
                    pet.say("拖過來給我吃～")
                }) { root ->
                    if (pet.nearInRoot(root)) eat(f) else false
                }
            }
        }
    }
}

/** 可以拖曳的圓形道具（食物等）。onDrop 回傳 true 代表被收下 */
@Composable
fun DragToken(
    emoji: String,
    size: androidx.compose.ui.unit.Dp = 84.dp,
    onTap: () -> Unit = {},
    onDrop: (Offset) -> Boolean,
) {
    var origin by remember { mutableStateOf(Offset.Zero) }
    var drag by remember { mutableStateOf(Offset.Zero) }
    var dragging by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val dropNow by rememberUpdatedState(onDrop)
    fun back() {
        val start = drag
        scope.launch {
            val anim = androidx.compose.animation.core.Animatable(start, Offset.VectorConverter)
            anim.animateTo(Offset.Zero, androidx.compose.animation.core.spring(dampingRatio = 0.55f, stiffness = 260f)) { drag = value }
        }
    }
    Box(
        Modifier
            .zIndex(if (dragging) 10f else 0f)
            .onGloballyPositioned { origin = it.boundsInRoot().center }
            .offset { IntOffset(drag.x.roundToInt(), drag.y.roundToInt()) }
            .graphicsLayer { val s = if (dragging) 1.25f else 1f; scaleX = s; scaleY = s }
            .size(size)
            .shadow(if (dragging) 10.dp else 4.dp, CircleShape)
            .background(Color.White, CircleShape)
            .border(3.dp, Color(0xFFFFCC80), CircleShape)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { dragging = true },
                    onDragEnd = {
                        dragging = false
                        if (dropNow(origin + drag)) drag = Offset.Zero else back()
                    },
                    onDragCancel = { dragging = false; back() },
                    onDrag = { ch, amount -> ch.consume(); drag += amount },
                )
            }
            .clickable(remember { MutableInteractionSource() }, null) { onTap() },
        contentAlignment = Alignment.Center,
    ) {
        Glyph(emoji, size * 0.7f)
    }
}

// ───────── 浴室：搓泡泡、沖水 ─────────

private class BathEvents(private val game: Game, private val needs: Needs) : PetEvents() {
    override fun onRub(pet: PetState, zone: Zone, nx: Float, ny: Float, dist: Float) {
        val e = pet.eye()
        val rx = nx - e.eyeX
        val ry = ny - e.eyeY
        if (pet.foam.size < 45) pet.foam += floatArrayOf(rx + (Random.nextFloat() - 0.5f) * 0.04f, ry, 0.025f + Random.nextFloat() * 0.03f)
        val before = pet.dirt.size
        pet.dirt.removeAll { d -> (d[0] - rx) * (d[0] - rx) + (d[1] - ry) * (d[1] - ry) < 0.012f }
        if (pet.dirt.size < before) {
            game.sfx.play("sparkle", volume = 0.5f)
            pet.burst(listOf("✨"), 3, nx, ny, 0.7f)
        }
        needs.clean = maxOf(needs.clean, 100f - pet.dirt.size * 17f - 10f).coerceAtMost(100f)
        game.sfx.play("scrub", minGapMs = 220)
        if (Random.nextInt(4) == 0) {
            game.sfx.play("giggle", volume = 0.5f, minGapMs = 1500)
            pet.emote("🫧", 1f)
        }
    }

    override fun onTap(pet: PetState, zone: Zone, nx: Float, ny: Float) {
        game.sfx.play("bubble")
        pet.say("搓一搓～把我洗乾淨！", 1.5f)
    }
}

@Composable
private fun Bath(game: Game, pet: PetState, needs: Needs) {
    val bath = remember(pet) { BathEvents(game, needs) }
    LaunchedEffect(pet) {
        pet.events = bath
        pet.sleeping = false
        pet.wander = false
    }
    val scope = rememberCoroutineScope()
    var showering by remember { mutableStateOf(false) }
    var showerSeq by remember { mutableIntStateOf(0) }

    fun shower() {
        if (showering) return
        showering = true
        showerSeq++
        val wasDirty = needs.clean < 70f || pet.dirt.isNotEmpty()
        val hadFoam = pet.foam.isNotEmpty()
        game.sfx.play("splash")
        scope.launch {
            pet.say("嘩啦啦～", 1.2f)
            pet.emote("😆", 1.5f)
            repeat(16) {
                if (pet.foam.isNotEmpty()) pet.foam.removeAt(0)
                if (pet.foam.isNotEmpty()) pet.foam.removeAt(0)
                if (it == 10) pet.dirt.clear()
                delay(100)
            }
            pet.foam.clear()
            pet.dirt.clear()
            showering = false
            if (hadFoam || wasDirty) {
                // 甩乾
                repeat(4) { k -> pet.lean.kick(if (k % 2 == 0) 9f else -9f); delay(120) }
                needs.clean = 100f
                needs.add(f = 5f)
                game.progress.saveNeeds(needs)
                pet.burst(listOf("✨", "🫧", "⭐"), 10)
                pet.say("香噴噴！✨")
                pet.setPose(game.happyPose(pet))
                game.sfx.play("cheer")
                if (wasDirty) { game.progress.addStars(1); game.sfx.play("coin") }
            } else {
                pet.say("先用手指搓出泡泡喔！")
            }
        }
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFE1F5FE), Color(0xFFB3E5FC))))) {
        val bg = game.repo.bg("bath")
        if (bg != null) Image(bg, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        // 磁磚
        if (bg == null) Canvas(Modifier.fillMaxSize()) {
            val step = 48.dp.toPx()
            var yy = 0f
            while (yy < size.height) {
                drawLine(Color.White.copy(alpha = 0.5f), Offset(0f, yy), Offset(size.width, yy), 2f)
                yy += step
            }
            var xx = 0f
            while (xx < size.width) {
                drawLine(Color.White.copy(alpha = 0.5f), Offset(xx, 0f), Offset(xx, size.height), 2f)
                xx += step
            }
        }
        if (bg == null) Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(0.9f)
                .height(80.dp)
                .background(Color.White, RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp, bottomStart = 20.dp, bottomEnd = 20.dp)),
        )
        PetView(pet, 280.dp, Modifier.fillMaxSize().padding(bottom = 40.dp, end = 90.dp), grabbable = false)
        if (showering) ShowerRain(showerSeq)
        Column(
            Modifier.align(Alignment.CenterEnd).padding(end = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            RoundButton("🧼", "搓泡泡", Color(0xFFF8BBD0), size = 72.dp) {
                game.sfx.play("bubble")
                pet.say("用手指在我身上搓一搓！", 2f)
            }
            RoundButton("🚿", "沖水", Color(0xFF81D4FA), size = 72.dp) { shower() }
        }
        Text(
            if (pet.dirt.isEmpty() && pet.foam.isEmpty()) "${pet.animal.name}很乾淨！也可以洗泡泡澡玩" else "搓掉髒髒的地方，再按 🚿 沖水",
            fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp),
        )
    }
}

@Composable
private fun ShowerRain(seq: Int) {
    val drops = remember(seq) { List(40) { floatArrayOf(Random.nextFloat(), Random.nextFloat(), 0.7f + Random.nextFloat() * 0.6f) } }
    val inf = rememberInfiniteTransition(label = "rain")
    val t by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(700)), label = "t")
    Canvas(Modifier.fillMaxSize()) {
        for (d in drops) {
            val yy = ((d[1] + t * d[2]) % 1f) * size.height
            val xx = d[0] * size.width * 0.8f
            drawLine(Color(0xFF29B6F6), Offset(xx, yy), Offset(xx - 3f, yy + 26f), 6f)
        }
    }
}

// ───────── 臥室：關燈睡覺、補精神 ─────────

@Composable
private fun Bedroom(game: Game, pet: PetState, needs: Needs, resumed: Boolean, living: LivingEvents) {
    var asleep by remember { mutableStateOf(pet.sleeping) }
    LaunchedEffect(pet) {
        pet.events = living
        pet.wander = false
    }
    LaunchedEffect(asleep, resumed) {
        if (asleep && resumed) game.sfx.startLullaby() else game.sfx.stopLullaby()
    }
    LaunchedEffect(asleep) {
        var told = false
        while (asleep) {
            delay(1000)
            needs.add(e = 3f)
            if (needs.energy >= 100f && !told) {
                told = true
                pet.say("睡飽飽了～", 2f)
            }
            if (Random.nextInt(8) == 0) game.sfx.play("snore", volume = 0.4f)
        }
    }
    DisposableEffect(pet) {
        onDispose {
            game.sfx.stopLullaby()
            if (pet.sleeping) {
                pet.sleeping = false
                pet.setPose(pet.animal.stand)
            }
            game.progress.saveNeeds(needs)
        }
    }
    val dark by animateFloatAsState(if (asleep) 0.75f else 0f, tween(1200), label = "dark")

    fun toggle() {
        if (!asleep) {
            asleep = true
            pet.sleeping = true
            pet.firstRole("sleep")?.let { pet.setPose(it) }
            game.sfx.play("yawn")
            pet.say("晚安～", 1.5f)
        } else {
            asleep = false
            pet.sleeping = false
            game.sfx.play(pet.animal.voice)
            game.sfx.play("sparkle", volume = 0.6f)
            pet.setPose(game.happyPose(pet))
            pet.burst(listOf("☀️", "✨", "⭐"), 8)
            pet.say("早安！☀️")
            pet.hop(1f)
            game.progress.saveNeeds(needs)
        }
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFFFF8E1), Color(0xFFD7CCC8))))) {
        val bg = game.repo.bg("bedroom")
        if (bg != null) Image(bg, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        if (bg == null) Text("🖼️      🕰️      🪟", fontSize = 30.sp, modifier = Modifier.align(Alignment.TopCenter).padding(top = 12.dp))
        // 床
        if (bg == null) Box(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 30.dp)
                .fillMaxWidth(0.85f)
                .height(90.dp)
                .background(Color(0xFFF48FB1), RoundedCornerShape(30.dp)),
        )
        if (bg == null) Box(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 90.dp)
                .fillMaxWidth(0.75f)
                .height(30.dp)
                .background(Color.White, RoundedCornerShape(20.dp)),
        )
        if (dark > 0.01f) {
            Box(Modifier.fillMaxSize().background(Color(0xFF0D1B3E).copy(alpha = dark)))
            if (asleep) NightSky()
        }
        PetView(pet, 280.dp, Modifier.fillMaxSize().padding(bottom = 70.dp, end = 80.dp), grabbable = false)
        Column(
            Modifier.align(Alignment.CenterEnd).padding(end = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            RoundButton(
                if (asleep) "☀️" else "🌙",
                if (asleep) "起床" else "關燈睡覺",
                if (asleep) Sun else Color(0xFF9FA8DA),
                size = 80.dp,
            ) { toggle() }
        }
        if (!asleep) {
            Text(
                if (needs.energy < 40f) "${pet.animal.name}好睏，按 🌙 讓牠睡覺" else "按 🌙 關燈睡覺",
                fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 56.dp),
            )
        }
    }
}

@Composable
fun NightSky() {
    val stars = remember { List(16) { Triple(Random.nextFloat(), Random.nextFloat() * 0.5f, Random.nextFloat()) } }
    val inf = rememberInfiniteTransition(label = "twinkle")
    val t by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1600), RepeatMode.Reverse), label = "t")
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight
        Text("🌙", fontSize = 56.sp, modifier = Modifier.offset(x = w * 0.08f, y = h * 0.06f))
        for ((x, y, ph) in stars) {
            val al = 0.3f + 0.7f * (if (ph > 0.5f) t else 1f - t)
            Text(
                if (ph > 0.7f) "⭐" else "✨", fontSize = (12 + ph * 14).sp,
                modifier = Modifier.offset(x = w * x, y = h * y).graphicsLayer { alpha = al },
            )
        }
    }
}

// ───────── 衣櫥：換整套衣服（美術圖：assets/animals/<角色>/costumes/<衣服>/） ─────────

@Composable
private fun Closet(game: Game, pet: PetState, living: LivingEvents) {
    LaunchedEffect(pet) {
        pet.events = living
        pet.sleeping = false
        pet.wander = false
    }
    val p = game.progress
    val a = pet.animal
    val list = remember(a) { listOf<Costume?>(null) + game.repo.costumes(a) }
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFF3E5F5), Color(0xFFE1BEE7))))) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            val bg = game.repo.bg("closet")
            if (bg != null) Image(bg, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            PetView(pet, 270.dp, Modifier.fillMaxSize(), grabbable = false)
        }
        if (list.size <= 1) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .shadow(4.dp, RoundedCornerShape(24.dp))
                    .background(Color.White, RoundedCornerShape(24.dp))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("🧵", fontSize = 44.sp)
                Text("${a.name}的新衣服正在縫製中…", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("先去玩小遊戲存星星吧！", fontSize = 18.sp, color = Ink.copy(alpha = 0.7f))
            }
            return@Column
        }
        Text(
            "點衣服幫${a.name}換上！",
            fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(4.dp),
        )
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            for (c in list) {
                val owned = c == null || p.ownsCostume(a, c)
                val wearing = p.equipSeq >= 0 && (p.equipped(a, "costume") ?: "") == (c?.id ?: "")
                Column(
                    Modifier
                        .width(112.dp)
                        .shadow(4.dp, RoundedCornerShape(22.dp))
                        .background(if (wearing) Color(0xFFFFF59D) else Color.White, RoundedCornerShape(22.dp))
                        .border(3.dp, if (wearing) Color(0xFFFFB300) else Color.White, RoundedCornerShape(22.dp))
                        .clickable(remember { MutableInteractionSource() }, null) {
                            when {
                                wearing -> game.sfx.play("pop")
                                c == null || owned || p.buyCostume(a, c) -> {
                                    if (c != null && !owned) {
                                        game.sfx.play("coin")
                                        game.particles.add(Burst(0.5f, 0.55f, listOf("⭐", "✨"), count = 12))
                                    }
                                    p.equip(a, "costume", c?.id)
                                    game.dressUp(pet)
                                    game.sfx.play("equip")
                                    pet.squash.kick(-6f)
                                    pet.burst(listOf("✨", "💖", "⭐"), 10)
                                    pet.setPose(game.happyPose(pet))
                                    pet.say(if (c == null) "還是原本的我～" else listOf("好看嗎？", "我好漂亮！", "謝謝你～").random())
                                }
                                else -> {
                                    game.sfx.play("nope")
                                    pet.say("還差 ${c.cost - p.stars} 顆⭐，去玩遊戲賺星星！", 2.5f)
                                }
                            }
                        }
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Image(
                        game.repo.costumeThumb(a, c?.id), c?.name ?: "原本",
                        Modifier.size(90.dp).graphicsLayer { alpha = if (owned) 1f else 0.5f },
                    )
                    Text(c?.name ?: "原本的樣子", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Text(
                        when {
                            wearing -> "✅ 穿著"
                            owned -> "點一下穿"
                            else -> "⭐ ${c!!.cost}"
                        },
                        fontSize = 14.sp, color = Ink.copy(alpha = 0.8f),
                    )
                }
            }
        }
    }
}


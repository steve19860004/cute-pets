package tw.local.cutepets

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

enum class Room(val emoji: String, val label: String) {
    LIVING("🛋️", "客廳"), KITCHEN("🍽️", "廚房"), BATH("🛁", "浴室"), BED("🛏️", "臥室"), CLOSET("👗", "衣櫥"),
}

enum class GameKind(val emoji: String, val title: String, val desc: String) {
    CATCH("🧺", "接食物", "左右移動接住掉下來的食物"),
    BUBBLE("🫧", "戳泡泡", "泡泡飄上來，快點戳破它"),
    MEMORY("🃏", "翻牌配對", "翻出兩張一樣的姿勢"),
    HIDE("🌳", "躲貓貓", "牠躲在哪個草叢裡？"),
    FEED("🍽️", "誰愛吃什麼", "把食物拖給喜歡吃的朋友"),
}

sealed interface Screen {
    data object Home : Screen
    data class Pet(val animal: Animal, val room: Room = Room.LIVING) : Screen
    data class Games(val animal: Animal) : Screen
    data class Play(val animal: Animal, val kind: GameKind) : Screen
    data object Album : Screen
    data object Parent : Screen
}

sealed interface Celebration {
    data class One(val animal: Animal) : Celebration
    data object All : Celebration
}

/** 遊戲共用狀態：素材、進度、音效、特效、解鎖通知、每隻寵物的動作引擎 */
class Game(val repo: Repo, val progress: Progress, val sfx: Sfx) {
    val particles = Particles()
    var banner by mutableStateOf<Pair<Animal, Int>?>(null)
    var bannerSeq by mutableIntStateOf(0)
    var celebrate by mutableStateOf<Celebration?>(null)
    private val pets = HashMap<String, PetState>()
    var typeface: android.graphics.Typeface? = null

    val total: Int get() = repo.animals.sumOf { it.poseCount }
    val collected: Int get() = repo.animals.sumOf { progress.countFor(it) }

    fun unlock(a: Animal, i: Int) {
        if (!progress.unlock(a, i)) return
        sfx.play("unlock")
        banner = a to i
        bannerSeq++
        if (collected >= total) {
            celebrate = Celebration.All
        } else if (progress.countFor(a) >= a.poseCount) {
            celebrate = Celebration.One(a)
        }
    }

    /** 建一隻新的寵物引擎（每個畫面各自一隻，位置互不干擾） */
    fun newPet(a: Animal, unlockPoses: Boolean = true): PetState = PetState(a, repo).apply {
        onSound = { name, vol -> sfx.play(name, volume = vol, minGapMs = 120) }
        if (unlockPoses) onPoseShown = { i -> unlock(a, i) }
        dressUp(this)
    }

    /** 主要那隻（客廳、廚房…共用） */
    fun petFor(a: Animal): PetState = pets.getOrPut(a.id) { newPet(a) }

    fun dressUp(p: PetState) {
        val c = progress.equipped(p.animal, "costume")
        p.costume = if (c != null && repo.costumes(p.animal).any { it.id == c }) c else null
        p.typeface = typeface
    }

    fun happyPose(p: PetState): Int =
        listOf("jump", "heart", "wave", "carrot", "lantern").mapNotNull { p.animal.poseIndex(it) }.random()
}

/** 客廳的預設反應：摸頭、搔肚子、戳太多會生氣、丟出去會頭暈 */
class LivingEvents(private val game: Game) : PetEvents() {
    private val taps = ArrayDeque<Long>()
    private var rubbing = 0f
    private var angryUntil = 0L

    override fun onTap(pet: PetState, zone: Zone, nx: Float, ny: Float) {
        val a = pet.animal
        val now = System.currentTimeMillis()
        if (pet.sleeping) {
            pet.say("噓～睡覺中")
            return
        }
        taps.addLast(now)
        while (taps.isNotEmpty() && now - taps.first() > 2200) taps.removeFirst()
        if (taps.size >= 6 || now < angryUntil) {
            taps.clear()
            angryUntil = now + 1500
            game.sfx.play("grr")
            pet.emote("💢", 2f)
            pet.say(listOf("不要一直戳我啦！", "哼！生氣了！", "好痛痛～").random())
            pet.firstRole("sit", "stand")?.let { pet.setPose(it) }
            pet.lean.kick(8f)
            game.progress.needs(a).add(f = -3f)
            return
        }
        when (zone) {
            Zone.HEAD -> {
                game.sfx.play(a.voice, rate = 1f + Random.nextFloat() * 0.2f)
                pet.emote("😊")
                pet.setPose(game.happyPose(pet))
                pet.burst(listOf("💖", "💗", "💕"), 5)
            }
            Zone.BELLY -> {
                game.sfx.play("giggle")
                pet.emote("🤭")
                pet.say("嘻嘻～")
                pet.firstRole("jump", "wave")?.let { pet.setPose(it) }
                pet.squash.kick(4f)
            }
            Zone.FEET -> {
                game.sfx.play("boing")
                pet.say("腳腳好癢！")
                pet.hop(1.1f)
            }
        }
        game.progress.needs(a).add(f = 1f)
    }

    override fun onRub(pet: PetState, zone: Zone, nx: Float, ny: Float, dist: Float) {
        if (pet.sleeping) return
        val n = game.progress.needs(pet.animal)
        rubbing += dist
        when (zone) {
            Zone.HEAD -> {
                game.sfx.play("purr", volume = 0.8f, minGapMs = 900)
                if (rubbing > 0.6f) {
                    rubbing = 0f
                    pet.burst(listOf("💖", "💗", "✨"), 3)
                    pet.emote("😍")
                    pet.firstRole("heart", "carrot", "lantern", "sit")?.let { pet.setPose(it) }
                    n.add(f = 2f)
                }
            }
            else -> {
                game.sfx.play("giggle", minGapMs = 700)
                pet.squash.kick(2.5f)
                pet.wobble(0.8f)
                if (rubbing > 0.6f) {
                    rubbing = 0f
                    pet.emote("🤣")
                    pet.say(listOf("好癢喔～哈哈", "不要搔癢啦～", "咯咯咯～").random(), 1.4f)
                    pet.firstRole("jump", "wave")?.let { pet.setPose(it) }
                    n.add(f = 2f)
                }
            }
        }
    }

    override fun onRubEnd(pet: PetState) { rubbing = 0f }

    override fun onPick(pet: PetState) {
        if (pet.sleeping) return
        pet.say(listOf("哇～飛起來了！", "抱抱～", "放我下來啦～").random(), 1.5f)
        pet.emote("😲", 1.2f)
    }

    override fun onThrow(pet: PetState, speed: Float) {
        pet.say("咻～～～", 1f)
    }

    override fun onLand(pet: PetState, impact: Float) {
        if (impact > 3.4f) {
            pet.say("頭好暈～", 2f)
            game.progress.needs(pet.animal).add(f = -1f)
        } else {
            pet.say("再一次！", 1.2f)
            game.progress.needs(pet.animal).add(f = 2f)
        }
    }
}

@Composable
fun CutePetsApp(act: MainActivity) {
    val game = act.game
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    var backHint by remember { mutableIntStateOf(0) }
    val go: (Screen) -> Unit = { screen = it }

    // 防誤觸：返回鍵不會離開 App
    BackHandler(enabled = true) {
        when (screen) {
            Screen.Parent -> screen = Screen.Home
            else -> backHint++
        }
    }

    Box(Modifier.fillMaxSize().background(PastelBg)) {
        if (game.repo.animals.isEmpty()) {
            Text("找不到角色資料", fontSize = 28.sp, modifier = Modifier.align(Alignment.Center))
        } else {
            AnimatedContent(
                targetState = screen,
                transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(150)) },
                contentKey = { s ->
                    when (s) {
                        is Screen.Pet -> "pet-${s.animal.id}"
                        else -> s.toString()
                    }
                },
                label = "screen",
            ) { s ->
                when (s) {
                    Screen.Home -> HomeScreen(game, go)
                    is Screen.Pet -> PetScreen(game, s.animal, s.room, act.appResumed.value, go)
                    is Screen.Games -> Explore(game,s.animal,"games",act.appResumed.value,go)
                    is Screen.Play -> Explore(game,s.animal,"games",act.appResumed.value,go)
                    Screen.Album -> Explore(game,game.repo.animals.first(),"album",act.appResumed.value,go)
                    Screen.Parent -> ParentScreen(act, game, go)
                }
            }
        }
        ParticleLayer(game.particles)
        UnlockBanner(game, Modifier.align(Alignment.TopCenter))
        BackHintBubble(backHint, Modifier.align(Alignment.BottomCenter))
        game.celebrate?.let { c -> CelebrationOverlay(game, c) { game.celebrate = null } }
    }
}

@Composable
private fun UnlockBanner(game: Game, modifier: Modifier) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(game.bannerSeq) {
        if (game.banner != null && game.bannerSeq > 0) {
            visible = true
            delay(2200)
            visible = false
        }
    }
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
        modifier = modifier.padding(top = 24.dp),
    ) {
        val b = game.banner
        if (b != null) {
            val (a, i) = b
            Row(
                Modifier
                    .shadow(8.dp, RoundedCornerShape(28.dp))
                    .background(Color(0xFFFFFDE7), RoundedCornerShape(28.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(game.repo.optionalImage("studio/${a.id}.webp") ?: game.repo.thumb(a, i), null, Modifier.size(72.dp))
                Column(Modifier.padding(start = 10.dp)) {
                    Text("✨ 新貼紙！", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE91E63))
                    Text("${a.name}・${a.poseName(i)}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
                }
            }
        }
    }
}

@Composable
private fun BackHintBubble(seq: Int, modifier: Modifier) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(seq) {
        if (seq > 0) {
            visible = true
            delay(2500)
            visible = false
        }
    }
    AnimatedVisibility(visible, modifier = modifier.padding(bottom = 140.dp), enter = fadeIn(), exit = fadeOut()) {
        Box(
            Modifier
                .background(Color(0xCC000000), RoundedCornerShape(20.dp))
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            Text(
                "要離開請爸爸媽媽到首頁\n長按右上角 🔒 兩秒",
                color = Color.White, fontSize = 20.sp, textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun CelebrationOverlay(game: Game, c: Celebration, onClose: () -> Unit) {
    LaunchedEffect(c) {
        game.sfx.play("fanfare")
        repeat(if (c is Celebration.All) 4 else 2) {
            game.particles.confetti()
            delay(900)
        }
    }
    val inf = rememberInfiniteTransition(label = "dance")
    val t by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "t")
    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xAA000000))
            .clickable(remember { MutableInteractionSource() }, null) { onClose() },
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
            Text("🏆", fontSize = 72.sp, modifier = Modifier.graphicsLayer { scaleX = 1f + t * 0.15f; scaleY = 1f + t * 0.15f })
            val title = when (c) {
                is Celebration.One -> "${c.animal.name}的貼紙\n全部收集完成！"
                Celebration.All -> "全部 ${game.total} 張貼紙\n都收集到了！你好棒！"
            }
            Text(title, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Ink, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            val dancers: List<Pair<Animal, Int>> = when (c) {
                is Celebration.One -> {
                    val a = c.animal
                    listOf(a to (a.poseIndex("jump") ?: a.poseIndex("wave") ?: 0),
                        a to (a.poseIndex("heart") ?: a.poseIndex("carrot") ?: a.poseIndex("lantern") ?: 0))
                }
                Celebration.All -> game.repo.animals.map { a -> a to (a.poseIndex("wave") ?: 0) }
            }
            Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                dancers.forEachIndexed { k, (a, i) ->
                    val phase = if (k % 2 == 0) t else 1f - t
                    Image(
                        game.repo.optionalImage("studio/${a.id}.webp") ?: game.repo.pose(a, i), a.name,
                        Modifier
                            .size(if (dancers.size > 2) 76.dp else 120.dp)
                            .graphicsLayer {
                                translationY = -phase * 40f
                                rotationZ = (phase - 0.5f) * 16f
                            },
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("點一下繼續玩", fontSize = 20.sp, color = Ink.copy(alpha = 0.7f))
        }
    }
}

package tw.local.cutepets

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
fun HomeScreen(game: Game, go: (Screen) -> Unit) {
    val animals = game.repo.animals
    game.repo.bg("home")?.let { Image(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Chip("⭐ ${game.progress.stars}")
            Spacer(Modifier.weight(1f))
            HoldButton("🔒", size = 56.dp, onTap = {}, onDone = { go(Screen.Parent) })
        }
        Title()
        Text("點一隻好朋友來玩吧！", fontSize = 24.sp, color = Ink, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            animals.chunked(2).forEachIndexed { r, row ->
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    row.forEachIndexed { c, a ->
                        AnimalCard(game, a, phase = (r * 2 + c) * 0.25f, modifier = Modifier.weight(1f)) {
                            go(Screen.Pet(a))
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
            RoundButton("🎮", "小遊戲", Color(0xFFFFCC80), size = 92.dp) {
                game.sfx.play("pop"); go(Screen.Games(animals.first()))
            }
            RoundButton("📖", "收集冊 ${game.collected}/${game.total}", Color(0xFFB2EBF2), size = 92.dp) {
                game.sfx.play("pop"); go(Screen.Album)
            }
        }
    }
}

@Composable
private fun Title() {
    val inf = rememberInfiniteTransition(label = "title")
    val s by inf.animateFloat(1f, 1.06f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "s")
    Text(
        "🐾 萌寵樂園 🐾",
        fontSize = 42.sp,
        fontWeight = FontWeight.ExtraBold,
        color = Color(0xFFE91E63),
        modifier = Modifier
            .padding(vertical = 6.dp)
            .graphicsLayer { scaleX = s; scaleY = s },
    )
}

@Composable
private fun AnimalCard(game: Game, a: Animal, phase: Float, modifier: Modifier, onGo: () -> Unit) {
    val scope = rememberCoroutineScope()
    val pet = remember(a) { game.newPet(a, unlockPoses = false).apply { wander = false } }
    LaunchedEffect(a, game.progress.equipSeq) { game.dressUp(pet) }
    // 每隻偶爾自己動一下，看起來是活的
    LaunchedEffect(a) {
        delay((phase * 4000).toLong() + 1500)
        while (true) {
            when (Random.nextInt(3)) {
                0 -> pet.hop(0.6f)
                1 -> pet.lean.kick(if (Random.nextBoolean()) 4f else -4f)
                else -> pet.squash.kick(2.5f)
            }
            delay(2500L + Random.nextLong(3500L))
        }
    }
    val busy = remember { booleanArrayOf(false) }
    Box(
        modifier
            .aspectRatio(0.82f)
            .shadow(8.dp, RoundedCornerShape(32.dp))
            .background(
                Brush.verticalGradient(listOf(Color.White, a.color.copy(alpha = 0.55f))),
                RoundedCornerShape(32.dp),
            )
            .border(4.dp, Color.White, RoundedCornerShape(32.dp))
            .clickable(remember { MutableInteractionSource() }, null) {
                if (busy[0]) return@clickable
                busy[0] = true
                game.sfx.play(a.voice, rate = 0.95f + Random.nextFloat() * 0.2f)
                pet.hop(1.3f)
                pet.burst(listOf("💖", "✨"), 5)
                scope.launch {
                    delay(700)
                    game.unlock(a, a.stand)
                    onGo()
                    busy[0] = false
                }
            },
        contentAlignment = Alignment.BottomCenter,
    ) {
        val portrait = game.repo.optionalImage("studio/${a.id}.webp")
        if (portrait != null) {
            val motion = rememberInfiniteTransition(label="portrait")
            val breath by motion.animateFloat(0.97f,1.02f,infiniteRepeatable(tween(1600+(phase*750).toInt()),RepeatMode.Reverse),label="breath")
            Image(portrait,a.name,Modifier.fillMaxSize().padding(bottom=40.dp,top=6.dp).graphicsLayer { scaleY=breath; rotationZ=(breath-1f)*36 },contentScale=ContentScale.Fit)
        } else PetView(pet, 220.dp, Modifier.fillMaxSize().padding(bottom = 40.dp, top = 6.dp), interactive = false)
        Text(
            a.name, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Ink,
            modifier = Modifier.padding(bottom = 8.dp),
        )
    }
}

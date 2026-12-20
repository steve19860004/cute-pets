package tw.local.cutepets

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun AlbumScreen(game: Game, go: (Screen) -> Unit) {
    val p = game.progress
    var preview by remember { mutableStateOf<Pair<Animal, Int>?>(null) }
    var tip by remember { mutableStateOf<String?>(null) }
    var tipSeq by remember { mutableIntStateOf(0) }
    LaunchedEffect(tipSeq) {
        if (tipSeq > 0) {
            delay(3000)
            tip = null
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("🏠", null, Color.White, size = 64.dp) { game.sfx.play("pop"); go(Screen.Home) }
                Spacer(Modifier.weight(1f))
                Text("📖 收集冊", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF00838F))
                Spacer(Modifier.weight(1f))
                Chip("${game.collected}/${game.total}")
            }
            Spacer(Modifier.height(10.dp))
            // 進度條
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .background(Color.White, RoundedCornerShape(50))
                    .border(2.dp, Color(0xFFB2EBF2), RoundedCornerShape(50)),
            ) {
                val f = if (game.total == 0) 0f else game.collected.toFloat() / game.total
                Box(
                    Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(f.coerceAtLeast(0.04f))
                        .background(Color(0xFF4DD0E1), RoundedCornerShape(50)),
                )
            }
            if (game.collected >= game.total && game.total > 0) {
                Spacer(Modifier.height(10.dp))
                BigTextButton("🏆 全部收集完成！再看一次獎勵", Sun, Modifier.fillMaxWidth()) {
                    game.celebrate = Celebration.All
                }
            }
            Spacer(Modifier.height(10.dp))
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                for (a in game.repo.animals) {
                    val n = p.countFor(a)
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .shadow(5.dp, RoundedCornerShape(28.dp))
                            .background(a.color.copy(alpha = 0.35f), RoundedCornerShape(28.dp))
                            .background(Color.White.copy(alpha = 0.5f), RoundedCornerShape(28.dp))
                            .padding(12.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(a.name, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                            Spacer(Modifier.weight(1f))
                            Text(
                                if (n >= a.poseCount) "✅ 全部集滿！" else "$n / ${a.poseCount}",
                                fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        (0 until a.poseCount).chunked(3).forEach { row ->
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                row.forEach { i ->
                                    Sticker(game, a, i, p.has(a, i), Modifier.weight(1f)) {
                                        if (p.has(a, i)) {
                                            game.sfx.play(a.voice)
                                            preview = a to i
                                        } else {
                                            game.sfx.play("pop", rate = 0.8f)
                                            tip = hintFor(a, i)
                                            tipSeq++
                                        }
                                    }
                                }
                                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(80.dp))
            }
        }

        val t = tip
        if (t != null) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(24.dp)
                    .shadow(8.dp, RoundedCornerShape(24.dp))
                    .background(Color(0xFFFFFDE7), RoundedCornerShape(24.dp))
                    .padding(horizontal = 20.dp, vertical = 14.dp),
            ) {
                Text("💡 $t", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink, textAlign = TextAlign.Center)
            }
        }

        val pv = preview
        if (pv != null) {
            val (a, i) = pv
            val inf = rememberInfiniteTransition(label = "pv")
            val b by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "b")
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color(0xAA000000))
                    .clickable(remember { MutableInteractionSource() }, null) { preview = null },
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    Modifier
                        .padding(24.dp)
                        .shadow(12.dp, RoundedCornerShape(36.dp))
                        .background(Cream, RoundedCornerShape(36.dp))
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Image(
                        game.repo.pose(a, i), a.name,
                        Modifier
                            .size(300.dp)
                            .graphicsLayer { translationY = -b * 24f },
                    )
                    Text("${a.name}・${a.poseName(i)}", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                    Text("點一下關閉", fontSize = 18.sp, color = Ink.copy(alpha = 0.6f))
                }
            }
        }
    }
}

private fun hintFor(a: Animal, i: Int): String = when (a.roles[i]) {
    "stand" -> "在首頁點「${a.name}」就會得到！"
    "sit" -> "把${a.name}丟到頭暈，或一直戳牠～"
    "sleep" -> "到臥室按 🌙 讓${a.name}睡覺覺"
    else -> "在客廳摸摸${a.name}、餵牠吃東西、玩小遊戲！"
}

@Composable
private fun Sticker(game: Game, a: Animal, i: Int, has: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .aspectRatio(1f)
            .shadow(3.dp, RoundedCornerShape(20.dp))
            .background(if (has) Color.White else Color(0xFFECEFF1), RoundedCornerShape(20.dp))
            .border(3.dp, if (has) Sun else Color.White, RoundedCornerShape(20.dp))
            .clickable(remember { MutableInteractionSource() }, null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            game.repo.thumb(a, i), if (has) a.poseName(i) else "還沒收集",
            Modifier.fillMaxSize().padding(6.dp),
            colorFilter = if (has) null else ColorFilter.tint(Color(0xFFB0BEC5), BlendMode.SrcIn),
        )
        if (!has) Text("？", fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
    }
}

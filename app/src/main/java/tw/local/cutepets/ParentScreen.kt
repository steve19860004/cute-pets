package tw.local.cutepets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val APP_CODE = "cutepets"
private const val REPO = "cute-pets"
private const val SUPPORT_URL = "https://steve19860004.github.io/timeline-macrodroid-guide/support.html?app=$APP_CODE"
private const val ISSUE_URL = "https://github.com/steve19860004/$REPO/issues/new?template="

@Composable
fun ParentScreen(act: MainActivity, game: Game, go: (Screen) -> Unit) {
    val p = game.progress
    var confirmReset by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("👨‍👩‍👧 家長專區", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Ink)

        BigTextButton("▶️ 回到遊戲", Color(0xFFC8E6C9), Modifier.fillMaxWidth()) { go(Screen.Home) }

        Card {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    CardTitle("🔊 音效與音樂")
                    Body(if (p.soundOn) "目前：開啟" else "目前：關閉")
                }
                Switch(checked = p.soundOn, onCheckedChange = { p.setSound(it) })
            }
        }

        Card {
            CardTitle("🔒 防止小朋友跳出 App")
            Body(
                "・返回鍵在遊戲裡沒有作用，不會不小心跳出。\n" +
                    "・首頁右上角的 🔒 要按住 2 秒才會進到這裡。\n" +
                    "・「回到桌面」的手勢 App 擋不住，建議開啟 Android 內建的「螢幕固定」：\n" +
                    "  1. 到手機「設定」，搜尋「固定」（可能叫螢幕固定、應用程式固定）並開啟。\n" +
                    "  2. 打開萌寵樂園，進入「最近使用的 App」畫面。\n" +
                    "  3. 點萌寵樂園上方的圖示或選單，選「固定」。\n" +
                    "  4. 要解除時，依畫面提示同時按住返回＋多工鍵（全螢幕手勢的手機請依提示操作）。\n" +
                    "  vivo / 小米的選項名稱可能不同，在設定裡搜尋「固定」最快。"
            )
        }

        Card {
            CardTitle("📖 收集進度")
            Body("貼紙：${game.collected} / ${game.total}　星星：${p.stars} 顆")
            Spacer(Modifier.height(8.dp))
            if (!confirmReset) {
                BigTextButton("🧹 清除收集進度", Color(0xFFFFE0B2), Modifier.fillMaxWidth()) { confirmReset = true }
            } else {
                Body("確定要清除全部貼紙和星星嗎？清除後無法復原。")
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BigTextButton("取消", Color(0xFFE0E0E0), Modifier.weight(1f)) { confirmReset = false }
                    BigTextButton("確定清除", Color(0xFFFFCDD2), Modifier.weight(1f)) {
                        p.reset()
                        confirmReset = false
                    }
                }
            }
        }

        Card {
            CardTitle("☕ 支持開發・回報問題")
            Body("本 App 永久免費、不鎖功能。大部分改進來自網友回報；覺得好用的話，歡迎請開發者喝杯咖啡，讓工具繼續更新。")
            Spacer(Modifier.height(8.dp))
            BigTextButton("☕ 支持開發（贊助）", Color(0xFFFFF59D), Modifier.fillMaxWidth()) { act.openUrl(SUPPORT_URL) }
            Spacer(Modifier.height(8.dp))
            BigTextButton("🛟 黑盒子（被系統關掉的紀錄）", Color(0xFFE8F5E9), Modifier.fillMaxWidth()) { tw.local.blackbox.BlackBox.open(act) }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BigTextButton("🐞 回報 bug", Color(0xFFE1F5FE), Modifier.weight(1f)) { act.openUrl(ISSUE_URL + "bug.yml") }
                BigTextButton("💡 提功能建議", Color(0xFFF3E5F5), Modifier.weight(1f)) { act.openUrl(ISSUE_URL + "feature.yml") }
            }
        }

        Card {
            CardTitle("ℹ️ 關於")
            Body(
                "萌寵樂園 v${BuildConfig.VERSION_NAME}\n" +
                    "完全離線：不需要網路權限、沒有廣告、不收集任何資料。\n" +
                    "音效與搖籃曲（布拉姆斯《搖籃曲》，公有領域）皆由程式合成。\n" +
                    "開源授權：GPLv3"
            )
        }

        BigTextButton("🚪 離開 App", Color(0xFFFFCDD2), Modifier.fillMaxWidth()) {
            game.sfx.stopLullaby()
            act.finishAndRemoveTask()
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun Card(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .shadow(3.dp, RoundedCornerShape(20.dp))
            .background(Color.White, RoundedCornerShape(20.dp))
            .padding(16.dp),
        content = content,
    )
}

@Composable
private fun CardTitle(t: String) = Text(t, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)

@Composable
private fun Body(t: String) = Text(t, fontSize = 18.sp, color = Color(0xFF424242), lineHeight = 28.sp)

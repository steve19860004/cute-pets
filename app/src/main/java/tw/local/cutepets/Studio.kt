package tw.local.cutepets

import android.webkit.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

private const val BASE = "https://appassets.androidplatform.net/"
private class CareBridge(val progress: Progress, val view: WebView, val initial: String, val records: String, val receive: (String) -> Unit) {
    @JavascriptInterface fun collection(): String = records
    @JavascriptInterface fun outfit(): String = initial
    private val prizes = view.context.getSharedPreferences("progress", android.content.Context.MODE_PRIVATE)
    @JavascriptInterface fun trail(): String = prizes.getString("eq_trail_v1", "") ?: ""
    @JavascriptInterface fun saveTrail(bits: String) {
        if (active && bits.matches(Regex("[01]{22}"))) {
            prizes.edit().putString("eq_trail_v1", bits).apply()
        }
    }
    @JavascriptInterface fun journal(): String = prizes.getString("eq_life_v1", "") ?: ""
    @JavascriptInterface fun balance(): Int = prizes.getInt("stars", 0)
    @JavascriptInterface fun writeJournal(json: String, delta: Int): Boolean {
        return active && progress.updateJournal(json, delta)
    }
    @Volatile var active = true
    @JavascriptInterface fun signal(event: String) {
        view.post { if (active && view.isAttachedToWindow) receive(event) }
    }
}

@Suppress("SetJavaScriptEnabled")
@Composable
fun Studio(a: Animal, game: Game, resumed: Boolean, mode: String = "home", leave: (Animal) -> Unit = {}) {
    val pets = listOf("kitten","rabbit","mouse","penguin").map { id -> game.repo.animals.firstOrNull { it.id==id } }
    val n = game.progress.needs(a)
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            WebView(ctx).apply {
                layoutParams = android.view.ViewGroup.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT
                )
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                settings.blockNetworkLoads = true
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(v: WebView, req: WebResourceRequest) = true
                    override fun shouldInterceptRequest(v: WebView, req: WebResourceRequest): WebResourceResponse {
                        val path = req.url.toString().substringBefore('#').removePrefix(BASE)
                        val type = when (path) {
                            "index.html" -> "text/html"
                            "game.js" -> "application/javascript"
                            "models/kitten.glb","models/rabbit.glb","models/mouse.glb","models/penguin.glb" -> "model/gltf-binary"
                            else -> return WebResourceResponse("text/plain", "utf-8", null)
                        }
                        return WebResourceResponse(type, if (path.endsWith(".glb")) null else "utf-8",
                            ctx.assets.open("studio/$path"))
                    }
                }
                val bridge = CareBridge(game.progress, this, game.progress.equipped(a,"forest") ?: "00000", pets.joinToString("") { pet ->
                    (0..5).joinToString("") { if(pet!=null && game.progress.has(pet,it)) "1" else "0" }
                }) { e ->
                    if(e.matches(Regex("return[0-3]"))) leave(pets[e.last().digitToInt()] ?: a)
                    if(mode=="games" && e.matches(Regex("card[0-3][0-5]"))) {
                        pets[e[4].digitToInt()]?.let { game.unlock(it,e[5].digitToInt()) }
                    }
                    if(mode=="games" && e=="won") { game.progress.addStars(3);game.sfx.play("coin") }
                    if(mode=="games" && e=="pop") game.sfx.play("pop")
                    if (e.matches(Regex("style[01]{4}[0-3]"))) {
                        game.progress.equip(a, "forest", e.substring(5))
                    }
                    when(e) {
                        "favorite" -> { n.add(h=30f,f=8f); game.progress.addStars(1); game.sfx.play("coin") }
                        "fed" -> { n.add(h=18f,f=2f); game.sfx.play("yum") }
                        "soap" -> game.sfx.play("scrub", minGapMs=220)
                        "rinse" -> { if(n.clean < 70f) game.progress.addStars(1); n.add(c=100f,f=5f); game.sfx.play("splash") }
                        "sleep" -> { game.petFor(a).sleeping = true; game.sfx.play("yawn") }
                        "wake" -> game.petFor(a).sleeping = false
                        "rest" -> n.add(e=9f)
                        "eat" -> game.sfx.play("chomp")
                        "wear" -> game.sfx.play("equip")
                        "love","jump","wave","laugh" -> {
                            n.add(f=4f)
                            game.sfx.play(if(e=="laugh") "giggle" else a.voice, minGapMs=450)
                        }
                    }
                    val pose = when(e) { "love" -> "heart"; "laugh" -> "sit"; else -> e }
                    a.poseIndex(pose)?.let { game.unlock(a,it) }
                    if(e!="soap") game.progress.saveNeeds(n)
                }
                tag = bridge
                addJavascriptInterface(bridge,"Care")
                loadUrl(BASE + "index.html#" + android.net.Uri.encode(a.id) + "/" + mode)
            }
        },
        onRelease = {
            (it.tag as CareBridge).active = false
            game.petFor(a).sleeping = false
            it.removeJavascriptInterface("Care")
            it.destroy()
        },
        update = { if (resumed) it.onResume() else it.onPause() }
    )
}

@Composable
fun Explore(game: Game, a: Animal, mode: String, resumed: Boolean, go: (Screen)->Unit) {
    BackHandler { go(Screen.Home) }
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceEvenly,
            verticalAlignment=Alignment.CenterVertically) {
            TextButton(onClick={go(Screen.Home)}) { Text("回首頁") }
            Text(if(mode=="games") "3D 小遊戲" else "3D 圖鑑  ${game.collected}/${game.total}")
            Text("⭐ ${game.progress.stars}")
            TextButton(onClick={ if(mode=="games") go(Screen.Album) else go(Screen.Games(a)) }) {
                Text(if(mode=="games") "圖鑑" else "遊戲")
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            Studio(a,game,resumed,mode) { go(Screen.Pet(it)) }
        }
    }
}

package tw.local.cutepets

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateOf
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : ComponentActivity() {
    lateinit var game: Game
    val appResumed = mutableStateOf(true)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = Repo(this)
        val progress = Progress(this)
        val sfx = Sfx(this, progress, repo.animals.map { it.voice })
        game = Game(repo, progress, sfx)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        hideBars()
        game.typeface = try { androidx.core.content.res.ResourcesCompat.getFont(this, R.font.huninn) } catch (e: Exception) { null }
        setContent {
            val fam = androidx.compose.runtime.remember {
                androidx.compose.ui.text.font.FontFamily(androidx.compose.ui.text.font.Font(R.font.huninn))
            }
            androidx.compose.runtime.CompositionLocalProvider(
                LocalRepo provides game.repo,
                androidx.compose.material3.LocalTextStyle provides androidx.compose.ui.text.TextStyle(fontFamily = fam),
            ) { CutePetsApp(this) }
        }
    }

    private fun hideBars() {
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideBars()
    }

    override fun onResume() {
        super.onResume()
        appResumed.value = true
    }

    override fun onPause() {
        appResumed.value = false
        game.sfx.stopLullaby()
        super.onPause()
    }

    override fun onDestroy() {
        if (isFinishing) game.sfx.release()
        super.onDestroy()
    }

    fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: Exception) {
            Toast.makeText(this, "找不到可以開網頁的 App", Toast.LENGTH_LONG).show()
        }
    }
}

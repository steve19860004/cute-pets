package tw.local.cutepets

import android.content.Context
import android.graphics.BitmapFactory
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import org.json.JSONObject

/** 一隻角色。資料來自 assets/animals/<id>/animal.json，加新角色不用改程式。 */
data class Animal(
    val id: String,
    val name: String,
    val order: Int,
    val food: String,
    val color: Color,
    val voice: String,
    val roles: List<String>,
    val poseNames: List<String>,
) {
    val poseCount: Int get() = roles.size
    fun poseIndex(role: String): Int? = roles.indexOf(role).takeIf { it >= 0 }
    fun poseName(i: Int): String = poseNames.getOrElse(i) { "姿勢 ${i + 1}" }
}

object Foods {
    private val emoji = mapOf(
        "carrot" to "🥕", "fish" to "🐟", "cheese" to "🧀", "ice" to "🧊",
        "apple" to "🍎", "banana" to "🍌", "honey" to "🍯", "bamboo" to "🎋",
        "milk" to "🥛", "bone" to "🦴", "corn" to "🌽", "strawberry" to "🍓",
    )
    private val names = mapOf(
        "carrot" to "胡蘿蔔", "fish" to "小魚", "cheese" to "起司", "ice" to "冰塊",
        "apple" to "蘋果", "banana" to "香蕉", "honey" to "蜂蜜", "bamboo" to "竹子",
        "milk" to "牛奶", "bone" to "骨頭", "corn" to "玉米", "strawberry" to "草莓",
    )
    fun emoji(food: String) = emoji[food] ?: "🍪"
    fun name(food: String) = names[food] ?: food
}

class Repo(private val ctx: Context) {
    val animals: List<Animal>
    private val cache = HashMap<String, ImageBitmap>()

    init {
        val list = ArrayList<Animal>()
        val ids = ctx.assets.list("animals") ?: emptyArray()
        for (id in ids) {
            try {
                val text = ctx.assets.open("animals/$id/animal.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
                val j = JSONObject(text)
                val roles = j.optJSONArray("poses")?.let { arr -> List(arr.length()) { arr.getString(it) } }
                    ?: listOf("stand", "sit", "wave", "jump", "sleep", "hold")
                val names = j.optJSONArray("poseNames")?.let { arr -> List(arr.length()) { arr.getString(it) } }
                    ?: emptyList()
                val color = try {
                    Color(android.graphics.Color.parseColor(j.optString("color", "#FFCC80")))
                } catch (e: Exception) {
                    Color(0xFFFFCC80)
                }
                list += Animal(
                    id = id,
                    name = j.optString("name", id),
                    order = j.optInt("order", 99),
                    food = j.optString("food", "apple"),
                    color = color,
                    voice = j.optString("voice", "pop"),
                    roles = roles,
                    poseNames = names,
                )
            } catch (e: Exception) {
                // 設定檔壞掉的角色就跳過，不要讓整個 App 當掉
            }
        }
        animals = list.sortedWith(compareBy({ it.order }, { it.id }))
    }

    private fun load(path: String, sample: Int): ImageBitmap = cache.getOrPut("$path@$sample") {
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        ctx.assets.open(path).use { BitmapFactory.decodeStream(it, null, opts)!!.asImageBitmap() }
    }

    fun pose(a: Animal, i: Int): ImageBitmap = load("animals/${a.id}/${a.roles[i]}.webp", 1)
    fun thumb(a: Animal, i: Int): ImageBitmap = load("animals/${a.id}/${a.roles[i]}.webp", 2)
    fun hasScene(a: Animal): Boolean =
        try { ctx.assets.open("animals/${a.id}/main.webp").close(); true } catch (e: Exception) { false }
    fun scene(a: Animal): ImageBitmap = load("animals/${a.id}/main.webp", 1)
}

/** 收集進度、星星、音效開關，存在手機本機。 */
class Progress(ctx: Context) {
    private val sp = ctx.getSharedPreferences("progress", Context.MODE_PRIVATE)

    var unlocked by mutableStateOf(sp.getStringSet("unlocked", emptySet())!!.toSet())
        private set
    var stars by mutableIntStateOf(sp.getInt("stars", 0))
        private set
    var soundOn by mutableStateOf(sp.getBoolean("sound", true))
        private set

    fun key(a: Animal, i: Int) = "${a.id}:$i"
    fun has(a: Animal, i: Int) = key(a, i) in unlocked
    fun countFor(a: Animal) = (0 until a.poseCount).count { has(a, it) }

    /** 回傳 true 代表這次是新解鎖 */
    fun unlock(a: Animal, i: Int): Boolean {
        val k = key(a, i)
        if (k in unlocked) return false
        unlocked = unlocked + k
        sp.edit().putStringSet("unlocked", unlocked).apply()
        return true
    }

    fun addStar() {
        stars += 1
        sp.edit().putInt("stars", stars).apply()
    }

    fun setSound(on: Boolean) {
        soundOn = on
        sp.edit().putBoolean("sound", on).apply()
    }

    fun reset() {
        unlocked = emptySet()
        stars = 0
        sp.edit().putStringSet("unlocked", emptySet()).putInt("stars", 0).apply()
    }
}

/** 音效：短音效用 SoundPool，搖籃曲用 MediaPlayer。全部是程式合成的 WAV。 */
class Sfx(private val ctx: Context, private val progress: Progress, voices: List<String>) {
    private val pool = SoundPool.Builder()
        .setMaxStreams(6)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        ).build()
    private val ids = HashMap<String, Int>()
    private var player: MediaPlayer? = null

    init {
        val names = listOf(
            "pop", "boing", "sparkle", "yum", "nope", "shy", "unlock",
            "fanfare", "combo", "snore",
        ) + voices
        for (n in names.distinct()) {
            val res = ctx.resources.getIdentifier(n, "raw", ctx.packageName)
            if (res != 0) ids[n] = pool.load(ctx, res, 1)
        }
    }

    fun play(name: String, rate: Float = 1f, volume: Float = 1f) {
        if (!progress.soundOn) return
        val id = ids[name] ?: return
        pool.play(id, volume, volume, 1, 0, rate.coerceIn(0.5f, 2f))
    }

    fun startLullaby() {
        if (!progress.soundOn || player != null) return
        player = try {
            MediaPlayer.create(ctx, R.raw.lullaby)?.apply {
                isLooping = true
                setVolume(0.7f, 0.7f)
                start()
            }
        } catch (e: Exception) {
            null
        }
    }

    fun stopLullaby() {
        try {
            player?.stop()
            player?.release()
        } catch (_: Exception) {
        }
        player = null
    }

    fun release() {
        stopLullaby()
        pool.release()
    }
}

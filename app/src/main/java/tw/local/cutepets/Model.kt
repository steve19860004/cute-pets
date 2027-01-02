package tw.local.cutepets

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import org.json.JSONObject

/** 頭頂（戴帽子）與雙眼中間（戴眼鏡）的位置，0..1 是相對整張圖 */
data class Anchor(val headX: Float, val headY: Float, val eyeX: Float, val eyeY: Float)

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
    val headSize: Float,
    val anchors: Map<String, Anchor>,
) {
    val poseCount: Int get() = roles.size
    fun poseIndex(role: String): Int? = roles.indexOf(role).takeIf { it >= 0 }
    fun poseName(i: Int): String = poseNames.getOrElse(i) { "姿勢 ${i + 1}" }
    fun anchor(i: Int): Anchor = anchors[roles.getOrNull(i)] ?: Anchor(0.5f, 0.2f, 0.5f, 0.35f)
    val stand: Int get() = poseIndex("stand") ?: 0
}

object Foods {
    val all = listOf("carrot", "fish", "cheese", "ice", "apple", "banana", "strawberry", "milk", "honey", "corn")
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

/** 一套換裝：assets/animals/<角色>/costumes/<id>/ 底下放 6 張姿勢圖＋costume.json */
data class Costume(val id: String, val name: String, val cost: Int)

class Repo(private val ctx: Context) {
    val animals: List<Animal>
    private val costumeMap = HashMap<String, List<Costume>>()
    private val optional = HashMap<String, ImageBitmap?>()
    private val cache = HashMap<String, ImageBitmap>()
    private val raw = HashMap<String, Bitmap>()

    init {
        val list = ArrayList<Animal>()
        val ids = ctx.assets.list("animals") ?: emptyArray()
        for (id in ids) {
            try {
                val text = ctx.assets.open("animals/$id/animal.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
                val j = JSONObject(text)
                val roles = j.optJSONArray("poses")?.let { arr -> List(arr.length()) { arr.getString(it) } }
                    ?: listOf("stand", "sit", "wave", "jump", "sleep", "heart")
                val names = j.optJSONArray("poseNames")?.let { arr -> List(arr.length()) { arr.getString(it) } }
                    ?: emptyList()
                val color = try {
                    Color(android.graphics.Color.parseColor(j.optString("color", "#FFCC80")))
                } catch (e: Exception) {
                    Color(0xFFFFCC80)
                }
                val anchors = HashMap<String, Anchor>()
                j.optJSONObject("anchors")?.let { o ->
                    for (k in o.keys()) {
                        val arr = o.optJSONArray(k) ?: continue
                        if (arr.length() >= 4) {
                            anchors[k] = Anchor(
                                arr.getDouble(0).toFloat(), arr.getDouble(1).toFloat(),
                                arr.getDouble(2).toFloat(), arr.getDouble(3).toFloat(),
                            )
                        }
                    }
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
                    headSize = j.optDouble("headSize", 0.42).toFloat(),
                    anchors = anchors,
                )
            } catch (e: Exception) {
                // 設定檔壞掉的角色就跳過，不要讓整個 App 當掉
            }
        }
        animals = list.sortedWith(compareBy({ it.order }, { it.id }))
        for (a in animals) {
            val ids2 = try { ctx.assets.list("animals/${a.id}/costumes") ?: emptyArray() } catch (e: Exception) { emptyArray() }
            costumeMap[a.id] = ids2.mapNotNull { cid ->
                try {
                    val t = ctx.assets.open("animals/${a.id}/costumes/$cid/costume.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
                    val j = JSONObject(t)
                    Costume(cid, j.optString("name", cid), j.optInt("cost", 5)) to j.optInt("order", 99)
                } catch (e: Exception) {
                    null
                }
            }.sortedBy { it.second }.map { it.first }
        }
    }

    fun costumes(a: Animal): List<Costume> = costumeMap[a.id] ?: emptyList()

    private fun exists(path: String): Boolean =
        try { ctx.assets.open(path).close(); true } catch (e: Exception) { false }

    /** 有美術圖就用，沒有就回傳 null（畫面會用原本的樣式） */
    fun optionalImage(path: String): ImageBitmap? = optional.getOrPut(path) {
        if (exists(path)) load(path, 1) else null
    }
    fun bg(name: String): ImageBitmap? = optionalImage("bg/$name.webp")
    fun ui(name: String): ImageBitmap? = optionalImage("ui/$name.webp")

    private fun decode(path: String, sample: Int): Bitmap = raw.getOrPut("$path@$sample") {
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        ctx.assets.open(path).use { BitmapFactory.decodeStream(it, null, opts)!! }
    }

    private fun load(path: String, sample: Int): ImageBitmap = cache.getOrPut("$path@$sample") {
        decode(path, sample).asImageBitmap()
    }

    private fun posePath(a: Animal, i: Int, costume: String?): String {
        if (costume != null) {
            val p = "animals/${a.id}/costumes/$costume/${a.roles[i]}.webp"
            if (optionalExists.getOrPut(p) { exists(p) }) return p
        }
        return "animals/${a.id}/${a.roles[i]}.webp"
    }
    private val optionalExists = HashMap<String, Boolean>()

    fun poseBitmap(a: Animal, i: Int, costume: String? = null): Bitmap = decode(posePath(a, i, costume), 1)
    fun costumeThumb(a: Animal, costume: String?): ImageBitmap = load(posePath(a, a.stand, costume), 2)
    fun pose(a: Animal, i: Int): ImageBitmap = load("animals/${a.id}/${a.roles[i]}.webp", 1)
    fun thumb(a: Animal, i: Int): ImageBitmap = load("animals/${a.id}/${a.roles[i]}.webp", 2)
    fun scene(a: Animal): ImageBitmap = load("animals/${a.id}/main.webp", 1)
    fun hasScene(a: Animal): Boolean =
        try { ctx.assets.open("animals/${a.id}/main.webp").close(); true } catch (e: Exception) { false }
}

/** 一隻寵物的照顧數值（0..100） */
class Needs(val id: String) {
    var hunger by mutableFloatStateOf(80f)   // 飽足
    var happy by mutableFloatStateOf(80f)    // 心情
    var energy by mutableFloatStateOf(80f)   // 精神
    var clean by mutableFloatStateOf(80f)    // 乾淨
    var lastTs: Long = System.currentTimeMillis()

    fun add(h: Float = 0f, f: Float = 0f, e: Float = 0f, c: Float = 0f) {
        hunger = (hunger + h).coerceIn(0f, 100f)
        happy = (happy + f).coerceIn(0f, 100f)
        energy = (energy + e).coerceIn(0f, 100f)
        clean = (clean + c).coerceIn(0f, 100f)
    }

    /** 隨時間慢慢下降；最低到 FLOOR，不會讓小朋友回來看到太慘的樣子 */
    fun decay(now: Long, sleeping: Boolean) {
        val min = ((now - lastTs).coerceAtLeast(0L) / 60000f).coerceAtMost(600f)
        lastTs = now
        if (min <= 0f) return
        fun d(v: Float, rate: Float) = if (v <= FLOOR) v else (v - rate * min).coerceAtLeast(FLOOR)
        hunger = d(hunger, 0.6f)
        happy = d(happy, 0.5f)
        clean = d(clean, 0.3f)
        energy = if (sleeping) energy else d(energy, 0.35f)
    }

    fun encode() = "$hunger,$happy,$energy,$clean,$lastTs"

    companion object {
        const val FLOOR = 15f
        fun decode(id: String, s: String?): Needs = Needs(id).apply {
            val p = s?.split(",") ?: return@apply
            if (p.size >= 5) {
                hunger = p[0].toFloatOrNull() ?: 80f
                happy = p[1].toFloatOrNull() ?: 80f
                energy = p[2].toFloatOrNull() ?: 80f
                clean = p[3].toFloatOrNull() ?: 80f
                lastTs = p[4].toLongOrNull() ?: System.currentTimeMillis()
            }
        }
    }
}

/** 收集進度、星星、衣櫥、照顧數值、音效開關，存在手機本機。 */
class Progress(ctx: Context) {
    private val sp = ctx.getSharedPreferences("progress", Context.MODE_PRIVATE)

    var unlocked by mutableStateOf(sp.getStringSet("unlocked", emptySet())!!.toSet())
        private set
    var stars by mutableIntStateOf(sp.getInt("stars", 0))
        private set
    var soundOn by mutableStateOf(sp.getBoolean("sound", true))
        private set
    var owned by mutableStateOf(sp.getStringSet("owned", emptySet())!!.toSet())
        private set
    private val needsMap = HashMap<String, Needs>()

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

    @Synchronized fun updateJournal(json: String, delta: Int): Boolean {
        if (json.length > 2048 || delta !in -6..5 || stars + delta < 0) return false
        stars += delta
        sp.edit().putString("eq_life_v1", json).putInt("stars", stars).apply()
        return true
    }
    @Synchronized fun addStars(n: Int) {
        stars = (stars + n).coerceAtLeast(0)
        sp.edit().putInt("stars", stars).apply()
    }

    fun ownsCostume(a: Animal, c: Costume) = c.cost <= 0 || "costume:${a.id}:${c.id}" in owned
    fun buyCostume(a: Animal, c: Costume): Boolean {
        if (ownsCostume(a, c)) return true
        if (stars < c.cost) return false
        addStars(-c.cost)
        owned = owned + "costume:${a.id}:${c.id}"
        sp.edit().putStringSet("owned", owned).apply()
        return true
    }

    fun equipped(a: Animal, slot: String): String? = sp.getString("eq_${a.id}_$slot", null)
    fun equip(a: Animal, slot: String, id: String?) {
        sp.edit().putString("eq_${a.id}_$slot", id).apply()
        equipSeq++
    }
    var equipSeq by mutableIntStateOf(0)
        private set

    fun needs(a: Animal): Needs = needsMap.getOrPut(a.id) { Needs.decode(a.id, sp.getString("needs_${a.id}", null)) }
    fun saveNeeds(n: Needs) {
        sp.edit().putString("needs_${n.id}", n.encode()).apply()
    }

    fun setSound(on: Boolean) {
        soundOn = on
        sp.edit().putBoolean("sound", on).apply()
    }

    fun reset() {
        unlocked = emptySet()
        stars = 0
        owned = emptySet()
        val e = sp.edit().putStringSet("unlocked", emptySet()).putInt("stars", 0).putStringSet("owned", emptySet())
        for (k in sp.all.keys) if (k.startsWith("eq_") || k.startsWith("needs_")) e.remove(k)
        e.apply()
        needsMap.clear()
        equipSeq++
    }
}

/** 音效：短音效用 SoundPool，搖籃曲用 MediaPlayer。全部是程式合成的 WAV。 */
class Sfx(private val ctx: Context, private val progress: Progress, voices: List<String>) {
    private val pool = SoundPool.Builder()
        .setMaxStreams(8)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        ).build()
    private val ids = HashMap<String, Int>()
    private var player: MediaPlayer? = null
    private val last = HashMap<String, Long>()

    init {
        val names = listOf(
            "pop", "boing", "sparkle", "yum", "nope", "shy", "unlock", "fanfare", "combo", "snore",
            "giggle", "purr", "grr", "dizzy", "chomp", "splash", "scrub", "bubble", "yawn", "growl",
            "whoosh", "thud", "coin", "flip", "cheer", "equip",
        ) + voices
        for (n in names.distinct()) {
            val res = ctx.resources.getIdentifier(n, "raw", ctx.packageName)
            if (res != 0) ids[n] = pool.load(ctx, res, 1)
        }
    }

    /** minGapMs：同一個音效最短間隔，避免連續觸發變成噪音 */
    fun play(name: String, rate: Float = 1f, volume: Float = 1f, minGapMs: Long = 0L) {
        if (!progress.soundOn) return
        val id = ids[name] ?: return
        if (minGapMs > 0) {
            val now = System.currentTimeMillis()
            if (now - (last[name] ?: 0L) < minGapMs) return
            last[name] = now
        }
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

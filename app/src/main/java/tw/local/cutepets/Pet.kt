package tw.local.cutepets

import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/** 阻尼彈簧：x 會被拉回 0，用來做 Q 彈 */
class Spring(private val k: Float, private val damp: Float) {
    var x = 0f
    var v = 0f
    fun step(dt: Float) {
        v += (-k * x - damp * v) * dt
        x += v * dt
    }
    fun kick(dv: Float) { v += dv }
}

private class Dent(val cx: Float, val cy: Float, var amp: Float, var v: Float, var life: Float)
private class Fx(var x: Float, var y: Float, val vx: Float, var vy: Float, val text: String, val size: Float, var life: Float, val maxLife: Float)

enum class Zone { HEAD, BELLY, FEET }

private val DIRT_SPOTS = listOf(
    floatArrayOf(0.02f, 0.28f, 0.035f), floatArrayOf(-0.1f, 0.12f, 0.028f), floatArrayOf(0.12f, 0.36f, 0.03f),
    floatArrayOf(-0.07f, 0.42f, 0.033f), floatArrayOf(0.1f, 0.07f, 0.025f),
)

/** 房間可以覆寫這些，決定寵物被摸、被戳、被丟時的反應 */
open class PetEvents {
    open fun onTap(pet: PetState, zone: Zone, nx: Float, ny: Float) {}
    open fun onRub(pet: PetState, zone: Zone, nx: Float, ny: Float, dist: Float) {}
    open fun onRubEnd(pet: PetState) {}
    open fun onPick(pet: PetState) {}
    open fun onThrow(pet: PetState, speed: Float) {}
    open fun onLand(pet: PetState, impact: Float) {}
}

/**
 * 一隻「活的」寵物：用網格把靜態圖變形（呼吸、Q 彈、被戳凹下去、擠壓拉伸），
 * 再加上簡單物理（抓起來、丟出去、落地彈跳、頭暈）。全部畫在同一個 Canvas 上。
 */
class PetState(val animal: Animal, private val repo: Repo) {
    var pose by mutableIntStateOf(animal.stand)
        private set
    var frame by mutableLongStateOf(0L)

    val squash = Spring(170f, 11f)  // 正：被壓扁；負：被拉長
    val lean = Spring(80f, 6f)      // 上半身左右晃
    private val dents = ArrayList<Dent>()
    private val fx = ArrayList<Fx>()
    var time = 0f
        private set

    // 位置（Canvas 內的像素，x = 腳底中心，y = 腳底）
    var x = 0f; var y = 0f
    var vx = 0f; var vy = 0f
    var rot = 0f; var vrot = 0f
    private var placed = false
    var dragging = false
        private set
    private var grabDx = 0f
    private var grabDy = 0f
    var onGround = true
        private set

    var areaW = 0f; var areaH = 0f
    var size = 0f            // 角色圖邊長（像素）
    var floorY = 0f
    var originInRoot = Offset.Zero
    var density = 3f

    // 狀態
    var sleeping = false
    var wander = true
    var interactive = true
    var dizzy = 0f
        private set
    private var emote: String? = null
    private var emoteT = 0f
    private var bubble: String? = null
    private var bubbleT = 0f
    private var idleT = 3f
    private var breathAmp = 1f

    // 打扮與髒污、泡泡
    var hat: String? = null
    var glasses: String? = null
    val dirt = ArrayList<FloatArray>()   // 相對眼睛的 dx, dy, r
    val foam = ArrayList<FloatArray>()   // 相對眼睛的 dx, dy, r

    var events: PetEvents = PetEvents()
    var onPoseShown: (Int) -> Unit = {}
    var onSound: (String, Float) -> Unit = { _, _ -> }

    // ───── 動作 API ─────
    fun setPose(i: Int, pop: Boolean = true) {
        if (i !in 0 until animal.poseCount) return
        if (i != pose) {
            pose = i
            if (pop) squash.kick(-5f)
        }
        onPoseShown(i)
    }
    fun setRole(role: String, pop: Boolean = true) { animal.poseIndex(role)?.let { setPose(it, pop) } }
    fun firstRole(vararg roles: String): Int? = roles.firstNotNullOfOrNull { animal.poseIndex(it) }

    fun say(text: String, sec: Float = 2f) { bubble = text; bubbleT = sec }
    fun emote(e: String, sec: Float = 1.6f) { emote = e; emoteT = sec }

    fun poke(nx: Float, ny: Float, strength: Float = 1f) {
        if (dents.size > 6) dents.removeAt(0)
        dents += Dent(nx, ny, 0f, 2.2f * strength, 1.2f)
        squash.kick(1.2f * strength)
    }

    fun wobble(amount: Float = 1f) { lean.kick(if (Random.nextBoolean()) amount * 3f else -amount * 3f) }

    fun shakeHead() {
        lean.kick(6f)
    }

    fun hop(power: Float = 1f, towardX: Float? = null) {
        if (!onGround || dragging) return
        val g = gravity()
        vy = -sqrt(2f * g * size * 0.28f * power)
        val t = 2f * (-vy) / g
        vx = if (towardX != null) ((towardX - x) / t) else 0f
        onGround = false
        squash.kick(4f)
        onSound("boing", 0.4f)
    }

    fun makeDizzy(sec: Float = 2.5f) {
        dizzy = sec
        firstRole("sit", "stand")?.let { setPose(it) }
    }

    fun burst(emojis: List<String>, n: Int = 7, nx: Float? = null, ny: Float? = null, sizeMul: Float = 1f) {
        val a = animal.anchor(pose)
        val p = toArea(nx ?: a.headX, ny ?: (a.headY + 0.05f))
        repeat(n) {
            val ang = Random.nextFloat() * 6.283f
            val sp = size * (0.4f + Random.nextFloat() * 0.6f)
            fx += Fx(p.x, p.y, cos(ang) * sp * 0.6f, sin(ang) * sp * 0.5f - size * 0.6f, emojis.random(),
                size * 0.09f * sizeMul * (0.8f + Random.nextFloat() * 0.5f), 1.2f, 1.2f)
        }
        if (fx.size > 60) repeat(fx.size - 60) { fx.removeAt(0) }
    }

    fun eye(): Anchor = animal.anchor(pose)

    /** 依乾淨度決定身上有幾個髒點 */
    fun syncDirt(clean: Float) {
        val want = ((100f - clean) / 17f).toInt().coerceIn(0, DIRT_SPOTS.size)
        while (dirt.size > want) dirt.removeAt(dirt.size - 1)
        while (dirt.size < want) dirt += DIRT_SPOTS[dirt.size].copyOf()
    }

    fun headInArea(): Offset { val a = animal.anchor(pose); return toArea(a.headX, a.headY) }

    // ───── 座標換算 ─────
    private fun gravity() = size * 7f
    private fun spriteLeft() = x - size / 2f
    private fun spriteTop() = y - size

    fun toArea(nx: Float, ny: Float): Offset {
        val d = disp(nx, ny)
        return Offset(spriteLeft() + (nx + d.x) * size, spriteTop() + (ny + d.y) * size)
    }

    fun toNorm(p: Offset): Offset = Offset((p.x - spriteLeft()) / size, (p.y - spriteTop()) / size)

    /** 這個位置有沒有碰到角色本體（看圖片透明度） */
    fun hit(p: Offset): Boolean {
        if (size <= 0f) return false
        val n = toNorm(p)
        if (n.x < 0f || n.x > 1f || n.y < 0f || n.y > 1f) return false
        val bm = repo.poseBitmap(animal, pose)
        val r = 0.04f
        for ((ox, oy) in listOf(0f to 0f, r to 0f, -r to 0f, 0f to r, 0f to -r)) {
            val px = ((n.x + ox) * bm.width).toInt().coerceIn(0, bm.width - 1)
            val py = ((n.y + oy) * bm.height).toInt().coerceIn(0, bm.height - 1)
            if ((bm.getPixel(px, py) ushr 24) > 60) return true
        }
        return false
    }

    /** 給外面拖進來的東西（食物、衣服）用：root 座標是否在角色附近 */
    fun nearInRoot(root: Offset, slack: Float = 0.1f): Boolean {
        val n = toNorm(root - originInRoot)
        return n.x in (0.1f - slack)..(0.9f + slack) && n.y in (0.05f - slack)..(1f + slack)
    }

    fun zoneOf(nx: Float, ny: Float): Zone {
        val a = animal.anchor(pose)
        return when {
            ny < a.eyeY + 0.1f -> Zone.HEAD
            ny > 0.82f -> Zone.FEET
            else -> Zone.BELLY
        }
    }

    /** 網格變形：輸入圖上的位置（0..1），輸出位移（也是 0..1 單位） */
    private fun disp(nx: Float, ny: Float): Offset {
        val h = (1f - ny).coerceIn(0f, 1f)  // 0 = 腳底，1 = 頭頂
        val breath = sin(time * 2.6f) * breathAmp * (if (sleeping) 1.6f else 1f)
        var dx = (nx - 0.5f) * 0.012f * breath
        var dy = -h * 0.022f * breath
        // 擠壓／拉長（以腳底為準）
        val s = squash.x.coerceIn(-0.6f, 0.6f)
        dy += h * s * 0.32f
        dx += (nx - 0.5f) * s * 0.36f
        // 上半身晃動
        dx += lean.x.coerceIn(-1.5f, 1.5f) * h * h * 0.12f
        // 頭暈：上半身繞圈
        if (dizzy > 0f) {
            dx += sin(time * 9f) * h * h * 0.05f
            dy += cos(time * 9f) * h * h * 0.015f
        }
        // 被戳的地方凹下去再彈回
        for (d in dents) {
            val ddx = nx - d.cx
            val ddy = ny - d.cy
            val w = exp(-(ddx * ddx + ddy * ddy) / 0.018f)
            dx -= ddx * d.amp * w * 0.9f
            dy -= ddy * d.amp * w * 0.9f
        }
        return Offset(dx, dy)
    }

    fun setArea(w: Float, h: Float, wantSize: Float, density: Float) {
        this.density = density
        areaW = w; areaH = h
        size = min(wantSize, min(w * 0.85f, h * 0.8f))
        floorY = h - max(8f * density, h * 0.04f)
        if (!placed && w > 0f) {
            x = w / 2f; y = floorY; placed = true
        } else {
            x = x.coerceIn(size / 2f, max(size / 2f, w - size / 2f))
            if (y > floorY) y = floorY
        }
    }

    // ───── 每一格更新 ─────
    fun step(dt: Float) {
        time += dt
        squash.step(dt)
        lean.step(dt)
        val it = dents.iterator()
        while (it.hasNext()) {
            val d = it.next()
            d.v += (-260f * d.amp - 9f * d.v) * dt
            d.amp += d.v * dt
            d.life -= dt
            if (d.life <= 0f) it.remove()
        }
        val fi = fx.iterator()
        while (fi.hasNext()) {
            val f = fi.next()
            f.x += f.vx * dt; f.y += f.vy * dt; f.vy += size * 1.2f * dt
            f.life -= dt
            if (f.life <= 0f) fi.remove()
        }
        if (emoteT > 0f) { emoteT -= dt; if (emoteT <= 0f) emote = null }
        if (bubbleT > 0f) { bubbleT -= dt; if (bubbleT <= 0f) bubble = null }
        if (dizzy > 0f) {
            dizzy -= dt
            if (dizzy <= 0f) setPose(animal.stand)
        }
        if (!placed || size <= 0f) return

        if (!dragging) {
            val g = gravity()
            if (!onGround) vy += g * dt
            x += vx * dt
            y += vy * dt
            rot += vrot * dt
            if (y >= floorY) {
                val impact = vy
                y = floorY
                if (!onGround || impact > 0f) {
                    if (impact > size * 2.6f) {
                        // 摔得很大力：彈一下＋頭暈
                        vy = -impact * 0.32f
                        squash.kick(min(impact / size, 9f) * 1.3f)
                        onSound("thud", 1f)
                        events.onLand(this, impact / size)
                        onGround = false
                        if (impact > size * 3.4f && dizzy <= 0f) {
                            makeDizzy()
                            onSound("dizzy", 1f)
                            emote("💫", 2.5f)
                        }
                    } else {
                        if (impact > size * 0.8f) {
                            squash.kick(min(impact / size, 6f) * 1.1f)
                            if (impact > size * 1.6f) onSound("thud", 0.9f)
                        }
                        vy = 0f
                        onGround = true
                    }
                }
                if (onGround) {
                    vx *= exp(-10f * dt)
                    if (abs(vx) < size * 0.05f) vx = 0f
                    vrot = 0f
                }
            }
            if (onGround) rot *= exp(-10f * dt)
            val half = size / 2f
            if (x < half) { x = half; vx = abs(vx) * 0.5f; vrot = -vrot * 0.5f; squash.kick(-1.5f) }
            if (x > areaW - half) { x = areaW - half; vx = -abs(vx) * 0.5f; vrot = -vrot * 0.5f; squash.kick(-1.5f) }
            if (y - size < 0f) { y = size; vy = abs(vy) * 0.3f }
            // 閒著的時候自己跳來跳去、左顧右盼
            if (wander && onGround && !sleeping && dizzy <= 0f) {
                idleT -= dt
                if (idleT <= 0f) {
                    idleT = 3f + Random.nextFloat() * 4f
                    when (Random.nextInt(5)) {
                        0, 1 -> {
                            val tx = size / 2f + Random.nextFloat() * max(1f, areaW - size)
                            hop(0.8f + Random.nextFloat() * 0.5f, tx)
                        }
                        2 -> hop(0.6f)
                        3 -> lean.kick(if (Random.nextBoolean()) 4f else -4f)
                        else -> squash.kick(2f)
                    }
                }
            }
        }
    }

    // ───── 觸控 ─────
    fun pickUp(p: Offset) {
        dragging = true
        grabDx = x - p.x
        grabDy = y - p.y
        vx = 0f; vy = 0f
        squash.kick(-4f)
        onGround = false
        events.onPick(this)
    }

    fun dragTo(p: Offset, d: Offset) {
        x = (p.x + grabDx).coerceIn(size / 2f, max(size / 2f, areaW - size / 2f))
        y = (p.y + grabDy).coerceIn(size, floorY)
        lean.kick(-d.x / size * 30f)
        rot = (rot + d.x * 0.05f).coerceIn(-25f, 25f)
    }

    fun release(v: Offset) {
        dragging = false
        vx = v.x.coerceIn(-size * 9f, size * 9f)
        vy = v.y.coerceIn(-size * 9f, size * 9f)
        vrot = vx / size * 60f
        onGround = false
        val sp = sqrt(vx * vx + vy * vy) / size
        if (sp > 2.5f) {
            onSound("whoosh", 1f)
            events.onThrow(this, sp)
        }
    }

    // ───── 繪圖 ─────
    private val MW = 14
    private val MH = 14
    private val verts = FloatArray((MW + 1) * (MH + 1) * 2)
    private val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()

    fun draw(c: android.graphics.Canvas) {
        if (!placed || size <= 0f) return
        val bm: Bitmap = repo.poseBitmap(animal, pose)
        // 地上的影子
        val lift = ((floorY - y) / size).coerceIn(0f, 2f)
        val sw = size * (0.5f - lift * 0.15f).coerceAtLeast(0.15f) * (1f + squash.x.coerceIn(-0.5f, 0.5f) * 0.4f)
        fill.color = android.graphics.Color.argb((60 * (1f - lift * 0.4f)).toInt().coerceIn(10, 60), 0, 0, 0)
        rect.set(x - sw / 2f, floorY - size * 0.035f, x + sw / 2f, floorY + size * 0.035f)
        c.drawOval(rect, fill)

        c.save()
        c.rotate(rot, x, y - size / 2f)
        var k = 0
        for (j in 0..MH) {
            val ny = j / MH.toFloat()
            for (i in 0..MW) {
                val nx = i / MW.toFloat()
                val p = toArea(nx, ny)
                verts[k++] = p.x
                verts[k++] = p.y
            }
        }
        c.drawBitmapMesh(bm, MW, MH, verts, 0, null, 0, bmpPaint)

        // 髒污、泡泡（位置相對於眼睛，換姿勢也會跟著身體）
        val ea = animal.anchor(pose)
        for (d in dirt) {
            val p = toArea(ea.eyeX + d[0], ea.eyeY + d[1])
            fill.color = android.graphics.Color.argb(150, 121, 85, 72)
            c.drawCircle(p.x, p.y, d[2] * size, fill)
            fill.color = android.graphics.Color.argb(90, 93, 64, 55)
            c.drawCircle(p.x + d[2] * size * 0.3f, p.y - d[2] * size * 0.2f, d[2] * size * 0.55f, fill)
        }
        for (f in foam) {
            val p = toArea(ea.eyeX + f[0], ea.eyeY + f[1])
            fill.color = android.graphics.Color.argb(235, 255, 255, 255)
            c.drawCircle(p.x, p.y, f[2] * size, fill)
            fill.color = android.graphics.Color.argb(120, 179, 229, 252)
            c.drawCircle(p.x - f[2] * size * 0.3f, p.y - f[2] * size * 0.3f, f[2] * size * 0.3f, fill)
        }

        // 打扮
        val a = animal.anchor(pose)
        val head = toArea(a.headX, a.headY)
        val tilt = lean.x.coerceIn(-1.5f, 1.5f) * 12f + (if (dizzy > 0f) sin(time * 9f) * 8f else 0f)
        glasses?.let { g ->
            val e = toArea(a.eyeX, a.eyeY)
            val gs = size * animal.headSize * 0.62f
            drawEmoji(c, g, e.x, e.y, gs, tilt * 0.6f)
        }
        hat?.let { h ->
            val hs = size * animal.headSize * 0.72f
            drawEmoji(c, h, head.x, head.y - hs * 0.3f, hs, tilt)
        }
        // 心情符號
        emote?.let { e ->
            val es = size * 0.14f
            val bob = sin(time * 6f) * es * 0.15f
            drawEmoji(c, e, head.x + size * 0.2f, head.y - size * 0.02f + bob, es, 0f)
        }
        if (dizzy > 0f) {
            val r = size * 0.16f
            for (s in 0 until 3) {
                val ang = time * 5f + s * 2.094f
                drawEmoji(c, "⭐", head.x + cos(ang) * r, head.y - size * 0.04f + sin(ang) * r * 0.35f, size * 0.07f, 0f)
            }
        }
        if (sleeping) {
            for (s in 0 until 3) {
                val p = ((time * 0.45f + s / 3f) % 1f)
                textPaint.alpha = ((1f - p) * 255).toInt()
                drawEmoji(c, "💤", head.x + size * (0.12f + p * 0.18f), head.y - p * size * 0.35f, size * (0.06f + s * 0.02f), 0f)
                textPaint.alpha = 255
            }
        }
        c.restore()

        // 飛出去的小特效
        for (f in fx) {
            textPaint.alpha = ((f.life / f.maxLife).coerceIn(0f, 1f) * 255).toInt()
            drawEmoji(c, f.text, f.x, f.y, f.size, 0f)
        }
        textPaint.alpha = 255

        // 對話泡泡（不跟著旋轉）
        bubble?.let { b -> drawBubble(c, b, head.x, (head.y - size * 0.22f)) }
    }

    private fun drawEmoji(c: android.graphics.Canvas, s: String, cx: Float, cy: Float, sz: Float, rotDeg: Float) {
        textPaint.textSize = sz
        if (rotDeg != 0f) { c.save(); c.rotate(rotDeg, cx, cy) }
        c.drawText(s, cx, cy + sz * 0.35f, textPaint)
        if (rotDeg != 0f) c.restore()
    }

    private fun drawBubble(c: android.graphics.Canvas, s: String, cx: Float, cy: Float) {
        textPaint.textSize = 20f * density
        textPaint.color = android.graphics.Color.rgb(93, 64, 55)
        val tw = textPaint.measureText(s)
        val pad = 12f * density
        val w = tw + pad * 2
        val h = 20f * density + pad * 1.2f
        val left = (cx - w / 2f).coerceIn(4f, max(4f, areaW - w - 4f))
        val top = (cy - h).coerceAtLeast(4f)
        fill.color = android.graphics.Color.argb(40, 0, 0, 0)
        rect.set(left + 3f, top + 4f, left + w + 3f, top + h + 4f)
        c.drawRoundRect(rect, h / 2f, h / 2f, fill)
        fill.color = android.graphics.Color.WHITE
        rect.set(left, top, left + w, top + h)
        c.drawRoundRect(rect, h / 2f, h / 2f, fill)
        c.drawText(s, left + w / 2f, top + h / 2f + textPaint.textSize * 0.35f, textPaint)
        textPaint.color = android.graphics.Color.BLACK
    }
}

/**
 * 顯示一隻會動的寵物。
 * grabbable：可以按住抓起來甩；interactive：可以摸、戳。
 */
@Composable
fun PetView(
    pet: PetState,
    spriteSize: Dp,
    modifier: Modifier = Modifier,
    grabbable: Boolean = true,
    interactive: Boolean = true,
) {
    val density = LocalDensity.current
    val want = with(density) { spriteSize.toPx() }
    LaunchedEffect(pet) {
        var last = 0L
        while (true) {
            withFrameNanos { n ->
                if (last != 0L) pet.step(((n - last) / 1_000_000_000f).coerceIn(0f, 0.05f))
                last = n
                pet.frame = n
            }
        }
    }
    var m = modifier
        .onSizeChanged { pet.setArea(it.width.toFloat(), it.height.toFloat(), want, density.density) }
        .onGloballyPositioned { pet.originInRoot = it.boundsInRoot().topLeft }
    if (interactive) {
        m = m.pointerInput(pet, grabbable) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = true)
                if (!pet.hit(down.position)) return@awaitEachGesture
                down.consume()
                val start = down.uptimeMillis
                val vt = VelocityTracker()
                vt.addPosition(down.uptimeMillis, down.position)
                var last = down.position
                var moved = 0f
                var mode = 0 // 0 還沒決定、1 摸、2 抓起來
                var lastTime = down.uptimeMillis
                var rubAcc = 0f
                while (true) {
                    val ev = withTimeoutOrNull(40L) { awaitPointerEvent() }
                    if (ev == null) {
                        // 手指按著不動：夠久就抓起來
                        if (mode == 0 && grabbable && android.os.SystemClock.uptimeMillis() - start > 320) {
                            mode = 2
                            pet.pickUp(last)
                        }
                        continue
                    }
                    val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                    lastTime = ch.uptimeMillis
                    vt.addPosition(ch.uptimeMillis, ch.position)
                    if (!ch.pressed) break
                    val d = ch.position - last
                    last = ch.position
                    moved += d.getDistance()
                    if (mode == 0) {
                        if (grabbable && ch.uptimeMillis - start > 320 && moved < viewConfiguration.touchSlop * 2) {
                            mode = 2
                            pet.pickUp(ch.position)
                        } else if (moved > viewConfiguration.touchSlop) {
                            mode = 1
                        }
                    }
                    when (mode) {
                        1 -> {
                            val n = pet.toNorm(ch.position)
                            rubAcc += d.getDistance() / pet.size
                            pet.poke(n.x.coerceIn(0f, 1f), n.y.coerceIn(0f, 1f), 0.25f)
                            if (rubAcc > 0.15f) {
                                pet.events.onRub(pet, pet.zoneOf(n.x, n.y), n.x, n.y, rubAcc)
                                rubAcc = 0f
                            }
                        }
                        2 -> pet.dragTo(ch.position, d)
                    }
                    ch.consume()
                }
                when (mode) {
                    0 -> if (lastTime - start < 400) {
                        val n = pet.toNorm(down.position)
                        pet.poke(n.x, n.y, 1f)
                        pet.events.onTap(pet, pet.zoneOf(n.x, n.y), n.x, n.y)
                    }
                    1 -> pet.events.onRubEnd(pet)
                    2 -> {
                        val v = vt.calculateVelocity()
                        pet.release(Offset(v.x, v.y))
                    }
                }
                if (mode == 0 && pet.dragging) pet.release(Offset.Zero)
            }
        }
    }
    Canvas(m) {
        pet.frame
        drawIntoCanvas { pet.draw(it.nativeCanvas) }
    }
}

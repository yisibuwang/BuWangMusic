package me.sorihiko.dango.musicui

import me.sorihiko.dango.music.CoverCache
import me.sorihiko.dango.music.MusicPlayer
import me.sorihiko.dango.ui.Theme
import me.sorihiko.dango.ui.ThemeMode
import me.sorihiko.dango.utils.Color

import java.awt.image.BufferedImage
import kotlin.math.exp
import kotlin.math.max

/**
 * 播放器界面的强调色：跟着正在放的歌的封面走（复用 [CoverCache] 里的图，不额外下载）。
 * 没放歌、封面黑白、或者用户在设置里关闭了"强调色跟随封面"时回到默认色（红）。
 * 同步提取主色与副色（新主页光晕与背景使用），并针对浅色主题自动压暗过亮色相以保障文字可读性。
 */
internal object Accent {
    val DEFAULT = Color.fromHex("#FF375F")

    /** 是否开启"强调色跟随封面"（由 NeteaseMusicModule 同步写入） */
    @Volatile var enabled: Boolean = true

    /** 主强调色（按钮、进度条、选中态） */
    @Volatile var color: Color = DEFAULT
        private set

    /** 封面里的第二个代表色（新主页光晕与背景用；没有明显副色时等于 [color]） */
    @Volatile var second: Color = DEFAULT
        private set

    private var key = ""
    private var resolved = false
    private var pendingSince = 0L
    private var lastLight = false
    private var target = DEFAULT
    private var target2 = DEFAULT
    private var rawFirst: Color? = null
    private var rawSecond: Color? = null

    private var cr = DEFAULT.r
    private var cg = DEFAULT.g
    private var cb = DEFAULT.b
    private var sr = DEFAULT.r
    private var sg = DEFAULT.g
    private var sb = DEFAULT.b

    /** 每帧调一次；[dtMs] 是这一帧的毫秒数 */
    fun tick(dtMs: Float) {
        val light = Theme.mode == ThemeMode.LIGHT
        if (!enabled) {
            target = DEFAULT
            target2 = DEFAULT
            Theme.coverTint = null
        } else {
            val t = MusicPlayer.shownTrack
            val k = t?.key ?: ""
            if (k != key) {
                key = k
                resolved = t == null
                pendingSince = System.currentTimeMillis()
                rawFirst = null
                rawSecond = null
                if (t == null) {
                    target = DEFAULT
                    target2 = DEFAULT
                }
            }
            if (!resolved && t != null) {
                CoverCache.track(t)   // 还没下载的话顺便触发下载
                val img = CoverCache.image("t:" + t.key)
                if (img != null) {
                    val picked = try { pick(img) } catch (_: Exception) { null }
                    rawFirst = picked?.first
                    rawSecond = picked?.second
                    lastLight = light
                    target = rawFirst?.let { adaptForTheme(it, light) } ?: DEFAULT
                    target2 = rawSecond?.let { adaptForTheme(it, light) } ?: target
                    resolved = true
                } else if (System.currentTimeMillis() - pendingSince > 5000L) {
                    target = DEFAULT
                    target2 = DEFAULT
                }
            } else if (light != lastLight) {
                // 切到浅色 / 深色主题时，立即按新背景亮度重算目标强调色
                lastLight = light
                target = rawFirst?.let { adaptForTheme(it, light) } ?: DEFAULT
                target2 = rawSecond?.let { adaptForTheme(it, light) } ?: target
            }
        }
        val f = 1f - exp(-dtMs / 260f)
        cr += (target.r - cr) * f
        cg += (target.g - cg) * f
        cb += (target.b - cb) * f
        color = Color(cr, cg, cb, 1f)
        sr += (target2.r - sr) * f
        sg += (target2.g - sg) * f
        sb += (target2.b - sb) * f
        second = Color(sr, sg, sb, 1f)
        Theme.coverTint = if (enabled) color else null
    }

    /** 按当前主题背景明暗校正亮度：深底防太暗、浅底防太亮发白 */
    private fun adaptForTheme(base: Color, light: Boolean): Color {
        var r = base.r
        var g = base.g
        var b = base.b
        val luma = 0.2126f * r + 0.7152f * g + 0.0722f * b
        if (light) {
            if (luma > 0.44f) {
                val k = 0.44f / luma
                r *= k; g *= k; b *= k
            } else if (luma < 0.16f) {
                val k = (0.16f - luma) / (1f - luma)
                r += (1f - r) * k; g += (1f - g) * k; b += (1f - b) * k
            }
        } else {
            if (luma > 0.60f) {
                val k = 0.60f / luma
                r *= k; g *= k; b *= k
            } else if (luma < 0.30f) {
                val k = (0.30f - luma) / (1f - luma)
                r += (1f - r) * k; g += (1f - g) * k; b += (1f - b) * k
            }
        }
        return Color(r.coerceIn(0f, 1f), g.coerceIn(0f, 1f), b.coerceIn(0f, 1f), 1f)
    }

    /**
     * 封面里最鲜艳的色相，和离它够远的第二个色相（没有就还是第一个）；黑白封面返回 null
     */
    private fun pick(img: BufferedImage): Pair<Color, Color>? {
        val bins = 24
        val wt = DoubleArray(bins)
        val rs = DoubleArray(bins)
        val gs = DoubleArray(bins)
        val bs = DoubleArray(bins)
        val hsb = FloatArray(3)
        val step = max(1, img.width / 48)
        var total = 0.0
        var count = 0
        var y = 0
        while (y < img.height) {
            var x = 0
            while (x < img.width) {
                val argb = img.getRGB(x, y)
                val r = (argb shr 16) and 0xFF
                val g = (argb shr 8) and 0xFF
                val b = argb and 0xFF
                java.awt.Color.RGBtoHSB(r, g, b, hsb)
                count++
                if (hsb[1] > 0.18f && hsb[2] > 0.18f) {
                    val w = (hsb[1] * hsb[1] * hsb[2]).toDouble()
                    val k = (hsb[0] * bins).toInt().coerceIn(0, bins - 1)
                    wt[k] += w
                    rs[k] += r * w
                    gs[k] += g * w
                    bs[k] += b * w
                    total += w
                }
                x += step
            }
            y += step
        }
        if (count == 0 || total / count < 0.012) return null
        var best = 0
        var bestScore = -1.0
        for (k in 0 until bins) {
            val score = wt[k] + 0.5 * (wt[(k + 1) % bins] + wt[(k + bins - 1) % bins])
            if (score > bestScore) {
                bestScore = score
                best = k
            }
        }
        // 第二个颜色：离第一个至少隔 4 格（60°），分量不能太小
        var other = -1
        var otherScore = bestScore * 0.18
        for (k in 0 until bins) {
            val d = Math.abs(k - best).let { if (it > bins / 2) bins - it else it }
            if (d < 4 || wt[k] <= 0.0) continue
            val score = wt[k] + 0.5 * (wt[(k + 1) % bins] + wt[(k + bins - 1) % bins])
            if (score > otherScore) {
                otherScore = score
                other = k
            }
        }
        fun raw(k: Int): Color {
            val w = wt[k].coerceAtLeast(1e-6)
            java.awt.Color.RGBtoHSB(
                (rs[k] / w).toInt().coerceIn(0, 255),
                (gs[k] / w).toInt().coerceIn(0, 255),
                (bs[k] / w).toInt().coerceIn(0, 255),
                hsb,
            )
            val rgb = java.awt.Color.HSBtoRGB(hsb[0], hsb[1].coerceIn(0.54f, 0.85f), hsb[2].coerceIn(0.88f, 1f))
            return Color(((rgb shr 16) and 0xFF) / 255f, ((rgb shr 8) and 0xFF) / 255f, (rgb and 0xFF) / 255f, 1f)
        }
        val first = raw(best)
        return first to (if (other >= 0) raw(other) else first)
    }
}

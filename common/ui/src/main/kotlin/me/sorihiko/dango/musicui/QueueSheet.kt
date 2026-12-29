package me.sorihiko.dango.musicui

import me.sorihiko.dango.i18n.I18n
import me.sorihiko.dango.music.CoverCache
import me.sorihiko.dango.music.MusicPlayer
import me.sorihiko.dango.music.MusicScreen
import me.sorihiko.dango.music.MusicSource
import me.sorihiko.dango.music.NeteaseTrack
import me.sorihiko.dango.party.ListenParty
import me.sorihiko.dango.ui.LayoutBounds
import me.sorihiko.dango.ui.ShapeStyle
import me.sorihiko.dango.ui.Theme
import kotlin.math.max
import kotlin.math.min

/**
 * 播放栏右侧的播放列表按钮弹出的下层面板：从窗口底部往上滑出，
 * 显示当前播放列表 / 歌单；在一起听歌房间里则显示房间的共享播放列表。
 *
 * 面板的点击、滚轮由 [MusicScreen] 优先转给这里，避免点穿到下面的页面。
 */
internal class QueueSheet(private val screen: MusicScreen) {
    private val ui = screen.ui
    private val slide = Spring(300f, 34f)

    var open = false
        private set

    private var scroll = 0
    private var panel = LayoutBounds()
    private var closeRect = LayoutBounds()
    private var coverBtnRect = LayoutBounds()
    private var listRect = LayoutBounds()
    private var rowH = 34f
    private var rows = 0
    private var drawn = 0

    /** 抽屉这一帧占的区域（给 MusicScreen 挡住下面内容的悬停） */
    val panelRect: LayoutBounds get() = panel

    fun toggle() {
        open = !open
        if (open) scroll = 0
    }

    fun close() {
        open = false
    }

    private fun tracks(): List<NeteaseTrack> = if (ListenParty.inRoom) ListenParty.queue else MusicPlayer.queue

    private fun currentIndex(): Int = if (ListenParty.inRoom) ListenParty.current else MusicPlayer.index

    fun draw(win: LayoutBounds, bar: LayoutBounds) {
        val t = slide.tick(if (open) 1f else 0f).coerceIn(0f, 1f)
        if (t < 0.01f) {
            panel = LayoutBounds()
            closeRect = LayoutBounds()
            coverBtnRect = LayoutBounds()
            listRect = LayoutBounds()
            rows = 0
            drawn = 0
            return
        }
        val ctx = ui.ctx
        // 先把底层的文字冲掉，保证抽屉底色完全盖住下层页面的文字
        ui.flushTextNow()
        val items = tracks()
        val cur = currentIndex()
        // 靠右的小面板：有悬浮胶囊时贴在胶囊上方，没有胶囊（主页）时贴在窗口底边上方
        val w = min(412f, max(320f, win.width * 0.44f))
        val h = min(392f, win.height * 0.64f)
        val anchorBottom = if (bar.width > 0f) bar.y - 10f else win.bottom - 16f
        val rawX = if (bar.width > 0f) bar.right - w else win.x + (win.width - w) / 2f
        val x = rawX.coerceIn(win.x + 12f, max(win.x + 12f, win.right - w - 12f))
        val y = anchorBottom - h * t
        val box = LayoutBounds(x, y, w, h)
        panel = box

        ui.beginClip(win)
        ctx.pushOpacity((t * 1.3f).coerceIn(0f, 1f))
        Theme.drawSolidPanel(ctx, box, 16f, Theme.PANEL, Theme.PANEL_SHADOW, Theme.HAIRLINE)
        ui.card(LayoutBounds(box.x + 16f, box.y + 44f, box.width - 32f, 1f), Theme.SEPARATOR, 0f)

        val title = if (ListenParty.inRoom) I18n.text("Listen Together") + " · ${ListenParty.roomCode}" else I18n.text("Now Playing")
        ui.text(title, box.x + 16f, box.y + 13f, 14f, Theme.TEXT_PRIMARY, Theme.FONT_SEMIBOLD)
        val sub = if (ListenParty.inRoom) "共享 · ${items.size} 首 · 房主 ${ListenParty.hostName}"
        else "本地 · ${items.size} 首"
        ui.text(ui.trim(sub, box.width - 150f, 10f, Theme.FONT_REGULAR), box.x + 16f, box.y + 31f, 10f, Theme.TEXT_TERTIARY)

        closeRect = LayoutBounds(box.right - 34f, box.y + 10f, 24f, 24f)
        if (ui.hover(closeRect)) ui.card(closeRect, Theme.CARD_HOVER, 12f)
        ui.icon("✕", closeRect.x + 12f, closeRect.y + 12f, 11f, Theme.TEXT_SECONDARY)

        // 「封面墙」快捷入口：跳转至完整队列页并切入封面墙视图
        val coverLabel = I18n.text("Cover view")
        val coverW = ui.width(coverLabel, 10.5f, Theme.FONT_SEMIBOLD) + 18f
        coverBtnRect = LayoutBounds(closeRect.x - coverW - 8f, box.y + 11f, coverW, 22f)
        ui.card(coverBtnRect, if (ui.hover(coverBtnRect)) Theme.CARD_HOVER else Theme.CARD, 11f)
        ui.text(coverLabel, coverBtnRect.x + 9f, coverBtnRect.y + 6f, 10.5f,
            if (ui.hover(coverBtnRect)) RED else Theme.TEXT_SECONDARY, Theme.FONT_SEMIBOLD)

        val top = box.y + 52f
        val bottom = box.bottom - 10f
        rowH = 32f
        listRect = LayoutBounds(box.x + 8f, top, box.width - 16f, bottom - top)
        rows = max(1, ((bottom - top) / rowH).toInt())
        val maxScroll = max(0, items.size - rows)
        if (scroll > maxScroll) scroll = maxScroll
        if (scroll < 0) scroll = 0

        if (items.isEmpty()) {
            ui.text(
                if (ListenParty.inRoom) "共享播放列表还是空的" else "播放列表还是空的",
                box.x + 16f, top + 6f, 11f, Theme.TEXT_TERTIARY,
            )
            drawn = 0
        } else {
            val end = min(items.size, scroll + rows)
            drawn = end - scroll
            for (i in scroll until end) {
                drawRow(items[i], i, LayoutBounds(listRect.x, top + (i - scroll) * rowH, listRect.width, rowH), i == cur)
            }
        }

        ctx.popOpacity()
        ui.endClip()
    }

    private fun drawRow(track: NeteaseTrack, index: Int, row: LayoutBounds, playing: Boolean) {
        val ctx = ui.ctx
        if (playing) ui.card(row.expand(2f, 1f), Theme.CARD_HOVER, 8f)
        val y = row.y + (row.height - 22f) / 2f
        if (playing) {
            ctx.drawShape(
                LayoutBounds(row.x + 3f, y + 3f, 3f, 16f),
                ShapeStyle(RED, 1.5f),
            )
        }
        ui.text("${index + 1}", row.x + 14f, row.y + 11f, 10f, Theme.TEXT_TERTIARY)
        ui.drawCover(LayoutBounds(row.x + 30f, y, 22f, 22f), CoverCache.track(track), 5f)
        val titleColor = if (playing) RED else Theme.TEXT_PRIMARY
        val textW = row.width - 116f
        ui.text(ui.trim(track.name, textW, 11.5f, Theme.FONT_MEDIUM), row.x + 58f, row.y + 7f, 11.5f, titleColor, Theme.FONT_MEDIUM)
        val subtitle = if (track.source == MusicSource.LOCAL) track.artists.joinToString(" / ") + " · " + I18n.text("Local file")
        else track.artists.joinToString(" / ")
        ui.text(
            ui.trim(subtitle, textW, 9.5f),
            row.x + 58f, row.y + 20f, 9.5f, Theme.TEXT_SECONDARY,
        )
        ui.text(fmtTime(track.durationMs), row.right - 50f, row.y + 10f, 9.5f, Theme.TEXT_SECONDARY)
        if (ListenParty.inRoom && ListenParty.isHost) {
            ui.icon("✕", row.right - 14f, row.y + 16f, 9f, Theme.TEXT_TERTIARY)
        }
    }

    /** 点击：返回 true 表示这次点击属于面板，页面不再处理 */
    fun mouseDown(px: Int, py: Int): Boolean {
        if (!open) return false
        val x = px.toFloat()
        val y = py.toFloat()
        if (coverBtnRect.contains(px, py)) {
            close()
            screen.openCoverQueue()
            return true
        }
        if (closeRect.contains(px, py) || !panel.contains(px, py)) {
            close()
            return true
        }
        val index = rowAt(x, y)
        if (index != null) {
            val removeZone = ListenParty.inRoom && ListenParty.isHost && x >= listRect.right - 26f
            if (removeZone) {
                ListenParty.removeFromQueue(index)
            } else {
                if (ListenParty.inRoom) ListenParty.jumpTo(index) else MusicPlayer.playIndex(index)
                close()
            }
        }
        return true
    }

    fun scroll(delta: Int): Boolean {
        if (!open) return false
        val items = tracks()
        val maxScroll = max(0, items.size - max(1, rows))
        scroll = (scroll + delta).coerceIn(0, maxScroll)
        return true
    }

    private fun rowAt(x: Float, y: Float): Int? {
        if (!listRect.contains(x.toInt(), y.toInt())) return null
        if (rows <= 0) return null
        val slot = ((y - listRect.y) / rowH).toInt()
        if (slot !in 0 until drawn) return null
        val index = scroll + slot
        return if (index in tracks().indices) index else null
    }
}

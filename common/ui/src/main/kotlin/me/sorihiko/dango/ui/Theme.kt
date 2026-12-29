package me.sorihiko.dango.ui

import me.sorihiko.dango.DangoClient
import me.sorihiko.dango.utils.Color

/**
 * 播放器主题：颜色、字体、玻璃/实心面板预设，以及常用绘制辅助。
 * 所有尺寸都是"逻辑像素"，整个菜单会按屏幕大小统一缩放。
 *
 * 颜色与材质来自当前 [palette]（透明液态玻璃 / 不透明深色 / 不透明浅色，见 [Palette]）；
 * 换主题就是换 palette，过渡时由 [mixPalette] 逐帧插值并配合圆扩散动画。
 */
object Theme {
    // ---- 字体 ----
    const val FONT_REGULAR = "Inter-Regular-cut.ttf"
    const val FONT_MEDIUM = "Inter-Medium-cut.ttf"
    const val FONT_SEMIBOLD = "Inter-SemiBold-cut.ttf"
    const val FONT_DISPLAY = "InterDisplay-Bold-cut.ttf"

    /** Inter 的大写字高 / 字号，用于文字垂直居中 */
    private const val CAP_HEIGHT = 0.727f

    // ---- 当前配色 ----

    /** 现在生效的配色；过渡期间每帧都会被替换成插值结果 */
    @Volatile
    var palette: Palette = Palette.CLEAR

    /** 用户选的模式（切换请求时立刻更新，配色随后追上） */
    @Volatile
    var mode: ThemeMode = ThemeMode.CLEAR

    /** 是否使用不透明实心面板（深色 / 浅色为 true，透明模式为 false） */
    val solidPanels: Boolean get() = palette.solidPanels

    // ---- 颜色 ----
    /** 跟随封面时的强调色；null = 用预设配色 */
    @Volatile
    var coverTint: Color? = null

    val TEXT_PRIMARY: Color get() = palette.textPrimary
    val TEXT_SECONDARY: Color get() = palette.textSecondary
    val TEXT_TERTIARY: Color get() = palette.textTertiary

    val ACCENT: Color get() = coverTint ?: palette.accent
    /** 高亮色：进度条、喜欢按钮、选中块描边；跟随封面时一起换 */
    val HIGHLIGHT: Color get() = coverTint ?: palette.highlight

    /** HUD 歌词是否改用强调色（由设置里的开关写入） */
    @Volatile
    var lyricAccent: Boolean = false

    val LYRIC: Color get() = if (lyricAccent) HIGHLIGHT else palette.textPrimary
    val LYRIC_SUB: Color get() = if (lyricAccent) HIGHLIGHT.copy(a = 0.72f) else palette.textTertiary
    val GREEN: Color get() = palette.green
    val SWITCH_OFF: Color get() = palette.switchOff
    val TRACK: Color get() = palette.track

    val CARD: Color get() = palette.card
    val CARD_HOVER: Color get() = palette.cardHover
    val HAIRLINE: Color get() = palette.hairline
    val SEPARATOR: Color get() = palette.separator

    val ICON_DISABLED: Color get() = palette.iconDisabled

    /** 不透明面板底色（抽屉、提示条、取色器、实心 HUD） */
    val PANEL: Color get() = palette.panel

    /** 菜单没有世界时的兜底底色 */
    val BACKDROP: Color get() = palette.backdrop

    /** 窗口后面那一层压暗/提亮的遮罩 */
    val SCRIM: Color get() = palette.scrim

    /** 叠在背景上的"提亮"（深底）或"压暗"（浅底）层 */
    fun overlay(alpha: Float): Color {
        val base = palette.overlayBase
        return Color(base.r, base.g, base.b, alpha)
    }

    // ---- 玻璃材质（透明模式及 SongCard 等使用） ----
    val GLASS_WINDOW: GlassStyle get() = palette.window
    val GLASS_SIDEBAR: GlassStyle get() = palette.sidebar
    val GLASS_MENU: GlassStyle get() = palette.menu

    val GLASS_SELECTION = GlassStyle(
        radius = 12f,
        tint = Color(1f, 1f, 1f, 0.13f),
        maxLuma = 0.48f,
        saturation = 1.5f,
        frost = 0.2f,
        refraction = 10f,
        bevel = 12f,
        dispersion = 0.35f,
        highlight = 1.1f,
    )

    /** 选中块 / 当前播放行的底色 */
    val SELECTION: Color get() = palette.selection

    // ---- 实心面板语义色（深色 / 浅色模式自动切换） ----
    /** 实心播放器窗口四个角的圆角 */
    const val WINDOW_RADIUS = 14f
    /** 当前主题实际生效的窗口圆角（透明玻璃更圆润，实心面板偏紧凑） */
    val windowRadius: Float get() = if (solidPanels) WINDOW_RADIUS else GLASS_WINDOW.radius
    val PANEL_WINDOW: Color get() = palette.panelWindow
    /** 浮在窗口上面的：底部胶囊、小弹窗、菜单、登录框 */
    val PANEL_RAISED: Color get() = palette.panelRaised
    val PANEL_BORDER: Color get() = palette.panelBorder
    val PANEL_SELECTION: Color get() = palette.panelSelection
    val PANEL_SELECTION_BORDER: Color get() = palette.panelSelectionBorder
    val PANEL_SHADOW: ShadowStyle get() = palette.panelShadow
    val DIALOG_SHADOW: ShadowStyle get() = palette.dialogShadow

    // ---- 绘制辅助 ----

    /** 播放器主窗口背景：透明模式走液态玻璃，深色 / 浅色模式走不透明实心面板 */
    fun drawWindow(context: RenderContext, bounds: LayoutBounds) {
        if (solidPanels) {
            drawSolidPanel(context, bounds, WINDOW_RADIUS, PANEL_WINDOW, DIALOG_SHADOW, PANEL_BORDER)
        } else {
            context.drawGlass(bounds, GLASS_WINDOW)
        }
    }

    /**
     * 悬浮面板（底部胶囊、音源菜单、右键菜单、EQ/变速/音质/加歌单弹窗、登录框）：
     * - 透明模式默认走磨砂液态玻璃（传了显式 [fill] 且非默认值时按实心绘制）；
     * - 深色 / 浅色模式走不透明实心面板 + 细边 + 阴影。
     */
    fun drawPanel(
        context: RenderContext, bounds: LayoutBounds, radius: Float, fill: Color? = null,
        shadow: ShadowStyle = PANEL_SHADOW, border: Color = PANEL_BORDER,
    ) {
        if (!solidPanels && fill == null) {
            context.drawGlass(bounds, GLASS_MENU.copy(radius = radius, shadow = shadow))
        } else {
            drawSolidPanel(context, bounds, radius, fill ?: PANEL_RAISED, shadow, border)
        }
    }

    /** 强制绘制不透明实心面板（用于抽屉、弹窗等不能透字的层） */
    fun drawSolidPanel(
        context: RenderContext, bounds: LayoutBounds, radius: Float, fill: Color = PANEL_RAISED,
        shadow: ShadowStyle = PANEL_SHADOW, border: Color = PANEL_BORDER,
    ) {
        if (shadow.size > 0f) context.drawShape(bounds, ShapeStyle(Color.TRANSPARENT, radius, shadow = shadow))
        if (border.a > 0f) context.drawShape(bounds, ShapeStyle(fill, radius, 1f, border))
        else context.drawShape(bounds, ShapeStyle(fill, radius))
    }

    /** 选中的标签 / 行：淡色填充 + 细边（深底叠白、浅底叠黑） */
    fun drawSelection(context: RenderContext, bounds: LayoutBounds, radius: Float) =
        context.drawShape(bounds, ShapeStyle(PANEL_SELECTION, radius, 1f, PANEL_SELECTION_BORDER))

    fun textWidth(text: String, size: Float, fontPath: String): Float =
        DangoClient.gfx.uiTextWidth(text, size, fontPath)

    /** 以 centerY 为视觉中线绘制文字（按大写字高居中） */
    fun drawText(
        context: RenderContext,
        text: String,
        x: Float,
        centerY: Float,
        size: Float,
        fontPath: String,
        color: Color,
    ) {
        context.drawText(
            text,
            x,
            centerY + size * CAP_HEIGHT / 2f,
            FontStyle(fontPath, color, size)
        )
    }

    /** 细 chevron（">"），angle 为顺时针旋转角度 */
    fun drawChevron(context: RenderContext, cx: Float, cy: Float, size: Float, angle: Float, color: Color) {
        val thickness = size * 0.22f
        val length = size * 0.62f
        context.pushTranslate(cx, cy, 0f)
        context.pushRotate(angle, 0f, 0f, 1f)
        context.pushTranslate(length * 0.35f, 0f, 0f)
        for (dir in intArrayOf(-1, 1)) {
            context.pushRotate(45f * dir, 0f, 0f, 1f)
            context.drawShape(
                LayoutBounds(-length + thickness / 2f, -thickness / 2f, length, thickness),
                ShapeStyle(color, thickness / 2f)
            )
            context.popTransform()
        }
        context.popTransform()
        context.popTransform()
        context.popTransform()
    }
}

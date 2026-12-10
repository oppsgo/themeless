package io.github.oppsgo.themeless.demo

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import io.github.oppsgo.android.theme.ThemeManager
import io.github.oppsgo.android.theme.androidx.resolver.AppCompatDayNightResourceResolver
import io.github.oppsgo.android.theme.resolver.DayNightResourceResolver
import io.github.oppsgo.android.theme.resolver.SkinPackageResolver
import io.github.oppsgo.themeless.R
import io.github.oppsgo.themeless.demo.ThemeDemoPage.dayNightMode
import io.github.oppsgo.themeless.demo.ThemeDemoPage.demoThemeMode
import java.io.File

private const val DEMO_TAG = "ThemelessDemo"

/**
 * Demo 共享状态与换肤 apply。
 *
 * [demoThemeMode] / [dayNightMode] 仅表示「设置页已保存」的值（内存镜像 prefs）。
 * 演示页临时切肤不得改写它们，只对本 Activity 做 [ThemeManager.apply]。
 */
object ThemeDemoPage {

    /** 已保存的宿主 DefaultNightMode。 */
    var dayNightMode: Int = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        private set

    /** 已保存的皮肤；仅设置页 persist 时更新。 */
    var demoThemeMode: DemoThemeMode = DemoThemeMode.FOLLOW_SYSTEM
        private set

    fun init() {

    }

    fun restorePersisted(context: Context) {
        dayNightMode = ThemePrefs.loadHostNightMode(context)
        demoThemeMode = ThemePrefs.loadThemeMode(context)
    }

    fun persist(context: Context) {
        ThemePrefs.save(context, demoThemeMode, dayNightMode)
    }

    fun setDefaultNightMode(mode: Int, context: Context? = null) {
        dayNightMode = mode
        context?.let { persist(it) }
    }

    fun getDefaultNightMode() = dayNightMode

    /** 仅在设置页保存皮肤时调用。 */
    fun setDemoThemeMode(mode: DemoThemeMode, context: Context) {
        demoThemeMode = mode
        persist(context)
    }

    fun resolveLocalNightMode(): Int = when (demoThemeMode) {
        DemoThemeMode.LIGHT, DemoThemeMode.CUSTOM, DemoThemeMode.DARK ->
            AppCompatDelegate.MODE_NIGHT_YES

        DemoThemeMode.FOLLOW_SYSTEM -> dayNightMode
    }

    fun resolveFollowNight(context: Context): Boolean = when (dayNightMode) {
        AppCompatDelegate.MODE_NIGHT_YES -> true
        AppCompatDelegate.MODE_NIGHT_NO -> false
        else -> DayNightResourceResolver.isSystemNight(context)
    }

    fun themeModeLabel(context: Context): String = when (demoThemeMode) {
        DemoThemeMode.FOLLOW_SYSTEM -> context.getString(R.string.theme_mode_follow)
        DemoThemeMode.LIGHT -> context.getString(R.string.theme_mode_light)
        DemoThemeMode.DARK -> context.getString(R.string.theme_mode_dark)
        DemoThemeMode.CUSTOM -> context.getString(R.string.theme_mode_custom)
    }
}

enum class DemoThemeMode {
    FOLLOW_SYSTEM,
    LIGHT,
    DARK,
    CUSTOM,
}

internal fun Activity.bindBg(id: Int, color: Int) {
}

internal fun View.bindBg(id: Int, color: Int) {
}

private var restoringDemoTheme = false

internal fun Activity.restoreDemoTheme() {
    if (restoringDemoTheme) return
    restoringDemoTheme = true
    try {
        // 始终按已保存皮肤恢复，不沿用其它页的临时预览
        ThemeDemoPage.restorePersisted(this)
        when (ThemeDemoPage.demoThemeMode) {
            DemoThemeMode.FOLLOW_SYSTEM -> applyThemeResources(persist = false)
            DemoThemeMode.LIGHT -> applyThemeNight(dark = false, persist = false)
            DemoThemeMode.DARK -> applyThemeNight(dark = true, persist = false)
            DemoThemeMode.CUSTOM -> applyCustomTheme(persist = false)
        }
    } finally {
        restoringDemoTheme = false
    }
}

/** @param persist true 仅设置页：写入 prefs；false 只影响当前 Activity。 */
internal fun Activity.applyCustomTheme(persist: Boolean = false) {
    if (persist) {
        ThemeDemoPage.setDemoThemeMode(DemoThemeMode.CUSTOM, this)
    }
    if (syncActivityNightMode(dark = false)) return
    // 叠 AttrBlue：demo_* 字面值 / 蓝资源跟宿主动态主题走
    applyAttrDemoThemeOverlay(blue = true)
    val base = AppCompatDayNightResourceResolver.light(this)
    val mapped = MappedResourceResolver.skyBlue(base)
    val page = mapped.getColor(R.color.skin_page_bg)
    val panel = mapped.getColor(R.color.skin_panel_bg)
    val card = mapped.getColor(R.color.skin_card_bg)
    Log.i(DEMO_TAG, "apply custom page=0x${page.hex()} panel=0x${panel.hex()} persist=$persist")
    ThemeManager.get().apply(this, mapped)
    paintDemoSurfaces("custom", page, panel, card)
}

internal fun Activity.applyThemeNight(dark: Boolean, persist: Boolean = false) {
    if (persist) {
        ThemeDemoPage.setDemoThemeMode(
            if (dark) DemoThemeMode.DARK else DemoThemeMode.LIGHT,
            this,
        )
    }
    if (syncActivityNightMode(dark = dark)) return
    applyAttrDemoThemeOverlay(blue = false)
    val resolver = AppCompatDayNightResourceResolver.of(this, dark)
    val page = resolver.getColor(R.color.skin_page_bg)
    val panel = resolver.getColor(R.color.skin_panel_bg)
    val card = resolver.getColor(R.color.skin_card_bg)
    Log.i(DEMO_TAG, "apply ${if (dark) "dark" else "light"} page=0x${page.hex()} persist=$persist")
    ThemeManager.get().apply(this, resolver)
    paintDemoSurfaces(if (dark) "dark" else "light", page, panel, card)
}

internal fun Activity.applyThemeResources(persist: Boolean = false) {
    if (persist) {
        ThemeDemoPage.setDemoThemeMode(DemoThemeMode.FOLLOW_SYSTEM, this)
    }
    if (syncActivityNightMode(dark = null)) return
    applyAttrDemoThemeOverlay(blue = false)
    val night = ThemeDemoPage.resolveFollowNight(this)
    val resolver = AppCompatDayNightResourceResolver.of(this, night)
    val page = resolver.getColor(R.color.skin_page_bg)
    val panel = resolver.getColor(R.color.skin_panel_bg)
    val card = resolver.getColor(R.color.skin_card_bg)
    Log.i(DEMO_TAG, "apply follow night=$night page=0x${page.hex()} persist=$persist")
    ThemeManager.get().apply(this, resolver)
    paintDemoSurfaces("follow", page, panel, card)
}

/** 皮肤包 APK 在 assets 里的路径；运行时复制到 filesDir 再按路径加载。 */
private const val SKIN_PACK_ASSET = "skin/themeless-skin-purple.apk"

/**
 * 外部皮肤包（紫晶）：APK 与宿主同名的 skin_* 资源整体覆盖，含嵌套引用的 selector / vector。
 * 与顶部其它按钮一样只做临时预览，不写 prefs。
 */
/**
 * 紫晶皮肤包 + [Theme.Skin]。
 * @param dark true 时用隔离 night Configuration，皮肤包走 values-night。
 */
internal fun Activity.applySkinPackageTheme(dark: Boolean = false) {
    if (syncActivityNightMode(dark = dark)) return
    // 宿主 Theme 先回到默认 demo_*；?attr 优先走皮肤包 Theme.Skin
    applyAttrDemoThemeOverlay(blue = false)
    val isolated = DayNightResourceResolver.isolated(this, dark)
    val delegate = AppCompatDayNightResourceResolver.of(this, dark)
    val resolver = extractSkinPackage()?.let { apk ->
        SkinPackageResolver.load(
            "skin-purple",
            delegate,
            isolated,
            apk.absolutePath,
            SKIN_THEME_NAME,
        )
    }
    if (resolver == null) {
        Log.w(DEMO_TAG, "skin package load failed: $SKIN_PACK_ASSET")
        Toast.makeText(this, R.string.theme_demo_skin_pack_missing, Toast.LENGTH_SHORT).show()
        return
    }
    val page = resolver.getColor(R.color.skin_page_bg)
    val panel = resolver.getColor(R.color.skin_panel_bg)
    val card = resolver.getColor(R.color.skin_card_bg)
    Log.i(
        DEMO_TAG,
        "apply skin-pack theme=$SKIN_THEME_NAME dark=$dark page=0x${page.hex()} panel=0x${panel.hex()}",
    )
    ThemeManager.get().apply(this, resolver)
    paintDemoSurfaces(if (dark) "skin-pack-dark" else "skin-pack", page, panel, card)
}

/** 皮肤包里的主题 style 名，与 skin/purple/.../themes.xml 一致。 */
private const val SKIN_THEME_NAME = "Theme.Skin"

/**
 * 动态叠 / 收回 Attr Demo 主题：晴空蓝用 [R.style.Theme_Themeless_AttrBlue]，
 * 其它模式 force 回 [R.style.Theme_Themeless] 里的 demo_* 默认值。
 */
private fun Activity.applyAttrDemoThemeOverlay(blue: Boolean) {
    theme.applyStyle(
        if (blue) R.style.Theme_Themeless_AttrBlue else R.style.Theme_Themeless,
        true,
    )
}

/**
 * 把 assets 里的皮肤包复制到可读路径。
 * 每次覆盖写入：debug 重装 / 热更 assets 后不能复用旧文件，否则会缺 Theme.Skin 与新资源。
 */
private fun Context.extractSkinPackage(): File? {
    val out = File(filesDir, SKIN_PACK_ASSET)
    return try {
        out.parentFile?.mkdirs()
        assets.open(SKIN_PACK_ASSET).use { input ->
            out.outputStream().use { output -> input.copyTo(output) }
        }
        out
    } catch (e: Exception) {
        Log.w(DEMO_TAG, "extract skin package failed", e)
        out.delete()
        null
    }
}

internal fun Activity.applyHostNightMode(mode: Int) {
    ThemeDemoPage.setDefaultNightMode(mode, this)
    if (AppCompatDelegate.getDefaultNightMode() != mode) {
        AppCompatDelegate.setDefaultNightMode(mode)
    }
    if (ThemeDemoPage.demoThemeMode == DemoThemeMode.FOLLOW_SYSTEM) {
        restoreDemoTheme()
    } else if (this is AppCompatActivity) {
        syncActivityNightMode(
            dark = when (ThemeDemoPage.demoThemeMode) {
                DemoThemeMode.DARK -> true
                DemoThemeMode.LIGHT, DemoThemeMode.CUSTOM -> false
                DemoThemeMode.FOLLOW_SYSTEM -> null
            },
        )
    }
}

private fun Activity.syncActivityNightMode(dark: Boolean?): Boolean {
    if (this !is AppCompatActivity) return false
    if (dark == null) {
        val mode = ThemeDemoPage.getDefaultNightMode()
        if (delegate.localNightMode != mode) {
            delegate.localNightMode = mode
        }
        // Demo Activity 声明了 configChanges=uiMode，改 localNightMode 不会重建，
        // 不能再靠「return true 跳过 apply、等 onCreate」；必须继续走 ThemeManager.apply。
        return false
    }
    val mode = delegate.localNightMode
    if (mode != AppCompatDelegate.MODE_NIGHT_YES && mode == AppCompatDelegate.MODE_NIGHT_NO) {
        delegate.localNightMode = AppCompatDelegate.MODE_NIGHT_YES
    }
    return false
}

private fun Activity.paintDemoSurfaces(label: String, page: Int, panel: Int, card: Int) {
    syncStatusBarIconAppearance()
    findViewById<TextView>(R.id.mainSubtitle)?.text =
        getString(R.string.main_shell_subtitle_format, ThemeDemoPage.themeModeLabel(this))
    findViewById<TextView>(R.id.themeTitle)?.text =
        getString(R.string.theme_demo_title_format, label)
}

internal fun Activity.refreshChromeTextColors() {
}

private fun Int.hex(): String = Integer.toHexString(this)

class ThemeLayerDialogFragment : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val message = requireArguments().getInt(ARG_MESSAGE)
        val content = requireActivity().layoutInflater.inflate(R.layout.dialog_theme_layer, null)
        content.findViewById<TextView>(R.id.themeDialogMessage).setText(message)
        content.findViewById<Button>(R.id.btnThemeDialogAgain).setOnClickListener {
            show(parentFragmentManager, R.string.theme_demo_dialog_nested_message)
        }
        return AlertDialog.Builder(requireContext())
            .setView(content)
            .create()
    }

    companion object {
        private const val ARG_MESSAGE = "message"

        fun show(manager: FragmentManager, @StringRes message: Int) {
            ThemeLayerDialogFragment().apply {
                arguments = Bundle().apply { putInt(ARG_MESSAGE, message) }
            }.show(manager, "theme-layer-${System.nanoTime()}")
        }
    }
}

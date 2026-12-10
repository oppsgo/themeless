package io.github.oppsgo.themeless.demo

import android.content.res.Configuration
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import io.github.oppsgo.android.theme.ThemeManager
import io.github.oppsgo.android.theme.binding.ImageViewBinding
import io.github.oppsgo.android.theme.binding.TextViewBinding
import io.github.oppsgo.android.theme.resource.ColorRef
import io.github.oppsgo.android.theme.resource.DrawableRef
import io.github.oppsgo.android.theme.resource.ResourceRef
import io.github.oppsgo.themeless.R

/**
 * 独立页验证 `?attr` 跟肤重解析。
 * 一级：有亮暗成套的皮肤（宿主默认 / 紫晶包）；二级：亮色 / 暗色。
 * 晴空蓝无 values-night，不放在本页。
 */
class AttrThemeDemoActivity : AppCompatActivity() {

    /** false = 宿主默认 Theme；true = 紫晶 Theme.Skin */
    private var useSkinPack = false

    private var dark = false

    init {
        ThemeDemoPage.init()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeManager.get().install(this, delegate as? LayoutInflater.Factory2)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_attr_theme_demo)
        setupImmersiveTitleBar()
        ThemeManager.get().setRefreshOnInflate(this, true)

        findViewById<Button>(R.id.btnAttrSkinHost).setOnClickListener {
            useSkinPack = false
            applySelection()
        }
        findViewById<Button>(R.id.btnAttrSkinPack).setOnClickListener {
            useSkinPack = true
            applySelection()
        }
        findViewById<Button>(R.id.btnAttrLight).setOnClickListener {
            dark = false
            applySelection()
        }
        findViewById<Button>(R.id.btnAttrDark).setOnClickListener {
            dark = true
            applySelection()
        }

        bindCodeAttrDemos()
        applySelection()
    }

    private fun bindCodeAttrDemos() {
        val codeBound = findViewById<TextView>(R.id.demoAttrCodeBound)
        val textBinding = ThemeManager.get().of(codeBound, TextViewBinding::class.java)
        // 底是 demo_bg_drawable（强调色块），字用 demo_button_text（白/浅色）才看得清
        textBinding.setBackgroundAttr(R.attr.demo_bg_drawable)
        textBinding.setTextColor(ColorRef.of(ResourceRef.ID_NULL, R.attr.demo_button_text))

        val codeIcon = findViewById<ImageView>(R.id.demoAttrCodeIcon)
        val imageBinding = ThemeManager.get().of(codeIcon, ImageViewBinding::class.java)
        imageBinding.setImage(DrawableRef.of(ResourceRef.ID_NULL, R.attr.demo_icon))
        imageBinding.setImageTint(ColorRef.of(ResourceRef.ID_NULL, R.attr.demo_tint))
    }

    private fun applySelection() {
        if (useSkinPack) {
            applySkinPackageTheme(dark = dark)
        } else {
            applyThemeNight(dark = dark)
        }
        findViewById<TextView>(R.id.attrThemeSubtitle).text = selectionLabel()
        syncChipSelection()
    }

    /** 选中：实心强调色；未选：描边底，避免看不出当前项。 */
    private fun syncChipSelection() {
        paintChip(findViewById(R.id.btnAttrSkinHost), selected = !useSkinPack)
        paintChip(findViewById(R.id.btnAttrSkinPack), selected = useSkinPack)
        paintChip(findViewById(R.id.btnAttrLight), selected = !dark)
        paintChip(findViewById(R.id.btnAttrDark), selected = dark)
    }

    private fun paintChip(button: Button, selected: Boolean) {
        button.isSelected = selected
        val density = resources.displayMetrics.density
        val radius = 8f * density
        val stroke = (1.5f * density).toInt().coerceAtLeast(1)
        val bg = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radius
            if (selected) {
                setColor(resolveChipColor(R.color.skin_button_bg))
            } else {
                setColor(resolveChipColor(R.color.skin_panel_bg))
                setStroke(stroke, resolveChipColor(R.color.skin_accent))
            }
        }
        button.background = bg
        button.setTextColor(
            resolveChipColor(
                if (selected) R.color.skin_button_text else R.color.skin_text_primary,
            ),
        )
    }

    private fun resolveChipColor(colorRes: Int): Int {
        val resolver = ThemeManager.get().getResolver(this)
        return resolver?.getColor(colorRes) ?: @Suppress("DEPRECATION") resources.getColor(colorRes)
    }

    private fun selectionLabel(): String {
        val skin = getString(
            if (useSkinPack) R.string.theme_demo_skin_pack else R.string.attr_theme_skin_host,
        )
        val dayNight = getString(
            if (dark) R.string.theme_demo_dark else R.string.theme_demo_light,
        )
        return getString(R.string.attr_theme_demo_selection_format, skin, dayNight)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        applySelection()
    }
}

package io.github.oppsgo.themeless.demo

import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewStub
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import io.github.oppsgo.android.theme.ThemeManager
import io.github.oppsgo.themeless.R

/**
 * 回归：带 [android:theme] 的 ViewStub 经 ThemeDelegate 创建时不应再因 Context 为 null 崩溃。
 * API &lt; 26 上旧实现会崩；修好后点下方按钮应成功 inflate。
 *
 * 本页本身不在 setContentView 里放危险 ViewStub，避免修前一进页就崩、看不到说明。
 */
class ViewStubThemeCrashActivity : AppCompatActivity() {

    init {
        ThemeDemoPage.init()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeManager.get().install(this, delegate as? LayoutInflater.Factory2)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_viewstub_theme_crash)
        setupImmersiveTitleBar()
        ThemeManager.get().setRefreshOnInflate(this, true)

        val status = findViewById<TextView>(R.id.viewStubCrashStatus)
        status.text = buildStatusHint()

        findViewById<Button>(R.id.btnInflateViewStubTheme).setOnClickListener {
            inflateDecorMimic(expandStub = false)
        }
        findViewById<Button>(R.id.btnInflateViewStubThemeAndExpand).setOnClickListener {
            inflateDecorMimic(expandStub = true)
        }

        restoreDemoTheme()
    }

    private fun inflateDecorMimic(expandStub: Boolean) {
        val container = findViewById<FrameLayout>(R.id.viewStubCrashContainer)
        val status = findViewById<TextView>(R.id.viewStubCrashStatus)
        container.removeAllViews()
        // 必须用本 Activity 的 inflater，才会进已 install 的 ThemeDelegate Factory2。
        layoutInflater.inflate(R.layout.layout_viewstub_theme_decor_mimic, container, true)
        if (expandStub) {
            container.findViewById<ViewStub>(R.id.viewStubThemeCrash)?.inflate()
        }
        status.text = getString(
            R.string.viewstub_theme_crash_ok_format,
            Build.VERSION.SDK_INT,
        )
    }

    private fun buildStatusHint(): CharSequence {
        val api = Build.VERSION.SDK_INT
        return if (api < Build.VERSION_CODES.O) {
            getString(R.string.viewstub_theme_crash_hint_crash_format, api)
        } else {
            getString(R.string.viewstub_theme_crash_hint_safe_format, api)
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (ThemeDemoPage.demoThemeMode == DemoThemeMode.FOLLOW_SYSTEM) {
            restoreDemoTheme()
        }
    }
}

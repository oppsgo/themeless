package io.github.oppsgo.android.theme;

import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;

import androidx.annotation.AnyRes;
import androidx.annotation.AttrRes;
import androidx.annotation.ColorRes;
import androidx.annotation.DimenRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * 解析当前主题下的 color / drawable / dimen。
 * 亮暗、字号都是不同实现，框架不枚举模式。
 */
public interface ResourceResolver {

    int getColor(@ColorRes int id);

    @Nullable
    ColorStateList getColorStateList(@ColorRes int id);

    /**
     * 以 Drawable 形式加载资源；实现需要支持 drawable 及 color（含 ColorStateList）资源。
     */
    @Nullable
    Drawable getDrawable(@AnyRes int id);

    /**
     * 精确像素值（含小数）。{@code sp} 会乘 {@code fontScale}，适合 {@code setTextSize}。
     */
    float getDimension(@DimenRes int id);

    /**
     * 四舍五入到像素，非 0 至少为 1。适合 padding、宽高。
     */
    int getDimensionPixelSize(@DimenRes int id);

    Resources getResources();

    /**
     * 当前主题（宿主资源 id 空间）。返回 null 表示没有主题，带 attr 的引用回退按 bind 时的资源 id 取值。
     * 解析 {@code ?attr} 请用 {@link #resolveAttribute}，实现类可在那里接入自己的主题（如皮肤包主题）。
     */
    @Nullable
    Resources.Theme getTheme();

    /**
     * 解析 {@code ?attr}，结果写入 {@code out}，{@code out.resourceId} 须是宿主资源 id
     * （或 {@code 0}，表示主题里直接写的值，如颜色）。默认用 {@link #getTheme()} 解析。
     *
     * @return 解析成功返回 true；没有主题或主题里没定义该 attr 返回 false
     */
    default boolean resolveAttribute(@AttrRes int attrId, @NonNull TypedValue out) {
        Resources.Theme theme = getTheme();
        return theme != null && theme.resolveAttribute(attrId, out, true);
    }

    @NonNull
    ThemeViewCompat getViewCompat();

    /**
     * 区分主题的标记。同一套主题返回相等的字符串。
     * 没有稳定标记时返回 null。
     */
    String getThemeId();
}

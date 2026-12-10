package io.github.oppsgo.android.theme.resource;

import android.content.res.ColorStateList;

import androidx.annotation.AnyRes;
import androidx.annotation.AttrRes;
import androidx.annotation.ColorInt;
import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import io.github.oppsgo.android.theme.ResourceResolver;

/**
 * 颜色状态列表引用，对应 selector，以及 {@code setTextColor(ColorStateList)}。
 */
public class ColorStateListRef extends ResourceRef<ColorStateList> {

    protected ColorStateListRef(
            @ColorRes int resourceId,
            @AttrRes int attrId,
            @Nullable ResourceProvider<ColorStateList> provider
    ) {
        super(resourceId, attrId, provider);
    }

    @NonNull
    public static ColorStateListRef of(@ColorRes int resourceId) {
        return new ColorStateListRef(resourceId, ID_NULL, null);
    }

    /**
     * 带 attr id：换主题时先按主题解析 {@code attrId}，解析不到再用 {@code resourceId}。
     * 主题里直接写了颜色值时 {@code resourceId} 为 {@link #ID_NULL}，取值为单色 {@link ColorStateList}。
     */
    @NonNull
    public static ColorStateListRef of(@ColorRes int resourceId, @AttrRes int attrId) {
        return new ColorStateListRef(resourceId, attrId, null);
    }

    @NonNull
    public static ColorStateListRef of(
            @ColorRes int resourceId,
            @NonNull ResourceProvider<ColorStateList> provider
    ) {
        return new ColorStateListRef(resourceId, ID_NULL, provider);
    }

    @NonNull
    public static ColorStateListRef of(@NonNull ResourceProvider<ColorStateList> provider) {
        return new ColorStateListRef(ID_NULL, ID_NULL, provider);
    }

    /**
     * 用状态表 + 各态颜色拼 {@link ColorStateList}。
     * {@code states.length} 须等于 {@code colors.length}；换肤时再分别 provide。
     * 传入 {@link ColorRef}，或自定义 {@link ResourceProvider}（例如对 CSL 取 default）。
     * 任一颜色取不到值时整体视为取不到值。
     */
    @NonNull
    @SafeVarargs
    public static ColorStateListRef fromColors(
            @NonNull int[][] states,
            @NonNull ResourceProvider<Integer>... colors
    ) {
        if (states.length != colors.length) {
            throw new IllegalArgumentException("states.length (" + states.length + ") != colors.length (" + colors.length + ")");
        }
        return of(resolver -> {
            int[] resolved = new int[colors.length];
            for (int i = 0; i < colors.length; i++) {
                ResourceValue<Integer> c = colors[i].provide(resolver);
                if (!c.hasValue()) return ResourceValue.empty();
                resolved[i] = c.require();
            }
            return ResourceValue.of(new ColorStateList(states, resolved));
        });
    }

    @Nullable
    @Override
    protected ColorStateList loadColorLiteral(@ColorInt int color) {
        return ColorStateList.valueOf(color);
    }

    @Nullable
    @Override
    protected ColorStateList load(@NonNull ResourceResolver resolver, @AnyRes int resourceId) {
        return resolver.getColorStateList(resourceId);
    }
}

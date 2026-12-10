package io.github.oppsgo.android.theme.resource;

import androidx.annotation.AnyRes;
import androidx.annotation.AttrRes;
import androidx.annotation.ColorInt;
import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import io.github.oppsgo.android.theme.ResourceResolver;

/**
 * 纯色引用，对应 {@code setTextColor(int)}、{@code setBackgroundColor}。
 */
public class ColorRef extends ResourceRef<Integer> {

    protected ColorRef(
            @ColorRes int resourceId,
            @AttrRes int attrId,
            @Nullable ResourceProvider<Integer> provider
    ) {
        super(resourceId, attrId, provider);
    }

    @NonNull
    public static ColorRef of(@ColorRes int resourceId) {
        return new ColorRef(resourceId, ID_NULL, null);
    }

    /**
     * 带 attr id：换主题时先按主题解析 {@code attrId}，解析不到再用 {@code resourceId}。
     * 主题里直接写了颜色值时 {@code resourceId} 为 {@link #ID_NULL}，取值即该颜色字面值。
     */
    @NonNull
    public static ColorRef of(@ColorRes int resourceId, @AttrRes int attrId) {
        return new ColorRef(resourceId, attrId, null);
    }

    @NonNull
    public static ColorRef of(@ColorRes int resourceId, @NonNull ResourceProvider<Integer> provider) {
        return new ColorRef(resourceId, ID_NULL, provider);
    }

    @NonNull
    public static ColorRef of(@NonNull ResourceProvider<Integer> provider) {
        return new ColorRef(ID_NULL, ID_NULL, provider);
    }

    @NonNull
    @Override
    public ResourceValue<Integer> provide(@NonNull ResourceResolver resolver) {
        ResourceValue<Integer> provide = super.provide(resolver);
        return provide.hasValue() ? provide : ResourceValue.empty();
    }

    @ColorInt
    @Nullable
    @Override
    protected Integer loadColorLiteral(@ColorInt int color) {
        return color;
    }

    @ColorInt
    @Override
    protected Integer load(@NonNull ResourceResolver resolver, @AnyRes int resourceId) {
        return resolver.getColor(resourceId);
    }
}

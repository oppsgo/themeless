package io.github.oppsgo.android.theme.resource;

import android.content.res.Resources;
import android.util.TypedValue;

import androidx.annotation.AnyRes;
import androidx.annotation.AttrRes;
import androidx.annotation.ColorInt;
import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import io.github.oppsgo.android.theme.ResourceResolver;

/**
 * 绑在 View 上的资源引用。记下资源 id（及可选的 attr id），主题变化时再取出具体值。
 * 不可变：构造后 id 不再改变，可安全共享。
 * <p>
 * 取值顺序：自定义 {@link ResourceProvider} → 按 Resolver 主题解析 {@link #getAttrId() attr id}
 * → 回退 {@link #getResourceId() 资源 id}。统一经 {@link #provide} 产出 {@link ResourceValue}。
 */
public abstract class ResourceRef<T> implements ResourceProvider<T> {

    /**
     * 无效资源 id（值为 {@code 0}）。
     * 语义同系统 {@code Resources.ID_NULL}，自建常量以避免 API 29+ 告警。
     */
    public static final int ID_NULL = 0;

    @AnyRes
    private final int resourceId;

    /**
     * 布局或代码里写的 {@code ?attr/xxx} 的 attr id；没有则为 {@link #ID_NULL}。
     */
    @AttrRes
    private final int attrId;

    @Nullable
    private final ResourceProvider<T> provider;

    protected ResourceRef(@AnyRes int resourceId, @AttrRes int attrId, @Nullable ResourceProvider<T> provider) {
        this.resourceId = resourceId;
        this.attrId = attrId;
        this.provider = provider;
    }

    /**
     * 资源既可以是颜色也可以是图片时（如 {@code background}），靠 {@link TypedValue} 的类型区分。
     * 不缓存：只在 bind / setXxx 时调用，直接读当前资源表可避免外挂 APK 换肤时串台。
     */
    @Nullable
    public static ResourceRef<?> fromColorOrDrawable(@NonNull Resources resources, @AnyRes int resourceId) {
        return fromColorOrDrawable(resources, resourceId, ID_NULL);
    }

    /**
     * 同 {@link #fromColorOrDrawable(Resources, int)}，另记 attr id。
     * 只有 attr id、没有资源 id 时（主题里直接写了 {@code #颜色}），按纯色处理。
     */
    @Nullable
    public static ResourceRef<?> fromColorOrDrawable(
            @NonNull Resources resources,
            @AnyRes int resourceId,
            @AttrRes int attrId
    ) {
        if (resourceId == ID_NULL) {
            return attrId == ID_NULL ? null : ColorRef.of(ID_NULL, attrId);
        }
        return isColor(resources, resourceId)
                ? ColorRef.of(resourceId, attrId)
                : DrawableRef.of(resourceId, attrId);
    }

    /**
     * 资源既可以是纯色也可以是 selector 时（如各种 tint / textColor），按类型选 {@link ColorRef} 或 {@link ColorStateListRef}。
     */
    @Nullable
    public static ResourceRef<?> fromColor(@NonNull Resources resources, @ColorRes int resourceId) {
        return fromColor(resources, resourceId, ID_NULL);
    }

    /**
     * 同 {@link #fromColor(Resources, int)}，另记 attr id。
     * 只有 attr id、没有资源 id 时（主题里直接写了 {@code #颜色}），按纯色处理。
     */
    @Nullable
    public static ResourceRef<?> fromColor(
            @NonNull Resources resources,
            @ColorRes int resourceId,
            @AttrRes int attrId
    ) {
        if (resourceId == ID_NULL) {
            return attrId == ID_NULL ? null : ColorRef.of(ID_NULL, attrId);
        }
        return isColor(resources, resourceId)
                ? ColorRef.of(resourceId, attrId)
                : ColorStateListRef.of(resourceId, attrId);
    }

    private static boolean isColor(@NonNull Resources resources, @AnyRes int resourceId) {
        try {
            TypedValue value = new TypedValue();
            resources.getValue(resourceId, value, true);
            return isColorType(value.type);
        } catch (Resources.NotFoundException ignored) {
            return false;
        }
    }

    /**
     * {@link TypedValue#type} 是否为颜色字面值（{@code #RGB} / {@code #ARGB} 等）。
     */
    public static boolean isColorType(int type) {
        return type >= TypedValue.TYPE_FIRST_COLOR_INT && type <= TypedValue.TYPE_LAST_COLOR_INT;
    }

    @AnyRes
    public int getResourceId() {
        return resourceId;
    }

    /**
     * {@code ?attr/xxx} 的 attr id；没有则为 {@link #ID_NULL}。
     * 换主题时用新 Resolver 的主题重新解析，解析不到再回退 {@link #getResourceId()}。
     */
    @AttrRes
    public int getAttrId() {
        return attrId;
    }

    public boolean hasProvider() {
        return provider != null;
    }

    /**
     * 没有资源 id、没有 attr id，也没有自定义 {@link ResourceProvider}，刷新时跳过。
     */
    public boolean isUnspecified() {
        return resourceId == ID_NULL && attrId == ID_NULL && provider == null;
    }

    /**
     * 取值结果，用 {@link ResourceValue} 区分「显式 null」与「取不到值」：
     * <ul>
     *   <li>自定义 {@link ResourceProvider} 优先，其结果原样透传——
     *       {@link ResourceValue#of(Object) of(null)} 即「就是要设置成 null」；</li>
     *   <li>有 attr id 且能按 Resolver 主题解析出值时，用解析结果；</li>
     *   <li>否则按资源 id 调 {@link #load}；没有 id 或解析不到（如皮肤包缺该资源），
     *       返回 {@link ResourceValue#empty() empty()}，调用方跳过写入。</li>
     * </ul>
     */
    @NonNull
    @Override
    public ResourceValue<T> provide(@NonNull ResourceResolver resolver) {
        if (provider != null) {
            ResourceValue<T> value = provider.provide(resolver);
            // provider 违约返回 null 包装时按「取不到值」处理，不当作显式 null 写进 View。
            if (value == null) {
                return ResourceValue.empty();
            }
            return value;
        }
        T attrValue = loadAttr(resolver);
        if (attrValue != null) {
            return ResourceValue.of(attrValue);
        }
        if (resourceId == ID_NULL) {
            return ResourceValue.empty();
        }
        T value = load(resolver, resourceId);
        if (value == null) {
            return ResourceValue.empty();
        }
        return ResourceValue.of(value);
    }

    /**
     * 按 Resolver 主题解析 attr id；没有 attr、Resolver 无主题或解析不到时返回 null（回退资源 id）。
     */
    @Nullable
    private T loadAttr(@NonNull ResourceResolver resolver) {
        if (attrId == ID_NULL) {
            return null;
        }
        TypedValue tv = new TypedValue();
        if (!resolver.resolveAttribute(attrId, tv)) {
            return null;
        }
        if (tv.resourceId != ID_NULL) {
            // attr 指向资源：转成资源 id，走 load（皮肤包等 Resolver 的按名映射照常生效）
            return load(resolver, tv.resourceId);
        }
        if (isColorType(tv.type)) {
            // attr 在主题里直接写了颜色值（如 #FFFFFF），没有资源 id
            return loadColorLiteral(tv.data);
        }
        return null;
    }

    /**
     * attr 直接写了颜色值（没有资源 id）时，把颜色转成本类型的值。默认不支持，返回 null 即回退资源 id。
     */
    @Nullable
    protected T loadColorLiteral(@ColorInt int color) {
        return null;
    }

    @Nullable
    protected abstract T load(@NonNull ResourceResolver resolver, @AnyRes int resourceId);
}

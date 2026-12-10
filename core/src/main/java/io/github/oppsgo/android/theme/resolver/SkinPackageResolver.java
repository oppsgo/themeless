package io.github.oppsgo.android.theme.resolver;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.AssetManager;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.SparseIntArray;
import android.util.TypedValue;

import androidx.annotation.AnyRes;
import androidx.annotation.AttrRes;
import androidx.annotation.ColorRes;
import androidx.annotation.DimenRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.IOException;
import java.lang.reflect.Method;

import io.github.oppsgo.android.theme.ResourceResolver;
import io.github.oppsgo.android.theme.ThemeViewCompat;
import io.github.oppsgo.android.theme.resource.ResourceRef;

/**
 * 外部皮肤包：宿主资源按「同名同类型」映射到皮肤 APK 里的资源，皮肤包没有的回退 {@code delegate}。
 * <p>
 * 皮肤包是一个只带 res 的 APK，applicationId 即资源包名。从皮肤包 Resources 加载
 * selector / vector 时，其内部引用的 {@code @color/xxx} 也在皮肤包内闭环解析，
 * 不需要像 id 重映射那样逐层嵌套资源。
 * <p>
 * 用 {@link #load} 构造；实例持有皮肤 Resources，换肤时整体替换即可。
 */
public class SkinPackageResolver implements ResourceResolver {

    private final ResourceResolver delegate;
    private final Resources skinResources;
    private final String skinPackage;

    private final String themeId;

    /**
     * 皮肤包里的主题（由 {@code skinThemeName} 指定的 style 建出）；没有则为 null，
     * {@code ?attr} 只按 delegate 的主题解析。
     */
    @Nullable
    private final Resources.Theme skinTheme;

    /**
     * 宿主 id → 皮肤 id 的缓存；{@link ResourceRef#ID_NULL} 表示皮肤包没有该资源，回退 delegate。
     * attr 也走这里（type 为 {@code attr}）。
     */
    private final SparseIntArray idCache = new SparseIntArray();

    /**
     * 皮肤 id → 宿主 id 的缓存；{@link ResourceRef#ID_NULL} 表示宿主没有同名资源。
     */
    private final SparseIntArray hostIdCache = new SparseIntArray();

    public SkinPackageResolver(
            @NonNull ResourceResolver delegate,
            @NonNull Resources skinResources,
            @NonNull String skinPackage
    ) {
        this("", delegate, skinResources, skinPackage);
    }

    public SkinPackageResolver(String themeId, ResourceResolver delegate, Resources skinResources, String skinPackage) {
        this(themeId, delegate, skinResources, skinPackage, null);
    }

    /**
     * @param skinThemeName 皮肤包里的主题 style 名（如 {@code "Theme.Skin"}）；为 null 或皮肤包里找不到时，
     *                      {@code ?attr} 只按 delegate 的主题解析。
     */
    public SkinPackageResolver(
            @NonNull String themeId,
            @NonNull ResourceResolver delegate,
            @NonNull Resources skinResources,
            @NonNull String skinPackage,
            @Nullable String skinThemeName
    ) {
        this.delegate = delegate;
        this.skinResources = skinResources;
        this.skinPackage = skinPackage;
        this.themeId = themeId;
        this.skinTheme = createSkinTheme(skinResources, skinPackage, skinThemeName);
    }

    @SuppressLint("DiscouragedApi") // style 名由调用方约定，只能按名查
    @Nullable
    private static Resources.Theme createSkinTheme(
            @NonNull Resources skinResources,
            @NonNull String skinPackage,
            @Nullable String skinThemeName
    ) {
        if (skinThemeName == null || skinThemeName.isEmpty()) {
            return null;
        }
        int styleId = skinResources.getIdentifier(skinThemeName, "style", skinPackage);
        if (styleId == ResourceRef.ID_NULL) {
            return null;
        }
        Resources.Theme theme = skinResources.newTheme();
        theme.applyStyle(styleId, true);
        return theme;
    }

    /**
     * 读皮肤 APK 建 Resolver；apk 不存在或解析失败返回 {@code null}（由调用方降级/提示）。
     * {@link #getThemeId()} 为空字符串。
     */
    @Nullable
    public static SkinPackageResolver load(
            @NonNull ResourceResolver delegate,
            @NonNull Context context,
            @NonNull String apkPath
    ) {
        return load("", delegate, context, apkPath, null);
    }

    /**
     * 同 {@link #load(ResourceResolver, Context, String)}，{@code themeId} 写入 {@link #getThemeId()}。
     */
    @Nullable
    public static SkinPackageResolver load(
            @NonNull String themeId,
            @NonNull ResourceResolver delegate,
            @NonNull Context context,
            @NonNull String apkPath
    ) {
        return load(themeId, delegate, context, apkPath, null);
    }

    /**
     * 同 {@link #load(String, ResourceResolver, Context, String)}，另指定皮肤包里的主题 style 名。
     * 皮肤主题里定义了的 {@code ?attr} 优先按它解析，没定义的回退 delegate 的主题。
     * <p>
     * 皮肤包要声明与宿主同名的 attr（{@code <attr name="xxx" />}），并提供该 style。
     * {@code context} 的 Configuration 决定皮肤包 Resources 选 values 还是 values-night。
     */
    @Nullable
    public static SkinPackageResolver load(
            @NonNull String themeId,
            @NonNull ResourceResolver delegate,
            @NonNull Context context,
            @NonNull String apkPath,
            @Nullable String skinThemeName
    ) {
        PackageInfo info = getPackageArchiveInfo(context.getPackageManager(), apkPath);
        if (info == null) {
            return null;
        }
        try {
            AssetManager assets = AssetManager.class.getDeclaredConstructor().newInstance();
            // 公开 SDK 里没有 addAssetPath，IDE 解析不了这个反射方法名。
            @SuppressWarnings("JavaReflectionMemberAccess")
            Method addAssetPath = AssetManager.class.getMethod("addAssetPath", String.class);
            Object cookie = addAssetPath.invoke(assets, apkPath);
            // 返回 0 表示路径没进 AssetManager（如 apk 损坏）。此时 skin Resources 照样能建，
            // 但 getIdentifier 全部落空、静默回退宿主主题——按「解析失败」处理。
            if (!(cookie instanceof Integer) || (Integer) cookie == 0) {
                return null;
            }
            Resources skin = createSkinResources(assets, context.getResources());
            return new SkinPackageResolver(themeId, delegate, skin, info.packageName, skinThemeName);
        } catch (Exception e) {
            // minSdk 16 没有 ReflectiveOperationException（API 19），只能宽接：反射建 Resources 失败即降级。
            return null;
        }
    }

    /**
     * 独立 Resources 只有这个构造器（{@code ResourcesLoader} 只能往已有实例追加，建不了空实例）；
     * 皮肤 Resources 用宿主的 DisplayMetrics / Configuration，尺寸换算与屏幕一致。
     */
    @SuppressWarnings("deprecation")
    private static Resources createSkinResources(@NonNull AssetManager assets, @NonNull Resources host) {
        return new Resources(assets, host.getDisplayMetrics(), host.getConfiguration());
    }

    private static PackageInfo getPackageArchiveInfo(@NonNull PackageManager pm, @NonNull String apkPath) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return pm.getPackageArchiveInfo(apkPath, PackageManager.PackageInfoFlags.of(0));
        }
        return getPackageArchiveInfoCompat(pm, apkPath);
    }

    private static PackageInfo getPackageArchiveInfoCompat(@NonNull PackageManager pm, @NonNull String apkPath) {
        return pm.getPackageArchiveInfo(apkPath, 0);
    }

    @Override
    public int getColor(@ColorRes int id) {
        int skinId = skinIdOf(id);
        return skinId == ResourceRef.ID_NULL ? delegate.getColor(id) : loadColor(skinResources, skinId);
    }

    @Nullable
    @Override
    public ColorStateList getColorStateList(@ColorRes int id) {
        int skinId = skinIdOf(id);
        return skinId == ResourceRef.ID_NULL ? delegate.getColorStateList(id) : loadColorStateList(skinResources, skinId);
    }

    @Nullable
    @Override
    public Drawable getDrawable(@AnyRes int id) {
        int skinId = skinIdOf(id);
        return skinId == ResourceRef.ID_NULL ? delegate.getDrawable(id) : loadDrawable(skinResources, skinId);
    }

    @Override
    public float getDimension(@DimenRes int id) {
        int skinId = skinIdOf(id);
        return skinId == ResourceRef.ID_NULL ? delegate.getDimension(id) : skinResources.getDimension(skinId);
    }

    @Override
    public int getDimensionPixelSize(@DimenRes int id) {
        int skinId = skinIdOf(id);
        return skinId == ResourceRef.ID_NULL ? delegate.getDimensionPixelSize(id) : skinResources.getDimensionPixelSize(skinId);
    }

    @Override
    public Resources getResources() {
        return delegate.getResources();
    }

    /**
     * 宿主 id 空间的主题，即 delegate 的主题。皮肤主题的 id 与宿主不通用，不从这里暴露；
     * 解析 {@code ?attr} 请用 {@link #resolveAttribute}。
     */
    @Nullable
    @Override
    public Resources.Theme getTheme() {
        return delegate.getTheme();
    }

    /**
     * 先按皮肤主题解析，结果换回宿主 id；皮肤主题没定义该 attr 时回退 delegate 的主题。
     * <ol>
     *   <li>宿主 attr id 按名换成皮肤 attr id；{@code android:} 系统 attr 不走皮肤主题；</li>
     *   <li>皮肤主题解析出皮肤资源 id，再按名换回宿主资源 id，后续 {@link #getColor} 等照常按名映射回皮肤包；</li>
     *   <li>主题里直接写的颜色值没有资源 id，原样返回；皮肤包独有、宿主没有同名的颜色资源，
     *       去掉资源 id 按颜色值返回；其余换不回宿主 id 的，回退 delegate。</li>
     * </ol>
     */
    @Override
    public boolean resolveAttribute(@AttrRes int attrId, @NonNull TypedValue out) {
        if (skinTheme != null && resolveSkinAttribute(attrId, out)) {
            return true;
        }
        return delegate.resolveAttribute(attrId, out);
    }

    private boolean resolveSkinAttribute(@AttrRes int attrId, @NonNull TypedValue out) {
        Resources.Theme theme = skinTheme;
        if (theme == null) {
            return false;
        }
        // 只处理应用自己的 attr：系统 attr（android:xxx）拿不到宿主包名来反查，交给 delegate
        if (isFrameworkId(attrId)) {
            return false;
        }
        int skinAttr = skinIdOf(attrId);
        if (skinAttr == ResourceRef.ID_NULL || !theme.resolveAttribute(skinAttr, out, true)) {
            return false;
        }
        if (out.resourceId == ResourceRef.ID_NULL) {
            // 主题里直接写的值（如 #FFFFFF）
            return true;
        }
        // 宿主资源包名即宿主 attr 所在的包
        int hostId = hostIdOf(out.resourceId, delegate.getResources().getResourcePackageName(attrId));
        if (hostId != ResourceRef.ID_NULL) {
            out.resourceId = hostId;
            return true;
        }
        if (out.type >= TypedValue.TYPE_FIRST_COLOR_INT && out.type <= TypedValue.TYPE_LAST_COLOR_INT) {
            // 皮肤包独有的颜色：值已在 data 里（按皮肤 Resources 的 uiMode 解析），按字面值用
            out.resourceId = ResourceRef.ID_NULL;
            return true;
        }
        return false;
    }

    /**
     * {@code android:} 系统资源（包 id 0x01）在宿主和皮肤包里 id 相同。
     */
    private static boolean isFrameworkId(@AnyRes int id) {
        return (id >>> 24) == 0x01;
    }

    @NonNull
    @Override
    public ThemeViewCompat getViewCompat() {
        return delegate.getViewCompat();
    }

    /**
     * 释放皮肤包资源：清空 id 映射缓存；API 31+ 显式 {@code AssetManager.close()} 归还 native 内存，
     * 低版本只断引用、靠 GC。整体替换皮肤包 Resolver 后，宿主应对旧实例调用，避免多套皮肤 assets 滞留。
     */
    public void close() {
        idCache.clear();
        hostIdCache.clear();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                skinResources.getAssets().close();
            } catch (Exception ignored) {
                // 关闭失败 / 已关闭：静默，兜底路径本来就是交给 GC。
            }
        }
    }

    /**
     * 宿主 id 查皮肤 id；皮肤包没有返回 {@link ResourceRef#ID_NULL}。
     */
    @SuppressLint("DiscouragedApi") // 按名映射正是本类职责；结果已缓存，refresh 期内不重复查。
    @AnyRes
    private int skinIdOf(@AnyRes int id) {
        int cached = idCache.get(id, -1);
        if (cached != -1) {
            return cached;
        }
        Resources host = delegate.getResources();
        int skinId = skinResources.getIdentifier(
                host.getResourceEntryName(id),
                host.getResourceTypeName(id),
                skinPackage);
        idCache.put(id, skinId);
        return skinId;
    }

    /**
     * 皮肤 id 查宿主同名同类型的 id（与 {@link #skinIdOf} 反向）；宿主没有返回 {@link ResourceRef#ID_NULL}。
     * 系统资源原样返回。
     */
    @SuppressLint("DiscouragedApi") // 同 skinIdOf：按名反向映射，结果已缓存。
    @AnyRes
    private int hostIdOf(@AnyRes int skinId, @NonNull String hostPackage) {
        if (isFrameworkId(skinId)) {
            return skinId;
        }
        int cached = hostIdCache.get(skinId, -1);
        if (cached != -1) {
            return cached;
        }
        int hostId;
        try {
            hostId = delegate.getResources().getIdentifier(
                    skinResources.getResourceEntryName(skinId),
                    skinResources.getResourceTypeName(skinId),
                    hostPackage);
        } catch (Resources.NotFoundException ignored) {
            hostId = ResourceRef.ID_NULL;
        }
        hostIdCache.put(skinId, hostId);
        return hostId;
    }

    // ---- 皮肤包资源读取（theme 传 null：皮肤值是自包含的） ----

    private static int loadColor(@NonNull Resources res, @ColorRes int id) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return res.getColor(id, null);
        }
        return getColorCompat(res, id);
    }

    @SuppressWarnings("deprecation")
    private static int getColorCompat(@NonNull Resources res, @ColorRes int id) {
        return res.getColor(id);
    }

    private static ColorStateList loadColorStateList(@NonNull Resources res, @ColorRes int id) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return res.getColorStateList(id, null);
        }
        return getColorStateListCompat(res, id);
    }

    @SuppressWarnings("deprecation")
    private static ColorStateList getColorStateListCompat(@NonNull Resources res, @ColorRes int id) {
        return res.getColorStateList(id);
    }

    @Nullable
    private static Drawable loadDrawable(@NonNull Resources res, @AnyRes int id) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            return res.getDrawable(id, null);
        }
        return getDrawableCompat(res, id);
    }

    @SuppressWarnings("deprecation")
    private static Drawable getDrawableCompat(@NonNull Resources res, @AnyRes int id) {
        return res.getDrawable(id);
    }

    @Override
    public String getThemeId() {
        return themeId;
    }
}

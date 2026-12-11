package io.github.oppsgo.android.theme;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.os.Build;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;

import androidx.annotation.MainThread;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import io.github.oppsgo.android.theme.binding.ViewBinding;
import io.github.oppsgo.android.theme.resolver.DayNightResourceResolver;

/**
 * 主题入口，全局一个实例。
 * 每个 Activity 在 {@code super.onCreate()} 之前 {@link #install}。
 * 该 Activity 的 {@link ResourceResolver}、刷新代数挂在它的 {@link ThemeDelegate} 上，不再另建 Session。
 * <p>
 * 仅主线程使用：Binding 表、委托与浮层登记均无并发保护（{@link io.github.oppsgo.android.theme.binding.impl.ViewBindingImpl} 相应字段已按此契约降级），
 * View 树操作本身也只能在主线程。
 */
@MainThread
public class ThemeManager {

    private static final String TAG = "ThemeManager";

    /**
     * 这个 Context 上没有已安装的 {@link ThemeDelegate}。
     * 不能用 {@code 0}：{@code 0} 是合法代数，表示装过但还没 {@link #apply}。
     */
    public static final int MOD_COUNT_NONE = -1;

    private static final ThemeManager INSTANCE = new ThemeManager();

    private final ThemeBindingFactory registry = new ThemeBindingFactory();

    protected ThemeManager() {
    }

    @NonNull
    public static ThemeManager get() {
        return INSTANCE;
    }

    /**
     * 必须在 {@code super.onCreate()} 之前调用，才能挂上 LayoutInflater.Factory2。
     */
    public void install(@NonNull Activity activity) {
        install(activity, null);
    }

    /**
     * @param viewFactory 创建 View 时优先使用。为 null，或没有创建出 View 时，走默认的系统 View。
     *                    AppCompatActivity 多写这一步即可：把它的 {@code AppCompatDelegate} 传进来，实现类本身就是 Factory2。
     */
    public void install(@NonNull Activity activity, @Nullable LayoutInflater.Factory2 viewFactory) {
        prepareDelegate(activity, viewFactory);
    }

    public void installDayNight(@NonNull Activity activity) {
        installDayNight(activity, null);
    }

    public void installDayNight(@NonNull Activity activity, boolean night) {
        installDayNight(activity, null, night);
    }

    public void installDayNight(@NonNull Activity activity, @Nullable LayoutInflater.Factory2 viewFactory) {
        installDayNightInternal(activity, viewFactory, null);
    }


    public void installDayNight(@NonNull Activity activity, @Nullable LayoutInflater.Factory2 viewFactory, boolean night) {
        installDayNightInternal(activity, viewFactory, night);
    }

    /**
     *
     * @param night null 的时候跟随界面
     */
    void installDayNightInternal(@NonNull Activity activity, @Nullable LayoutInflater.Factory2 factory2, Boolean night) {
        ThemeDelegate factory = prepareDelegate(activity, factory2);
        if (factory != null) {
            boolean flowSystem = night == null;
            factory.resolver = flowSystem ? DayNightResourceResolver.followSystem(activity) : DayNightResourceResolver.of(activity, night);
            factory.refreshOnInflate = !flowSystem;
        }
    }

    /**
     * install / installDayNight 共用：Factory 槽位可用则创建委托并挂上；
     * 已安装或被占用（打 error 日志）时返回 {@code null}。
     */
    @Nullable
    private ThemeDelegate prepareDelegate(@NonNull Activity activity, @Nullable LayoutInflater.Factory2 viewFactory) {
        LayoutInflater layoutInflater = LayoutInflater.from(activity);
        if (layoutInflater.getFactory2() instanceof ThemeDelegate) {
            return null;
        }
        if (layoutInflater.getFactory() != null) {
            Log.e(TAG, "LayoutInflater already has a Factory. Call ThemeManager.install() before super.onCreate().");
            return null;
        }
        ThemeDelegate factory = createDelegate(activity, viewFactory);
        layoutInflater.setFactory2(factory);
        return factory;
    }

    @NonNull
    protected ThemeDelegate createDelegate(@NonNull Activity activity, @Nullable LayoutInflater.Factory2 viewFactory) {
        return new ThemeDelegate(activity, viewFactory);
    }

    /**
     * 该 Context（含其包装链）上是否已安装 {@link ThemeDelegate}。
     * {@link #install} 遇到 Factory 槽位被占用时只打 error 日志、不抛异常，可用本方法排查这类静默失败。
     */
    public boolean isInstalled(@Nullable Context context) {
        return findDelegate(context) != null;
    }

    /**
     * 换一套资源实现，递增刷新代数，并立刻刷新该 Activity 的内容树。
     * 必须先 {@link #install}，否则这里直接返回。
     */
    public void apply(Context context, @NonNull ResourceResolver resolver) {
        ThemeDelegate installed = findDelegate(context);
        if (installed == null) return;
        installed.resolver = resolver;
        installed.modCount.incrementAndGet();
        // 委托刚查到，直接复用，不再按 Activity 重复 findDelegate。
        refreshDelegate(installed, true);
    }

    /**
     * Resolver 不换，但它给出的资源变了（如跟随系统时系统切了亮暗）：递增刷新代数，并强制刷整页。
     * <p>
     * 递增代数后，当前不在界面上的 View（RecyclerView 缓存池、ViewPager 屏幕外页）
     * 挂回来时 {@link ViewBinding#refresh()} 会发现代数变了，从而补刷。
     * 必须先 {@link #install} 并 {@link #apply} 过，否则这里直接返回。
     */
    public void invalidate(@Nullable Context context) {
        ThemeDelegate installed = findDelegate(context);
        if (installed == null || installed.resolver == null) return;
        installed.modCount.incrementAndGet();
        refreshDelegate(installed, true);
    }

    public void applyDayNight(Context context, boolean night) {
        if (context != null)
            apply(context, DayNightResourceResolver.of(context, night));
    }

    @Nullable
    public ResourceResolver getResolver(@Nullable Context context) {
        ThemeDelegate installed = findDelegate(context);
        return installed == null ? null : installed.resolver;
    }

    /**
     * @return 刷新代数；找不到已安装的 Factory 时返回 {@link #MOD_COUNT_NONE}，不要把它当成 {@code 0}。
     */
    public int getModCount(@Nullable Context context) {
        ThemeDelegate installed = findDelegate(context);
        return installed == null ? MOD_COUNT_NONE : installed.modCount.get();
    }

    /**
     * 运行中换主题后，新 inflate 出来的 View 也要马上刷一遍。默认关闭。
     */
    public void setRefreshOnInflate(@NonNull Context context, boolean refresh) {
        ThemeDelegate installed = findDelegate(context);
        if (installed != null) {
            installed.refreshOnInflate = refresh;
        }
    }

    public boolean shouldRefreshOnInflate(@Nullable Context context) {
        ThemeDelegate installed = findDelegate(context);
        return installed != null && installed.refreshOnInflate;
    }

    /**
     * 登记整页主题刷新完成的回调，可登记多个（按对象去重）。
     * 回调挂在该页的 {@link ThemeDelegate} 上，随页面回收；
     * 只有回调实例还要跨页复用时才需要 {@link #removeOnThemeUpdateListener}。
     */
    public void addOnThemeUpdateListener(Context context, @NonNull OnThemeUpdateListener listener) {
        ThemeDelegate installed = findDelegate(context);
        if (installed != null) {
            installed.addOnThemeUpdateListener(listener);
        }
    }

    public void removeOnThemeUpdateListener(@NonNull Context context, @NonNull OnThemeUpdateListener listener) {
        ThemeDelegate installed = findDelegate(context);
        if (installed != null) {
            installed.removeOnThemeUpdateListener(listener);
        }
    }

    /**
     * 按需刷该 Activity 的内容树，以及已登记的 Dialog / PopupWindow 内容根：不递增刷新代数，
     * 每个根走 {@link ViewBinding#refresh()}，代数与上次 apply 一致的直接跳过。
     * <p>
     * 资源变了要强制刷，用 {@link #invalidate}；换 Resolver 用 {@link #apply}。
     */
    public void refresh(@Nullable Context context) {
        ThemeDelegate installed = findDelegate(context);
        if (installed == null) return;
        refreshDelegate(installed, false);
    }

    /**
     * 刷已定位委托对应的那一页：内容树 + 已登记浮层根 + 整页回调。
     * <p>
     * Activity 最多落到 {@code setContentView} 那一层（{@code android.R.id.content} 的直接子 View）；
     * 浮层只刷登记的内容根。更深层由 Binding 树继续传递。
     *
     * @param force true：每个根 {@link ViewBinding#apply}；false：每个根 {@link ViewBinding#refresh()}，
     *              整页回调只在有根真的刷了时才发。
     */
    private void refreshDelegate(@NonNull ThemeDelegate installed, boolean force) {
        Activity activity = installed.activity;
        // isDestroyed() 是 API 17；低版本只靠 isFinishing() 判断。
        if (activity.isFinishing()
                || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && activity.isDestroyed())) {
            return;
        }
        ResourceResolver resolver = installed.resolver;
        if (resolver == null) return;
        // 必须用 Activity 上记下的 resolver。Dialog / PopupWindow 的 Context
        // 常常找不到 ThemeDelegate，按 View.getContext() 取会直接跳过，浮层就不变色。
        boolean changed = false;
        View content = activity.findViewById(Window.ID_ANDROID_CONTENT);
        if (content != null) {
            changed = refreshRoot(resolver, content, force);
        }
        for (View root : installed.copyWindowRoots()) {
            // isAttachedToWindow() 是 API 19；低版本用 getWindowToken() != null 近似判断。
            boolean attached = Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT
                    ? root.isAttachedToWindow()
                    : root.getWindowToken() != null;
            if (attached) {
                changed |= refreshRoot(resolver, root, force);
            }
        }
        if (force || changed) {
            installed.notifyThemeUpdate(resolver);
        }
    }

    /**
     * 强制：{@link ViewBinding#apply}。按需：{@link ViewBinding#refresh()}；
     * 浮层根的 Context 找不到委托时 Binding 判断不了代数，也拿不到 Resolver，只能回退强制刷。
     */
    private boolean refreshRoot(@NonNull ResourceResolver resolver, @NonNull View root, boolean force) {
        ViewBinding binding = this.of(root);
        if (force || getModCount(root.getContext()) == MOD_COUNT_NONE) {
            return binding.apply(resolver);
        }
        return binding.refresh();
    }

    /**
     * 按需刷指定根：走 {@link ViewBinding#refresh()}，代数与上次 apply 一致的直接跳过，不递增代数。
     * 用于 Adapter 重新绑定等场景，复用的 View 已是最新时不再重写。
     */
    public void refresh(@Nullable View root) {
        if (root == null) return;
        if (getResolver(root.getContext()) != null) {
            this.of(root).refresh();
        }
    }

    /**
     * Binding 注册表（按 View 类型登记 Creator）。
     */
    @NonNull
    public ThemeBindingFactory registry() {
        return registry;
    }

    /**
     * 取 View 上的 Binding：tag 上已有则复用（临时或正式），否则按注册表创建并挂<strong>临时</strong> tag。
     * <p>
     * 临时 Binding 参与换肤级联（与正式效果一致），但不装容器钩子。
     * 正式挂载（钩子）只发生在 LayoutInflater（{@link ThemeDelegate}）或显式 {@link #attach}。
     * <p>
     * 具体类型请用 {@link #of(View, Class)}。
     */
    @NonNull
    public ViewBinding of(@NonNull View view) {
        ViewBinding existing = registry.find(view);
        if (existing != null) {
            return existing;
        }
        ViewBinding created = registry.create(view);
        registry.putTemporary(view, created);
        return created;
    }

    /**
     * 同 {@link #of(View)}，并断言结果为 {@code type} 或其子类；不是则抛 {@link IllegalStateException}。
     */
    @NonNull
    @SuppressWarnings("ConstantConditions")
    public <T extends ViewBinding> T of(@NonNull View view, @NonNull Class<T> type) {
        ViewBinding binding = of(view);
        if (!type.isInstance(binding)) {
            throw new IllegalStateException("Expected " + type.getName() + " but was " + binding.getClass().getName());
        }
        return type.cast(binding);
    }

    /**
     * 正式挂载 Binding：写入正式 tag、清掉临时 tag、装容器钩子，使之与 inflate 路径一致。
     * 通常由 {@link ThemeDelegate} 在 inflate 时调用；也可对 {@link #of} 得到的临时 Binding 显式提升。
     */
    public void attach(@NonNull View view, @NonNull ViewBinding binding) {
        registry.putPermanent(view, binding);
    }

    /**
     * 只查已挂 tag 的 Binding（临时或正式）；没有则 {@code null}。
     */
    @Nullable
    public ViewBinding find(@Nullable View view) {
        return registry.find(view);
    }

    /**
     * 只查已挂 tag 且类型匹配的 Binding；没有或不匹配则 {@code null}。
     */
    @Nullable
    public <T extends ViewBinding> T find(@Nullable View view, @NonNull Class<T> type) {
        ViewBinding binding = find(view);
        return type.isInstance(binding) ? type.cast(binding) : null;
    }

    /**
     * View 上是否挂着临时 Binding（{@link #of} 尚未 {@link #attach}）。
     * 未挂载返回 {@code false}。
     */
    public boolean isTemporary(@Nullable View view) {
        return registry.isTemporary(view);
    }

    /**
     * 卸下 View 上的 Binding（含已安装的容器钩子）。临时与正式均可；挂过返回 {@code true}。
     */
    public boolean detach(@NonNull View view) {
        return registry.detach(view);
    }

    /**
     * Dialog、{@code ContextThemeWrapper} 上的 LayoutInflater 不一定带 Factory。
     * 沿 {@code baseContext} 找到 Activity 上那一个。
     * <p>
     * {@code ContextWrapper} 链按构造方式天然无环，深度上限只是防自引用等异常拓扑
     * 的兜底；正常链（Activity / Dialog / {@code ContextThemeWrapper} 包装）远达不到，
     * 因此不再做防环双指针遍历。
     */
    @Nullable
    ThemeDelegate findDelegate(@Nullable Context context) {
        final int maxHops = 64;
        Context current = context;
        for (int hop = 0; current != null && hop < maxHops; hop++) {
            LayoutInflater.Factory2 factory2 = LayoutInflater.from(current).getFactory2();
            if (factory2 instanceof ThemeDelegate) {
                return (ThemeDelegate) factory2;
            }
            if (!(current instanceof ContextWrapper)) {
                return null;
            }
            Context next = ((ContextWrapper) current).getBaseContext();
            if (next == null || next == current) {
                return null;
            }
            current = next;
        }
        return null;
    }
}

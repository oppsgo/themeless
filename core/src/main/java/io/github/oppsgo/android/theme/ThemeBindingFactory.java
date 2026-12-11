package io.github.oppsgo.android.theme;

import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.AbsSeekBar;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.concurrent.ConcurrentHashMap;

import io.github.oppsgo.android.theme.binding.ViewBinding;

import io.github.oppsgo.android.theme.binding.impl.AbsListViewBindingImpl;
import io.github.oppsgo.android.theme.binding.impl.AbsSeekBarBindingImpl;
import io.github.oppsgo.android.theme.binding.impl.CompoundButtonBindingImpl;
import io.github.oppsgo.android.theme.binding.impl.ImageViewBindingImpl;
import io.github.oppsgo.android.theme.binding.impl.ProgressBarBindingImpl;
import io.github.oppsgo.android.theme.binding.impl.SwitchBindingImpl;
import io.github.oppsgo.android.theme.binding.impl.TextViewBindingImpl;
import io.github.oppsgo.android.theme.binding.impl.ViewBindingImpl;
import io.github.oppsgo.android.theme.binding.impl.ViewGroupBindingImpl;

/**
 * 沿 View 继承链查找并创建最具体的已注册 Binding。
 * 正式挂 {@link #TAG_BINDING}，临时挂 {@link #TAG_TEMPORARY}（均存 Binding 实例）。
 * {@link #find} 先正式后临时；换肤级联一视同仁，差别只在容器钩子。
 */
public final class ThemeBindingFactory {

    /** 正式挂载的 Binding。 */
    private static final int TAG_BINDING = R2.id.theme_view_attr_binding_tag;

    /** 临时挂载的 Binding（{@link ThemeManager#of}，尚未 attach）。 */
    private static final int TAG_TEMPORARY = R2.id.theme_view_attr_binding_temporary_tag;

    private final ConcurrentHashMap<Class<? extends View>, Creator<? extends View>> registry = new ConcurrentHashMap<>();

    /**
     * {@link #resolve} 沿继承链解析的结果缓存；{@link #register} 改动注册表时整体失效。
     */
    private final ConcurrentHashMap<Class<? extends View>, Creator<? extends View>> resolved = new ConcurrentHashMap<>();

    public interface Creator<VIEW extends View> {
        @NonNull
        ViewBinding create(@NonNull VIEW view);
    }

    ThemeBindingFactory() {
        register(View.class, ViewBindingImpl::new);
        register(ViewGroup.class, ViewGroupBindingImpl::new);
        register(TextView.class, TextViewBindingImpl::new);
        register(ImageView.class, ImageViewBindingImpl::new);
        register(CompoundButton.class, CompoundButtonBindingImpl::new);
        register(Switch.class, SwitchBindingImpl::new);
        register(ProgressBar.class, ProgressBarBindingImpl::new);
        register(AbsSeekBar.class, AbsSeekBarBindingImpl::new);
        register(AbsListView.class, AbsListViewBindingImpl::new);
    }

    public <V extends View> void register(@NonNull Class<V> viewType, @NonNull Creator<V> creator) {
        registry.put(viewType, creator);
        resolved.clear();
    }

    /**
     * 是否为该 View 类型登记过 Creator（不含沿继承链向上解析）。
     */
    public boolean isRegistered(@NonNull Class<? extends View> viewType) {
        return registry.containsKey(viewType);
    }

    /**
     * 返回该类型上直接注册的 Creator；未注册则 {@code null}。
     * 需要沿继承链匹配时用 {@link #resolve(Class)}。
     */
    @Nullable
    @SuppressWarnings("unchecked")
    public <V extends View> Creator<V> getCreator(@NonNull Class<V> viewType) {
        return (Creator<V>) registry.get(viewType);
    }

    /**
     * 从具体类往父类找，结果按类型记忆化（{@link #register} 时失效重建）。
     * {@link View} 的注册不能摘掉，否则没有匹配时无法兜底。
     */
    @NonNull
    public Creator<?> resolve(@NonNull Class<? extends View> viewClass) {
        Creator<? extends View> cached = resolved.get(viewClass);
        if (cached != null) {
            return cached;
        }
        Creator<? extends View> creator = null;
        for (Class<?> current = viewClass; current != null; current = current.getSuperclass()) {
            creator = registry.get(current);
            if (creator != null || current == View.class) {
                break;
            }
        }
        if (creator == null) {
            throw new IllegalStateException("View.class binding must remain registered.");
        }
        resolved.put(viewClass, creator);
        return creator;
    }

    /**
     * 按注册表创建 Binding（不挂 tag）。
     */
    @NonNull
    ViewBinding create(@NonNull View view) {
        @SuppressWarnings("unchecked")
        Creator<View> creator = (Creator<View>) resolve(view.getClass());
        return creator.create(view);
    }

    /**
     * 只查已挂 tag 的 Binding：先正式 {@link #TAG_BINDING}，再临时 {@link #TAG_TEMPORARY}。
     */
    @Nullable
    ViewBinding find(@Nullable View view) {
        if (view == null) {
            return null;
        }
        Object permanent = view.getTag(TAG_BINDING);
        if (permanent instanceof ViewBinding) {
            return (ViewBinding) permanent;
        }
        Object temporary = view.getTag(TAG_TEMPORARY);
        return temporary instanceof ViewBinding ? (ViewBinding) temporary : null;
    }

    /**
     * 当前生效的是否为临时挂载（无正式 Binding，且临时 tag 上有 Binding）。
     */
    boolean isTemporary(@Nullable View view) {
        if (view == null) {
            return false;
        }
        if (view.getTag(TAG_BINDING) instanceof ViewBinding) {
            return false;
        }
        return view.getTag(TAG_TEMPORARY) instanceof ViewBinding;
    }

    /**
     * 挂到临时 tag；参与 {@link #find} / 换肤级联，不装容器钩子。
     */
    void putTemporary(@NonNull View view, @NonNull ViewBinding binding) {
        view.setTag(TAG_TEMPORARY, binding);
    }

    /**
     * 正式挂载：写入正式 tag、清掉临时 tag，并调 {@link ViewBinding#onAttached()}。
     */
    void putPermanent(@NonNull View view, @NonNull ViewBinding binding) {
        view.setTag(TAG_BINDING, binding);
        view.setTag(TAG_TEMPORARY, null);
        binding.onAttached();
    }

    /**
     * 调用 {@link ViewBinding#onDetached()} 并清正式 / 临时 tag。未挂载返回 {@code false}。
     */
    boolean detach(@NonNull View view) {
        ViewBinding binding = find(view);
        if (binding == null) {
            return false;
        }
        binding.onDetached();
        view.setTag(TAG_BINDING, null);
        view.setTag(TAG_TEMPORARY, null);
        return true;
    }
}

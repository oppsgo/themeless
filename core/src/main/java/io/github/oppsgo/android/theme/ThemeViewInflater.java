package io.github.oppsgo.android.theme;

import android.content.Context;
import android.os.Build;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewStub;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;

/**
 * 对应 {@code AppCompatViewInflater}：在 {@link LayoutInflater.Factory2} 回调里用明确的
 * {@link Context} 创建 View。
 * <p>
 * 不负责 AppCompat 控件替换（那是外部 Factory / {@code AppCompatDelegate} 的事）；
 * 只解决「Factory 内调用 {@code createView(name, prefix, attrs)} 时
 * {@code mConstructorArgs[0]} 可能为 null」的问题（API &lt; 26 上 ViewStub +
 * {@code android:theme} 会因此 NPE）。
 * <p>
 * 子类可重写 {@link #createCustomView} 接管自定义标签；也可重写
 * {@link ThemeDelegate#createViewInflater()} 换掉整份实现。
 */
public class ThemeViewInflater {

    private static final Class<?>[] sConstructorSignature = new Class<?>[]{
            Context.class, AttributeSet.class
    };

    private static final String[] sClassPrefixList = {
            "android.widget.",
            "android.view.",
            "android.webkit."
    };

    /**
     * 缓存键为 XML 标签名（短名或全限定名），与 AppCompatViewInflater 一致。
     */
    private static final Map<String, Constructor<? extends View>> sConstructorMap = new HashMap<>();

    private final Object[] mConstructorArgs = new Object[2];

    /**
     * 用 Factory 回调里的 {@code context} 创建 View；找不到类时返回 null，
     * 由 {@link LayoutInflater} 默认路径继续。
     */
    @Nullable
    public final View createView(
            @NonNull Context context,
            @NonNull String name,
            @NonNull AttributeSet attrs
    ) {
        View view = createCustomView(context, name, attrs);
        if (view != null) {
            return view;
        }
        return createViewFromTag(context, name, attrs);
    }

    /**
     * 扩展点：识别自定义标签时返回非 null。对应 AppCompatViewInflater 的
     * {@code protected createView(Context, String, AttributeSet)}。
     */
    @Nullable
    protected View createCustomView(
            @NonNull Context context,
            @NonNull String name,
            @NonNull AttributeSet attrs
    ) {
        return null;
    }

    @Nullable
    private View createViewFromTag(
            @NonNull Context context,
            @NonNull String name,
            @NonNull AttributeSet attrs
    ) {
        if ("view".equals(name)) {
            name = attrs.getAttributeValue(null, "class");
            if (name == null) {
                return null;
            }
        }

        try {
            mConstructorArgs[0] = context;
            mConstructorArgs[1] = attrs;

            if (name.indexOf('.') == -1) {
                for (String prefix : sClassPrefixList) {
                    View view = createViewByPrefix(context, name, prefix, attrs);
                    if (view != null) {
                        return view;
                    }
                }
                return null;
            }
            return createViewByPrefix(context, name, null, attrs);
        } catch (Exception e) {
            // 与 AppCompat 一致：交给 LayoutInflater 再试
            return null;
        } finally {
            mConstructorArgs[0] = null;
            mConstructorArgs[1] = null;
        }
    }

    @Nullable
    private View createViewByPrefix(
            @NonNull Context context,
            @NonNull String name,
            @Nullable String prefix,
            @NonNull AttributeSet attrs
    ) {
        LayoutInflater inflater = LayoutInflater.from(context);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                return inflater.createView(context, name, prefix, attrs);
            } catch (ClassNotFoundException e) {
                return null;
            }
        }

        Constructor<? extends View> constructor = sConstructorMap.get(name);
        try {
            if (constructor == null) {
                String fullName = prefix != null ? prefix + name : name;
                Class<? extends View> clazz = Class.forName(fullName, false, context.getClassLoader())
                        .asSubclass(View.class);
                constructor = clazz.getConstructor(sConstructorSignature);
                constructor.setAccessible(true);
                sConstructorMap.put(name, constructor);
            } else {
                constructor.setAccessible(true);
            }
            View view = constructor.newInstance(mConstructorArgs);
            // Factory 创建的 ViewStub 不会再走 LayoutInflater.createView 里的 setLayoutInflater
            if (view instanceof ViewStub) {
                ((ViewStub) view).setLayoutInflater(inflater.cloneInContext(context));
            }
            return view;
        } catch (Exception e) {
            // 与 AppCompatViewInflater.createViewByPrefix 一致：返回 null 让 LayoutInflater 再试
            return null;
        }
    }
}

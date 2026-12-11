package io.github.oppsgo.android.theme.binding;

import androidx.annotation.NonNull;
import androidx.viewpager2.widget.ViewPager2;

/**
 * {@link ViewPager2} 主题绑定契约。默认实现
 * {@link io.github.oppsgo.android.theme.binding.impl.ViewPager2BindingImpl}。
 * 级联与穿透见 {@link ViewGroupBinding}；切页补刷由默认实现完成。
 */
public interface ViewPager2Binding extends ViewGroupBinding {

    @NonNull
    @Override
    ViewPager2 getView();
}

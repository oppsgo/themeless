package io.github.oppsgo.android.theme.binding;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;

import com.google.android.material.tabs.TabLayout;


/**
 * Material {@link TabLayout} 主题绑定契约。默认实现 {@link io.github.oppsgo.android.theme.binding.impl.TabLayoutBindingImpl}。
 */
public interface TabLayoutBinding extends ViewBinding {

    @NonNull
    @Override
    TabLayout getView();

    void setTabTextColors(@ColorRes int normalColor, @ColorRes int selectedColor);

    void setTabIndicatorColor(@ColorRes int colorRes);

    void setTabRippleColor(@ColorRes int colorRes);

    void setTabIconTint(@ColorRes int colorRes);
}

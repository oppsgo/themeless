package io.github.oppsgo.android.theme.binding;

import android.widget.CompoundButton;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;

import io.github.oppsgo.android.theme.resource.ColorRef;
import io.github.oppsgo.android.theme.resource.ColorStateListRef;
import io.github.oppsgo.android.theme.resource.DrawableRef;

/**
 * {@link CompoundButton} 主题绑定契约。默认实现 {@link io.github.oppsgo.android.theme.binding.impl.CompoundButtonBindingImpl}。
 */
public interface CompoundButtonBinding extends TextViewBinding {

    @NonNull
    @Override
    CompoundButton getView();

    void setButtonDrawable(@NonNull DrawableRef button);

    void setButtonDrawable(@DrawableRes int resId);

    void setButtonTint(@NonNull ColorRef tint);

    void setButtonTint(@NonNull ColorStateListRef tint);

    void setButtonTint(@ColorRes int tint);
}

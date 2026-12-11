package io.github.oppsgo.android.theme.binding;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.SwitchCompat;

import io.github.oppsgo.android.theme.resource.ColorRef;
import io.github.oppsgo.android.theme.resource.ColorStateListRef;
import io.github.oppsgo.android.theme.resource.DrawableRef;

/**
 * {@link SwitchCompat} 主题绑定契约。默认实现 {@link io.github.oppsgo.android.theme.binding.impl.SwitchCompatBindingImpl}。
 * 继承 {@link CompoundButtonBinding}（与系统 {@link SwitchBinding} 并列，不共用）。
 */
public interface SwitchCompatBinding extends CompoundButtonBinding {

    @NonNull
    @Override
    SwitchCompat getView();

    void setThumb(@NonNull DrawableRef thumb);

    void setThumbResource(@DrawableRes int resId);

    void setTrack(@NonNull DrawableRef track);

    void setTrackResource(@DrawableRes int resId);

    void setThumbTint(@NonNull ColorRef tint);

    void setThumbTint(@NonNull ColorStateListRef tint);

    void setThumbTint(@ColorRes int tint);

    void setTrackTint(@NonNull ColorRef tint);

    void setTrackTint(@NonNull ColorStateListRef tint);

    void setTrackTint(@ColorRes int tint);
}

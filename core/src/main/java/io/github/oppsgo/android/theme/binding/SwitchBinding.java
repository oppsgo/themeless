package io.github.oppsgo.android.theme.binding;

import android.widget.Switch;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;

import io.github.oppsgo.android.theme.resource.ColorRef;
import io.github.oppsgo.android.theme.resource.ColorStateListRef;
import io.github.oppsgo.android.theme.resource.DrawableRef;

/**
 * 系统 {@link Switch} 主题绑定契约。默认实现 {@link io.github.oppsgo.android.theme.binding.impl.SwitchBindingImpl}。
 * {@code SwitchCompat} 见 androidx 的 {@code SwitchCompatBinding}。
 */
public interface SwitchBinding extends CompoundButtonBinding {

    @NonNull
    @Override
    Switch getView();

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

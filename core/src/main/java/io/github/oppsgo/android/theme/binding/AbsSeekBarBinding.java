package io.github.oppsgo.android.theme.binding;

import android.widget.AbsSeekBar;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;

import io.github.oppsgo.android.theme.resource.ColorRef;
import io.github.oppsgo.android.theme.resource.ColorStateListRef;
import io.github.oppsgo.android.theme.resource.DrawableRef;

/**
 * {@link AbsSeekBar} 主题绑定契约。默认实现 {@link io.github.oppsgo.android.theme.binding.impl.AbsSeekBarBindingImpl}。
 */
public interface AbsSeekBarBinding extends ProgressBarBinding {

    @NonNull
    @Override
    AbsSeekBar getView();

    void setThumb(@NonNull DrawableRef thumb);

    void setThumbResource(@DrawableRes int resId);

    void setThumbTint(@NonNull ColorRef tint);

    void setThumbTint(@NonNull ColorStateListRef tint);

    void setThumbTint(@ColorRes int tint);
}

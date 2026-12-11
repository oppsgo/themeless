package io.github.oppsgo.android.theme.binding;

import android.widget.ProgressBar;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;

import io.github.oppsgo.android.theme.resource.ColorRef;
import io.github.oppsgo.android.theme.resource.ColorStateListRef;
import io.github.oppsgo.android.theme.resource.DrawableRef;

/**
 * {@link ProgressBar} 主题绑定契约。默认实现 {@link io.github.oppsgo.android.theme.binding.impl.ProgressBarBindingImpl}。
 */
public interface ProgressBarBinding extends ViewBinding {

    @NonNull
    @Override
    ProgressBar getView();

    void setProgressDrawable(@NonNull DrawableRef drawable);

    void setProgressDrawable(@DrawableRes int resId);

    void setIndeterminateDrawable(@NonNull DrawableRef drawable);

    void setIndeterminateDrawable(@DrawableRes int resId);

    void setProgressTint(@NonNull ColorRef tint);

    void setProgressTint(@NonNull ColorStateListRef tint);

    void setProgressTint(@ColorRes int tint);

    void setIndeterminateTint(@NonNull ColorRef tint);

    void setIndeterminateTint(@NonNull ColorStateListRef tint);

    void setIndeterminateTint(@ColorRes int tint);

    void setProgressBackgroundTint(@NonNull ColorRef tint);

    void setProgressBackgroundTint(@NonNull ColorStateListRef tint);

    void setProgressBackgroundTint(@ColorRes int tint);

    void setSecondaryProgressTint(@NonNull ColorRef tint);

    void setSecondaryProgressTint(@NonNull ColorStateListRef tint);

    void setSecondaryProgressTint(@ColorRes int tint);
}

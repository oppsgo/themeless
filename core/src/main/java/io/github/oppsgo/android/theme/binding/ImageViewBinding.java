package io.github.oppsgo.android.theme.binding;

import android.widget.ImageView;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;

import io.github.oppsgo.android.theme.resource.ColorRef;
import io.github.oppsgo.android.theme.resource.ColorStateListRef;
import io.github.oppsgo.android.theme.resource.DrawableRef;

/**
 * {@link ImageView} 主题绑定契约。默认实现 {@link io.github.oppsgo.android.theme.binding.impl.ImageViewBindingImpl}。
 */
public interface ImageViewBinding extends ViewBinding {

    @NonNull
    @Override
    ImageView getView();

    void setImage(@NonNull DrawableRef src);

    void setImageResource(@DrawableRes int resId);

    void setImageTint(@NonNull ColorRef tint);

    void setImageTint(@NonNull ColorStateListRef tint);

    void setImageTint(@ColorRes int tint);
}

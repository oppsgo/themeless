package io.github.oppsgo.android.theme.binding;

import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import io.github.oppsgo.android.theme.resource.ColorRef;
import io.github.oppsgo.android.theme.resource.ColorStateListRef;
import io.github.oppsgo.android.theme.resource.DrawableRef;

/**
 * {@link TextView} 主题绑定契约。默认实现 {@link io.github.oppsgo.android.theme.binding.impl.TextViewBindingImpl}。
 */
public interface TextViewBinding extends ViewBinding {

    @NonNull
    @Override
    TextView getView();

    void setTextColor(@NonNull ColorRef color);

    void setTextColor(@NonNull ColorStateListRef color);

    void setTextColor(@ColorRes int colorRes);

    void setHintTextColor(@NonNull ColorRef color);

    void setHintTextColor(@NonNull ColorStateListRef color);

    void setHintTextColor(@ColorRes int colorRes);

    void setCompoundDrawableTint(@NonNull ColorRef tint);

    void setCompoundDrawableTint(@NonNull ColorStateListRef tint);

    void setCompoundDrawableTint(@ColorRes int tint);

    void setCompoundDrawablesWithIntrinsicBounds(
            @DrawableRes int left, @DrawableRes int top,
            @DrawableRes int right, @DrawableRes int bottom);

    void setCompoundDrawablesWithIntrinsicBounds(
            @Nullable DrawableRef left, @Nullable DrawableRef top,
            @Nullable DrawableRef right, @Nullable DrawableRef bottom);

    void setCompoundDrawablesRelativeWithIntrinsicBounds(
            @DrawableRes int start, @DrawableRes int top,
            @DrawableRes int end, @DrawableRes int bottom);

    void setCompoundDrawablesRelativeWithIntrinsicBounds(
            @Nullable DrawableRef start, @Nullable DrawableRef top,
            @Nullable DrawableRef end, @Nullable DrawableRef bottom);
}

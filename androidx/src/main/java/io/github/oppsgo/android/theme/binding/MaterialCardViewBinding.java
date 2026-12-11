package io.github.oppsgo.android.theme.binding;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;

import com.google.android.material.card.MaterialCardView;

import io.github.oppsgo.android.theme.resource.ColorRef;
import io.github.oppsgo.android.theme.resource.ColorStateListRef;
import io.github.oppsgo.android.theme.resource.DrawableRef;

/**
 * {@link MaterialCardView} 主题绑定契约。默认实现 {@link io.github.oppsgo.android.theme.binding.impl.MaterialCardViewBindingImpl}。
 */
public interface MaterialCardViewBinding extends CardViewBinding {

    @NonNull
    @Override
    MaterialCardView getView();

    void setStrokeColor(ColorRef color);

    void setStrokeColor(ColorStateListRef color);

    void setStrokeColor(@ColorRes int colorRes);

    void setRippleColor(ColorRef color);

    void setRippleColor(ColorStateListRef color);

    void setRippleColor(@ColorRes int colorRes);

    void setCardForegroundColor(ColorRef color);

    void setCardForegroundColor(ColorStateListRef color);

    void setCardForegroundColor(@ColorRes int colorRes);

    void setCheckedIcon(DrawableRef icon);

    void setCheckedIconResource(@DrawableRes int resId);

    void setCheckedIconTint(ColorRef tint);

    void setCheckedIconTint(ColorStateListRef tint);

    void setCheckedIconTint(@ColorRes int tint);
}

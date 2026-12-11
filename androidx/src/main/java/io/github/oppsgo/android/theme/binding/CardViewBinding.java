package io.github.oppsgo.android.theme.binding;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;

import io.github.oppsgo.android.theme.resource.ColorRef;
import io.github.oppsgo.android.theme.resource.ColorStateListRef;

/**
 * {@link CardView} 主题绑定契约。默认实现 {@link io.github.oppsgo.android.theme.binding.impl.CardViewBindingImpl}。
 */
public interface CardViewBinding extends ViewGroupBinding {

    @NonNull
    @Override
    CardView getView();

    void setCardBackgroundColor(ColorRef color);

    void setCardBackgroundColor(ColorStateListRef color);

    void setCardBackgroundColor(@ColorRes int colorRes);
}

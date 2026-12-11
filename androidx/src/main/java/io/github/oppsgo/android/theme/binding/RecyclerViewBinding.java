package io.github.oppsgo.android.theme.binding;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


/**
 * {@link RecyclerView} 主题绑定契约。默认实现 {@link io.github.oppsgo.android.theme.binding.impl.RecyclerViewBindingImpl}。
 * 级联与穿透见 {@link ViewGroupBinding}；复用补刷由默认实现的容器钩子完成。
 */
public interface RecyclerViewBinding extends ViewGroupBinding {

    @NonNull
    @Override
    RecyclerView getView();
}

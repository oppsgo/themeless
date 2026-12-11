package io.github.oppsgo.android.theme.binding;

import android.view.ViewGroup;

import androidx.annotation.NonNull;

/**
 * {@link ViewGroup} 主题绑定契约。默认实现
 * {@link io.github.oppsgo.android.theme.binding.impl.ViewGroupBindingImpl}。
 */
public interface ViewGroupBinding extends ViewBinding {

    /**
     * 无限穿透：取一个远大于实际视图层级的上限值。
     * 与 {@link io.github.oppsgo.android.theme.binding.impl.ViewGroupBindingImpl#TRAVERSE_INFINITE} 同值。
     */
    int TRAVERSE_INFINITE = 4096;

    @NonNull
    @Override
    ViewGroup getView();

    /**
     * @param depth {@link #TRAVERSE_INFINITE} 或负数：无限穿透；0：只刷自身；
     *              正整数：限制可穿透的中间 ViewGroup 层数。
     */
    void setTraverseDepth(int depth);

    int getTraverseDepth();
}

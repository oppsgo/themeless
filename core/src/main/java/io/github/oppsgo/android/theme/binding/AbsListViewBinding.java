package io.github.oppsgo.android.theme.binding;

import android.view.ViewGroup;
import android.widget.AbsListView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;


/**
 * {@link AbsListView} 主题绑定契约。默认实现 {@link io.github.oppsgo.android.theme.binding.impl.AbsListViewBindingImpl}。
 */
public interface AbsListViewBinding extends ViewGroupBinding {

    @NonNull
    @Override
    AbsListView getView();

    /**
     * 代理 {@link ViewGroup#setOnHierarchyChangeListener}：本 Binding 占用 View 槽位并转发。
     */
    @NonNull
    AbsListViewBinding setOnHierarchyChangeListener(@Nullable ViewGroup.OnHierarchyChangeListener listener);

    /**
     * 可选兜底：layout 变化时对当前子项补刷。默认关闭。
     */
    @NonNull
    AbsListViewBinding setAutoRefresh(boolean autoRefresh);

    boolean isAutoRefresh();
}

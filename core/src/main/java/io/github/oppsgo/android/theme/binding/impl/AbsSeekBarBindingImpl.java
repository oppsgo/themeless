package io.github.oppsgo.android.theme.binding.impl;

import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.widget.AbsSeekBar;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;

import io.github.oppsgo.android.theme.binding.AbsSeekBarBinding;
import io.github.oppsgo.android.theme.R2;
import io.github.oppsgo.android.theme.ResourceResolver;
import io.github.oppsgo.android.theme.resource.ColorRef;
import io.github.oppsgo.android.theme.resource.ColorStateListRef;
import io.github.oppsgo.android.theme.resource.DrawableRef;
import io.github.oppsgo.android.theme.resource.ResourceRef;
import io.github.oppsgo.android.theme.resource.ResourceValue;

/**
 * {@link AbsSeekBar}（SeekBar / RatingBar）：在 {@link ProgressBarBinding} 之上跟踪 thumb / thumbTint。
 * 契约见 {@link AbsSeekBarBinding}。
 */
public class AbsSeekBarBindingImpl extends ProgressBarBindingImpl implements AbsSeekBarBinding {

    public static final int ATTR_THUMB = R2.attr.thumb;
    public static final int ATTR_THUMB_TINT = R2.attr.thumbTint;

    public AbsSeekBarBindingImpl(@NonNull AbsSeekBar view) {
        super(view);
        bindRaw(ATTR_THUMB, DrawableRef::of, this::applyThumb);
        bindRaw(ATTR_THUMB_TINT, colorFactory(), this::applyThumbTint);
    }

    @NonNull
    @Override
    public AbsSeekBar getView() {
        return (AbsSeekBar) view;
    }

    @Override
    public void setThumb(@NonNull DrawableRef thumb) {
        setAttrAndApply(ATTR_THUMB, thumb);
    }

    @Override
    public void setThumbResource(@DrawableRes int resId) {
        setAttrResource(ATTR_THUMB, resId, DrawableRef::of);
    }

    @Override
    public void setThumbTint(@NonNull ColorRef tint) {
        setAttrAndApply(ATTR_THUMB_TINT, tint);
    }

    @Override
    public void setThumbTint(@NonNull ColorStateListRef tint) {
        setAttrAndApply(ATTR_THUMB_TINT, tint);
    }

    @Override
    public void setThumbTint(@ColorRes int tint) {
        setAttrResource(ATTR_THUMB_TINT, tint, colorFactory());
    }

    private void applyThumb(@NonNull ResourceResolver resolver, @NonNull ResourceRef<?> ref) {
        if (ref instanceof DrawableRef) {
            ResourceValue<Drawable> thumb = ((DrawableRef) ref).provide(resolver);
            if (thumb.isPresent()) {
                getView().setThumb(thumb.get());
            }
        }
    }

    private void applyThumbTint(@NonNull ResourceResolver resolver, @NonNull ResourceRef<?> ref) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) return;
        ResourceValue<ColorStateList> tint = resolveTint(resolver, ref);
        if (tint.isPresent()) {
            getView().setThumbTintList(tint.get());
        }
    }
}

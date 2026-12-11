package io.github.oppsgo.android.theme.binding.impl;

import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.widget.Switch;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;

import io.github.oppsgo.android.theme.binding.SwitchBinding;
import io.github.oppsgo.android.theme.R2;
import io.github.oppsgo.android.theme.ResourceResolver;
import io.github.oppsgo.android.theme.resource.ColorRef;
import io.github.oppsgo.android.theme.resource.ColorStateListRef;
import io.github.oppsgo.android.theme.resource.DrawableRef;
import io.github.oppsgo.android.theme.resource.ResourceRef;
import io.github.oppsgo.android.theme.resource.ResourceValue;

/**
 * 系统 {@link Switch}：在 CompoundButton 之上跟踪 thumb / track 及其 tint。
 * {@code SwitchCompat} 请放在 AppCompat 适配模块。契约见 {@link SwitchBinding}。
 */
// thumbTint（API 21）/ trackTint（API 23）attr ID 在低版本上查询落空，写回另有 SDK 守卫。
public class SwitchBindingImpl extends CompoundButtonBindingImpl implements SwitchBinding {

    public static final int ATTR_THUMB = R2.attr.thumb;
    public static final int ATTR_TRACK = R2.attr.track;
    public static final int ATTR_THUMB_TINT = R2.attr.thumbTint;
    public static final int ATTR_TRACK_TINT = R2.attr.trackTint;

    public SwitchBindingImpl(@NonNull Switch view) {
        super(view);
        bindRaw(ATTR_THUMB, DrawableRef::of, this::applyThumb);
        bindRaw(ATTR_TRACK, DrawableRef::of, this::applyTrack);
        bindRaw(ATTR_THUMB_TINT, colorFactory(), this::applyThumbTint);
        bindRaw(ATTR_TRACK_TINT, colorFactory(), this::applyTrackTint);
    }

    @NonNull
    @Override
    public Switch getView() {
        return (Switch) view;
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
    public void setTrack(@NonNull DrawableRef track) {
        setAttrAndApply(ATTR_TRACK, track);
    }

    @Override
    public void setTrackResource(@DrawableRes int resId) {
        setAttrResource(ATTR_TRACK, resId, DrawableRef::of);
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

    @Override
    public void setTrackTint(@NonNull ColorRef tint) {
        setAttrAndApply(ATTR_TRACK_TINT, tint);
    }

    @Override
    public void setTrackTint(@NonNull ColorStateListRef tint) {
        setAttrAndApply(ATTR_TRACK_TINT, tint);
    }

    @Override
    public void setTrackTint(@ColorRes int tint) {
        setAttrResource(ATTR_TRACK_TINT, tint, colorFactory());
    }

    private void applyThumb(@NonNull ResourceResolver resolver, @NonNull ResourceRef<?> ref) {
        if (ref instanceof DrawableRef) {
            ResourceValue<Drawable> thumb = ((DrawableRef) ref).provide(resolver);
            if (thumb.isPresent()) {
                getView().setThumbDrawable(thumb.get());
            }
        }
    }

    private void applyTrack(@NonNull ResourceResolver resolver, @NonNull ResourceRef<?> ref) {
        if (ref instanceof DrawableRef) {
            ResourceValue<Drawable> track = ((DrawableRef) ref).provide(resolver);
            if (track.isPresent()) {
                getView().setTrackDrawable(track.get());
            }
        }
    }

    private void applyThumbTint(@NonNull ResourceResolver resolver, @NonNull ResourceRef<?> ref) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return;
        ResourceValue<ColorStateList> tint = resolveTint(resolver, ref);
        if (tint.isPresent()) {
            getView().setThumbTintList(tint.get());
        }
    }

    private void applyTrackTint(@NonNull ResourceResolver resolver, @NonNull ResourceRef<?> ref) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return;
        ResourceValue<ColorStateList> tint = resolveTint(resolver, ref);
        if (tint.isPresent()) {
            getView().setTrackTintList(tint.get());
        }
    }
}
